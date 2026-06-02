<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute } from 'vue-router';
import { authService } from '../../utils/auth';
import { formatDateToSlash } from '../../utils/formatters';
import { computeAge, stripCaseIdPrefix } from '../../utils/patient';
import request from '../../utils/request';

import Dialog from 'primevue/dialog';
import Fluid from 'primevue/fluid';
import Tab from 'primevue/tab';
import TabList from 'primevue/tablist';
import TabPanel from 'primevue/tabpanel';
import TabPanels from 'primevue/tabpanels';
import Tabs from 'primevue/tabs';

import FormSaveFooter from '../../components/FormSaveFooter.vue';
import PatientInfoHeader from '../../components/PatientInfoHeader.vue';
import PatientPickerPanel from '../../components/PatientPickerPanel.vue';
import HomeVisitHistory from './HomeVisitHistory.vue';
import HomeVisitRecord from './HomeVisitRecord.vue';
import HomeVisitWound from './HomeVisitWound.vue';

const route = useRoute();
const { t } = useI18n();

const selectedCaseId = ref<string>(
    (() => {
        const fromQuery = (route.query.case_id as string) || (route.query.CASE_ID as string);
        if (fromQuery) return fromQuery;
        if (authService.getRoleId() === 'patient') {
            return authService.getCaseId() || authService.getUsername() || '';
        }
        return '';
    })(),
);

const patientData = reactive<PatientDataProfile>({
    CASE_ID: selectedCaseId.value,
    PATIENT_ID: '',
    SEX: '' as 'M' | 'F',
    FIRST_NAME: '',
    LAST_NAME: '',
    BIRTH: '',
    PHONE: '',
    AGE: 0,
    REPORT_NO: (route.query.report_no as string) || (route.query.REPORT_NO as string) || '',
});

const isPatientRole = computed(() => authService.getRoleId() === 'patient');
const activeValue = ref<string>(authService.getRoleId() === 'patient' ? '1' : '0');
const isImgModalOpen = ref<boolean>(false);
const zoomedImgSrc = ref<string>('');

const recordRef = ref<any>(null);
const historyRef = ref<any>(null);
const woundRef = ref<any>(null);

/**
 * 載入個案之真實基本資料
 */
const fetchPatientData = async (): Promise<void> => {
    try {
        const rawCaseId = stripCaseIdPrefix(patientData.CASE_ID);
        console.log('Loading patient profile for Home Visit, case_id (raw):', rawCaseId);
        const resList = (await request.post('/servlet/api/getAllPatientData', [
            { case_id: rawCaseId },
        ])) as any[];
        console.log('Patient profile response:', resList);
        if (resList && resList.length > 0 && (resList[0].patient_id || resList[0].first_name)) {
            const pt = resList[0];
            patientData.PATIENT_ID = pt.patient_id || '';
            patientData.FIRST_NAME = pt.first_name || '';
            patientData.LAST_NAME = pt.last_name || '';

            // 性別解析 (1=M, 2=F)
            const sexVal = String(pt.sex || '');
            patientData.SEX = sexVal === '2' ? 'F' : 'M';

            patientData.BIRTH = pt.birth || '';
            patientData.PHONE = pt.phone || '';

            if (pt.birth) {
                const age = computeAge(String(pt.birth));
                patientData.AGE = typeof age === 'number' && age > 0 ? age : 0;
            }
        } else if (isPatientRole.value) {
            // 個案角色但 API 查無資料時，以登入時存入的 cookie 降級填入，避免頭部空白
            patientData.FIRST_NAME = authService.getFirstName() || '';
            patientData.LAST_NAME = authService.getLastName() || '';
        }
    } catch (error) {
        console.error('Failed to fetch patient data:', error);
    }
};

/**
 * 執行當前居家訪視紀錄表單之核心業務邏輯存檔
 */
const saveForm = async (): Promise<void> => {
    if (!recordRef.value) return;

    // 醫護人員無法修改使用者的歷史資料
    if (patientData.REPORT_NO && !isPatientRole.value) {
        alert(t('staff_cannot_edit_history'));
        return;
    }

    try {
        const recordData = recordRef.value.getFormData();
        console.log('Form data from child:', recordData);

        const sqlAction = patientData.REPORT_NO ? 'U' : 'I';
        const timestamp = Date.now();

        // 資料庫 case_id 不帶 "C" 前綴
        const rawCaseId = stripCaseIdPrefix(patientData.CASE_ID);

        // 1. 上傳照片 (若有選擇的話)
        const formData = new FormData();
        let hasFilesToUpload = false;

        const woundListPayload = [];
        for (const w of recordData.localState.wounds) {
            const hasDetails =
                w.l !== null || w.w !== null || w.d !== null || w.rawFile !== null || w.name;
            if (!hasDetails) continue;

            let finalImageName = w.name || '';
            let isNewUpload = 'N';

            if (w.rawFile) {
                const ext = w.name.split('.').pop() || 'jpg';
                finalImageName = `H${rawCaseId}_${w.id}_${timestamp}.${ext}`;
                formData.append('images', w.rawFile, finalImageName);
                hasFilesToUpload = true;
                isNewUpload = 'Y';
            }

            woundListPayload.push({
                SQL_ACTION: sqlAction,
                WOUND_SORT: w.id,
                WOUND_LENGTH: w.l,
                WOUND_WIDTH: w.w,
                WOUND_DEPTH: w.d,
                UPLOAD: isNewUpload,
                IMAGE_NAME: finalImageName,
            });
        }

        if (hasFilesToUpload) {
            console.log('Uploading wound images...');
            const uploadRes = await request.post('/servlet/api/uploadImages', formData, {
                headers: { 'Content-Type': 'multipart/form-data' },
            });
            console.log('Images upload response:', uploadRes);
        }

        // 操作者帳號（最多 10 字元）
        const currentUsername = authService.getUsername() || '';
        const operatorUsername = (
            currentUsername.startsWith('C') ? 'patient' : currentUsername
        ).substring(0, 10);

        // 建立者使用病患本人的 patient_id (使用者 ID)，避免長 case_id 被截斷，與健康篩檢一致
        const patientUsername = (patientData.PATIENT_ID || rawCaseId).substring(0, 10);

        // 2. 準備居家探視紀錄主表 JSON
        const homeVisitPayload = {
            sqlAction: sqlAction,
            case_id: rawCaseId,
            report_no: patientData.REPORT_NO || '',
            record_date: recordData.form.RECORD_DATE
                ? recordData.form.RECORD_DATE.replace(/-/g, '')
                : '',
            record_time: recordData.form.RECORD_TIME
                ? recordData.form.RECORD_TIME.replace(/:/g, '')
                : '',
            age: patientData.AGE,
            feeling: recordData.form.FEELING || '1',
            sbp: recordData.form.SBP,
            dbp: recordData.form.DBP,
            fbs: recordData.form.FBS,
            fbs_mmol: recordData.localState.fbs_mmol,
            rbs: recordData.form.RBS,
            rbs_mmol: recordData.localState.rbs_mmol,
            pulse: recordData.form.PULSE,
            spo2: recordData.form.SPO2,
            temperature: recordData.form.TEMPERATURE,
            respiration: recordData.form.RESPIRATION,
            remark: recordData.form.REMARK || '',
            wound: recordData.localState.hasWound,
            dressing: recordData.localState.dressing ? true : false,
            status: 11,
            device_name: 'web',
            isdc: false,
            create_username: patientUsername,
            modify_username: operatorUsername,
            receive_case_id: rawCaseId,
            receive_report_no: patientData.REPORT_NO || '',
        };

        const finalPayload = [
            {
                HOME_VISIT: homeVisitPayload,
                WOUNDS: woundListPayload,
            },
        ];

        console.log('Saving home visit data...', finalPayload);
        const resList = (await request.post(
            '/servlet/api/saveHomeVisitData',
            finalPayload,
        )) as any[];
        console.log('Save response:', resList);

        if (resList && resList.length > 0 && resList[0].EXCEPTION) {
            throw new Error(resList[0].EXCEPTION);
        }

        alert(t('save_success_home'));

        // 重置狀態與表單
        patientData.REPORT_NO = '';
        if (recordRef.value) {
            recordRef.value.resetForm();
        }

        // 刷新列表與圖庫
        if (historyRef.value) {
            historyRef.value.fetchHistory();
        }
        if (woundRef.value) {
            woundRef.value.fetchHistory();
        }

        // 切換至歷史紀錄頁籤
        activeValue.value = '1';
    } catch (error: any) {
        console.error('Save failed:', error);
        alert(t('save_failed') + ': ' + (error.message || error));
    }
};

/**
 * 編輯歷史紀錄 (回填資料到表單)
 */
const handleEditRecord = async (payload: { reportNo: string; record: any }) => {
    console.log('Received edit record event:', payload);
    const record = payload.record;
    if (record) {
        patientData.REPORT_NO = payload.reportNo;
        activeValue.value = '0';

        let retries = 10;
        while (!recordRef.value && retries > 0) {
            await nextTick();
            await new Promise((resolve) => setTimeout(resolve, 50));
            retries--;
        }

        if (recordRef.value) {
            recordRef.value.setFormData(record);
            console.log('Form re-populated successfully.');
        } else {
            console.error('Record reference is missing.');
        }
    }
};

/**
 * 取消編輯
 */
const cancelEdit = () => {
    patientData.REPORT_NO = '';
    if (recordRef.value) {
        recordRef.value.resetForm();
    }
};

const onPatientSelected = (patient: PatientListItem): void => {
    selectedCaseId.value = patient.CASE_ID;
    patientData.CASE_ID = patient.CASE_ID;
    patientData.REPORT_NO = '';
    fetchPatientData();
};

// 監聽頁籤切換
watch(activeValue, async (newVal) => {
    if (newVal === '1') {
        await nextTick();
        if (historyRef.value) {
            historyRef.value.fetchHistory();
        }
    } else if (newVal === '2') {
        await nextTick();
        if (woundRef.value) {
            woundRef.value.fetchHistory();
        }
    }
});

onMounted((): void => {
    fetchPatientData();
});
</script>

<template>
    <div class="p-2 md:p-3">
        <Fluid>
            <template v-if="!isPatientRole && !selectedCaseId">
                <div class="card border-none shadow-sm">
                    <PatientPickerPanel @select="onPatientSelected" />
                </div>
            </template>
            <template v-else>
                <PatientInfoHeader
                    theme="green"
                    :caseId="patientData.CASE_ID"
                    :patientId="patientData.PATIENT_ID"
                    :sex="patientData.SEX"
                    :firstName="patientData.FIRST_NAME"
                    :lastName="patientData.LAST_NAME"
                    :age="patientData.AGE"
                    :birth="formatDateToSlash(patientData.BIRTH)"
                    :isLoading="!patientData.FIRST_NAME && !patientData.LAST_NAME"
                />

                <div class="card border-none shadow-sm">
                    <Tabs v-model:value="activeValue">
                        <TabList>
                            <Tab v-if="!isPatientRole" value="0"
                                ><i class="pi pi-pencil mr-2"></i>{{ t('tab_record') }}</Tab
                            >
                            <Tab value="1"
                                ><i class="pi pi-list mr-2"></i>{{ t('tab_history') }}</Tab
                            >
                            <Tab v-if="!isPatientRole" value="2"
                                ><i class="pi pi-image mr-2"></i>{{ t('tab_wound') }}</Tab
                            >
                        </TabList>

                        <TabPanels>
                            <TabPanel v-if="!isPatientRole" value="0">
                                <HomeVisitRecord
                                    ref="recordRef"
                                    :patientSex="patientData.SEX"
                                    :patientAge="patientData.AGE"
                                />
                                <FormSaveFooter
                                    :showCancel="!!patientData.REPORT_NO"
                                    saveIcon="pi pi-save"
                                    @cancel="cancelEdit"
                                    @save="saveForm"
                                />
                            </TabPanel>

                            <TabPanel value="1">
                                <HomeVisitHistory
                                    ref="historyRef"
                                    :caseId="patientData.CASE_ID"
                                    :isPatientRole="isPatientRole"
                                    @edit-record="handleEditRecord"
                                />
                            </TabPanel>

                            <TabPanel v-if="!isPatientRole" value="2">
                                <HomeVisitWound ref="woundRef" :caseId="patientData.CASE_ID" />
                            </TabPanel>
                        </TabPanels>
                    </Tabs>
                </div>
            </template>

            <Dialog
                v-model:visible="isImgModalOpen"
                modal
                :header="t('img_preview')"
                :style="{ width: '50vw' }"
                :breakpoints="{ '960px': '75vw', '641px': '100vw' }"
            >
                <div class="flex justify-content-center p-3">
                    <img :src="zoomedImgSrc" class="max-w-full border-round shadow-2" />
                </div>
            </Dialog>
        </Fluid>
    </div>
</template>

<style scoped>
:deep(.p-tablist-tab-list) {
    border-bottom: 2px solid #e2e8f0;
}
:deep(.p-tabpanels) {
    padding: 0;
}
:deep(.p-card-body) {
    padding: 1rem;
}

html.dark :deep(.p-tablist-tab-list),
html.dark :deep(.p-tablist) {
    background-color: var(--surface-overlay) !important;
    border-bottom-color: var(--color-border) !important;
}
</style>
