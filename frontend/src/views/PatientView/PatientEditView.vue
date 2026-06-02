<script setup lang="ts">
import Dialog from 'primevue/dialog';
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';
import { taiwanCities, taiwanDistricts } from '../../data/taiwanLocations';
import { authService } from '../../utils/auth';
import { computeAge } from '../../utils/patient';
import request from '../../utils/request';

import Button from 'primevue/button';
import Card from 'primevue/card';
import DatePicker from 'primevue/datepicker';
import Fluid from 'primevue/fluid';
import InputGroup from 'primevue/inputgroup';
import InputGroupAddon from 'primevue/inputgroupaddon';
import InputText from 'primevue/inputtext';
import Password from 'primevue/password';
import Select from 'primevue/select';

const router = useRouter();
const route = useRoute();
const { t } = useI18n();

const formData = reactive<PatientRegistrationForm>({
    CASE_ID: '',
    PATIENT_ID: 'P' + Math.floor(Math.random() * 10000),
    FIRST_NAME: '',
    LAST_NAME: '',
    BIRTH: null,
    ESTIMATED_AGE: '',
    SEX: '',
    EDUCATION_LEVEL: '',
    USERNAME: '',
    PASSWORD: '',
    CITY: '',
    DISTRICT: '',
});

const showSuccessDialog = ref(false);

const handleDialogConfirm = () => {
    showSuccessDialog.value = false;
    const isAuthenticated = authService.isAuthenticated();
    if (isAuthenticated) {
        router.push('/patients');
    } else {
        router.push('/login');
    }
};

const genderOptions = computed<GenderOption[]>(() => [
    { l: t('male'), v: 'M' },
    { l: t('female'), v: 'F' },
]);

watch(
    () => formData.BIRTH,
    (newBirth): void => {
        const age = newBirth ? computeAge(String(newBirth)) : '';
        formData.ESTIMATED_AGE = age !== '' ? String(age) : '';
    },
);

const districtOptions = computed(() => {
    const city = formData.CITY;
    if (city && taiwanDistricts[city]) {
        return taiwanDistricts[city];
    }
    return [];
});

watch(
    () => formData.CITY,
    (newCity) => {
        if (newCity && taiwanDistricts[newCity]) {
            const currentDistricts = taiwanDistricts[newCity];
            if (!formData.DISTRICT || !currentDistricts.includes(formData.DISTRICT)) {
                formData.DISTRICT = '';
            }
        } else {
            formData.DISTRICT = '';
        }
    },
);

/**
 * 處理返回按鈕邏輯：若已登入則返回上一頁，否則返回登入頁
 */
const goBack = (): void => {
    const isAuthenticated = authService.isAuthenticated();
    if (isAuthenticated) {
        router.back();
    } else {
        router.push('/login');
    }
};

onMounted(async () => {
    const caseIdQuery = route.query.CASE_ID;
    if (caseIdQuery) {
        try {
            console.log('正在從後端獲取使用者詳細資料, CASE_ID:', caseIdQuery);

            const resList = (await request.post('/servlet/api/doQueryPatient', {
                S_CASE_ID: String(caseIdQuery),
            })) as Record<string, unknown>[];

            if (resList && resList.length > 0) {
                const patient = resList[0];
                formData.CASE_ID = String(patient.case_id || patient.CASE_ID || '');
                formData.PATIENT_ID = String(patient.patient_id || patient.PATIENT_ID || '');
                formData.FIRST_NAME = String(patient.first_name || patient.FIRST_NAME || '');
                formData.LAST_NAME = String(patient.last_name || patient.LAST_NAME || '');

                const rawBirth = patient.birth || patient.BIRTH;
                formData.BIRTH = rawBirth ? new Date(String(rawBirth)) : null;

                const rawSex = String(patient.sex || patient.SEX || '');
                formData.SEX = rawSex === '1' ? 'M' : rawSex === '2' ? 'F' : rawSex;
                formData.EDUCATION_LEVEL = String(
                    patient.education_level || patient.EDUCATION_LEVEL || '',
                );
                formData.USERNAME = String(patient.username || patient.USERNAME || '');
                formData.PASSWORD = '';
                formData.CITY = String(patient.city || patient.CITY || '');
                formData.DISTRICT = String(patient.district || patient.DISTRICT || '');
            } else {
                console.warn('後端未回傳該使用者之資料');
            }
        } catch (error) {
            console.error('加載使用者資料失敗:', error);
        }
    }
});

/**
 * 執行新個案資料之必填欄位校驗，並送出表單封存、跳轉至管理列表或登入頁
 */
const doSave = async (): Promise<void> => {
    if (
        !formData.FIRST_NAME ||
        !formData.LAST_NAME ||
        !formData.BIRTH ||
        !formData.SEX ||
        !formData.CITY ||
        !formData.DISTRICT
    ) {
        alert(t('fill_required_city_district'));
        return;
    }
    if (!formData.CASE_ID && (!formData.USERNAME || !formData.PASSWORD)) {
        alert(t('fill_credentials'));
        return;
    }

    try {
        // 格式化出生日期為 YYYYMMDD
        const birthDateObj =
            formData.BIRTH instanceof Date ? formData.BIRTH : new Date(formData.BIRTH as any);
        const yyyy = birthDateObj.getFullYear();
        const mm = String(birthDateObj.getMonth() + 1).padStart(2, '0');
        const dd = String(birthDateObj.getDate()).padStart(2, '0');
        const formattedBirth = `${yyyy}${mm}${dd}`;

        const sexMap: Record<string, string> = {
            M: '1',
            F: '2',
        };
        const normalizedSex = String(formData.SEX).toUpperCase();
        const dbSex = sexMap[normalizedSex] || normalizedSex;

        const payload = {
            sqlAction: formData.CASE_ID ? 'U' : 'I',
            case_id: formData.CASE_ID || '',
            patient_id: formData.PATIENT_ID || '',
            first_name: formData.FIRST_NAME,
            last_name: formData.LAST_NAME,
            sex: dbSex,
            birth: formattedBirth,
            receive_case_id: formData.CASE_ID || '',
            modify_username: (authService.getUsername() || 'test-user').substring(0, 10),
            username: formData.USERNAME || '',
            password: formData.PASSWORD || '',
            city: formData.CITY || '',
            district: formData.DISTRICT || '',
        };

        console.log('正在向後端發送使用者存檔資料:', payload);

        const endpoint = formData.CASE_ID
            ? '/servlet/api/savePatientData'
            : '/servlet/api/registerPatient';

        const resList = (await request.post(endpoint, [payload])) as Record<string, unknown>[];
        console.log('後端存檔成功回傳結果:', resList);

        if (resList && resList.length > 0) {
            const res = resList[0];
            if (res.EXCEPTION) {
                throw new Error(String(res.EXCEPTION));
            }
            if (
                res.ISOK === false ||
                res.isok === false ||
                res.ISOK === 'false' ||
                res.isok === 'false'
            ) {
                throw new Error('資料庫寫入未成功，請確認欄位格式是否正確或帳號是否已被註冊。');
            }
        } else {
            throw new Error('未收到後端的回應。');
        }

        showSuccessDialog.value = true;
    } catch (error: unknown) {
        console.error('使用者資料儲存失敗:', error);
        const errMsg = error instanceof Error ? error.message : String(error);
        alert(t('save_failed') + ': ' + errMsg);
    }
};
</script>

<template>
    <div class="p-2 md:p-4">
        <Fluid>
            <div class="flex justify-between align-items-center mb-3 px-2">
                <!-- 左側：返回按鈕 -->
                <div>
                    <Button
                        :label="t('back')"
                        icon="pi pi-arrow-left"
                        severity="secondary"
                        size="small"
                        @click="goBack()"
                    />
                </div>
            </div>

            <Card class="border-none shadow-md overflow-hidden">
                <template #content>
                    <h2 class="text-2xl font-bold mb-4 text-green-700 px-2">
                        {{ t('reg_title') }}
                    </h2>

                    <div class="grid p-2">
                        <div class="col-12 md:col-6">
                            <InputGroup>
                                <InputGroupAddon class="bg-gray-100 min-w-8rem font-bold">
                                    {{ t('case_id') }}
                                </InputGroupAddon>
                                <InputText v-model="formData.CASE_ID" disabled />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-6">
                            <InputGroup>
                                <InputGroupAddon class="bg-gray-100 min-w-8rem font-bold">
                                    {{ t('pt_id') }}
                                </InputGroupAddon>
                                <InputText v-model="formData.PATIENT_ID" readonly />
                            </InputGroup>
                        </div>

                        <div class="col-12 md:col-6">
                            <label class="block mb-1 font-bold text-700">
                                <span class="text-red-500">*</span>{{ t('username_lbl') }}
                            </label>
                            <InputText
                                v-model="formData.USERNAME"
                                placeholder="請輸入登入帳號"
                                :disabled="!!formData.CASE_ID"
                                fluid
                            />
                        </div>
                        <div class="col-12 md:col-6">
                            <label class="block mb-1 font-bold text-700">
                                <span v-if="!formData.CASE_ID" class="text-red-500">*</span
                                >{{ t('password_lbl') }}
                            </label>
                            <Password
                                v-model="formData.PASSWORD"
                                placeholder="請輸入登入密碼"
                                :feedback="false"
                                toggleMask
                                fluid
                            />
                        </div>

                        <div class="col-12 md:col-6">
                            <label class="block mb-1 font-bold text-700">
                                <span class="text-red-500">*</span>{{ t('first_name') }}
                            </label>
                            <InputText
                                v-model="formData.FIRST_NAME"
                                :placeholder="t('first_name')"
                                fluid
                            />
                        </div>
                        <div class="col-12 md:col-6">
                            <label class="block mb-1 font-bold text-700">
                                <span class="text-red-500">*</span>{{ t('last_name') }}
                            </label>
                            <InputText
                                v-model="formData.LAST_NAME"
                                :placeholder="t('last_name')"
                                fluid
                            />
                        </div>

                        <div class="col-12 md:col-6">
                            <label class="block mb-1 font-bold text-700">
                                <span class="text-red-500">*</span>{{ t('birth') }}
                            </label>
                            <DatePicker
                                v-model="formData.BIRTH"
                                dateFormat="yy/mm/dd"
                                showIcon
                                fluid
                            />
                        </div>
                        <div class="col-12 md:col-6">
                            <label class="block mb-1 font-bold text-700">{{ t('age') }}</label>
                            <InputText
                                v-model="formData.ESTIMATED_AGE"
                                readonly
                                class="bg-gray-50"
                                fluid
                            />
                        </div>

                        <div class="col-12 md:col-6">
                            <label class="block mb-1 font-bold text-700">
                                <span class="text-red-500">*</span>{{ t('sex') }}
                            </label>
                            <Select
                                v-model="formData.SEX"
                                :options="genderOptions"
                                optionLabel="l"
                                optionValue="v"
                                fluid
                            />
                        </div>

                        <div class="col-12 md:col-6">
                            <label class="block mb-1 font-bold text-700">
                                <span class="text-red-500">*</span>{{ t('city') }}
                            </label>
                            <Select
                                v-model="formData.CITY"
                                :options="taiwanCities"
                                placeholder="選擇縣市"
                                fluid
                            />
                        </div>
                        <div class="col-12 md:col-6">
                            <label class="block mb-1 font-bold text-700">
                                <span class="text-red-500">*</span>{{ t('district') }}
                            </label>
                            <Select
                                v-model="formData.DISTRICT"
                                :options="districtOptions"
                                placeholder="選擇地區"
                                :disabled="!formData.CITY"
                                fluid
                            />
                        </div>
                    </div>
                </template>

                <template #footer>
                    <div class="flex justify-content-end p-3 bg-gray-50 border-top-1 border-100">
                        <Button
                            :label="t('save_patient')"
                            icon="pi pi-save"
                            severity="success"
                            class="w-full md:w-auto px-6"
                            @click="doSave"
                        />
                    </div>
                </template>
            </Card>

            <Dialog
                v-model:visible="showSuccessDialog"
                modal
                header="儲存成功"
                :style="{ width: '90vw', maxWidth: '400px' }"
                :closable="false"
            >
                <div class="flex flex-column align-items-center text-center p-3">
                    <div
                        class="bg-green-50 border-circle flex align-items-center justify-content-center mb-3"
                        style="width: 64px; height: 64px"
                    >
                        <i class="pi pi-check-circle text-green-500" style="font-size: 2.5rem"></i>
                    </div>

                    <h3 class="m-0 font-bold text-900 text-lg">使用者資料已成功儲存！</h3>
                </div>
                <template #footer>
                    <div class="flex justify-content-center w-full">
                        <Button
                            label="確認"
                            icon="pi pi-check"
                            class="w-full"
                            severity="success"
                            @click="handleDialogConfirm"
                        />
                    </div>
                </template>
            </Dialog>
        </Fluid>
    </div>
</template>
