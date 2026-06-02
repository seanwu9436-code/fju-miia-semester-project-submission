<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter } from 'vue-router';
import LocaleSwitcher from '../../components/LocaleSwitcher.vue';
import request from '../../utils/request';

// 引入 PrimeVue 組件
import Button from 'primevue/button';
import Card from 'primevue/card';
import Checkbox from 'primevue/checkbox';
import Column from 'primevue/column';
import DataTable from 'primevue/datatable';
import Dialog from 'primevue/dialog';
import Fluid from 'primevue/fluid';
import InputGroup from 'primevue/inputgroup';
import InputGroupAddon from 'primevue/inputgroupaddon';
import InputText from 'primevue/inputtext';
import Select from 'primevue/select';

const router = useRouter();
const { t } = useI18n();

// 搜尋條件
const searchFilter = reactive({
    USERNAME: '',
    FIRST_NAME: '',
    MIDDLE_NAME: '',
    SURNAME: '',
    FACILITY_ID: '',
});

// 3. 使用者編輯表單資料大寫化
const userForm = reactive<UserEditForm>({
    USERNAME: '',
    PASSWORD_RAW: '',
    FIRST_NAME: '',
    MIDDLE_NAME: '',
    SURNAME: '',
    JOB_ID: '',
    FACILITY_ID: '',
    ROLE: '',
    INACTIVATE: 'N',
    CHANGE_PWD: false,
    SQL_ACTION: 'I',
});

const facilityList = ref<{ ID: string; NAME: string }[]>([]);
const jobList = ref<{ ID: string; NAME: string }[]>([]);
const roleList = ref<{ ID: string; NAME: string }[]>([]);
const userListData = ref<UserListItem[]>([]);

onMounted(async () => {
    try {
        const masterData = (await request.get('/servlet/api/getMasterData')) as {
            facilities: { ID: string; NAME: string }[];
            jobs: { ID: string; NAME: string }[];
            roles: { ID: string; NAME: string }[];
        };
        facilityList.value = masterData.facilities || [];
        jobList.value = masterData.jobs || [];
        roleList.value = masterData.roles || [];
    } catch (error) {
        console.error('取得主檔資料失敗:', error);
    }
});

const showPassword = ref(false);
const togglePassword = () => {
    showPassword.value = !showPassword.value;
};

const isModalOpen = ref(false);

const fetchUserList = async (): Promise<void> => {
    try {
        const rawData = (await request.post('/servlet/api/doQueryUser', {
            USERNAME: searchFilter.USERNAME || '',
            FIRST_NAME: searchFilter.FIRST_NAME || '',
            SURNAME: searchFilter.SURNAME || '',
            FACILITY_ID: searchFilter.FACILITY_ID || '',
        })) as UserListItem[];
        userListData.value = rawData || [];
    } catch (error) {
        console.error('查詢使用者失敗:', error);
    }
};

const doQuery = async (): Promise<void> => {
    if (!searchFilter.USERNAME && !searchFilter.FIRST_NAME && !searchFilter.SURNAME) {
        alert(t('condition_prompt') || 'Please input at least one condition!');
        return;
    }
    await fetchUserList();
};

const openModal = async (action: 'I' | 'U', username = ''): Promise<void> => {
    userForm.SQL_ACTION = action;
    if (action === 'I') {
        Object.assign(userForm, {
            USERNAME: '',
            PASSWORD_RAW: '',
            FIRST_NAME: '',
            MIDDLE_NAME: '',
            SURNAME: '',
            JOB_ID: '',
            FACILITY_ID: '',
            ROLE: '',
            INACTIVATE: 'N',
            CHANGE_PWD: true,
        });
    } else {
        try {
            const rawData = (await request.post('/servlet/api/doQueryUser', {
                USERNAME: username,
            })) as UserListItem[];
            const found = rawData && rawData.length > 0 ? rawData[0] : null;
            if (found) {
                userForm.USERNAME = found.USERNAME;
                userForm.FIRST_NAME = found.FIRST_NAME;
                userForm.MIDDLE_NAME = found.MIDDLE_NAME;
                userForm.SURNAME = found.SURNAME;
            } else {
                userForm.USERNAME = username;
            }
        } catch (error) {
            console.error('取得使用者資料失敗:', error);
            userForm.USERNAME = username;
        }
        userForm.CHANGE_PWD = false;
        userForm.PASSWORD_RAW = '';
    }
    isModalOpen.value = true;
};

const doSave = async (): Promise<void> => {
    if (!userForm.USERNAME || !userForm.FIRST_NAME || !userForm.SURNAME) {
        alert(t('required_prompt'));
        return;
    }
    if (userForm.CHANGE_PWD && !userForm.PASSWORD_RAW) {
        alert(t('input_pwd_prompt'));
        return;
    }
    try {
        await request.post('/servlet/api/saveUserData', { ...userForm });
        isModalOpen.value = false;
        await fetchUserList();
    } catch (error) {
        console.error('儲存使用者資料失敗:', error);
        alert(t('save_retry'));
    }
};

const doBack = () => router.push('/');
</script>

<template>
    <div class="p-2 md:p-4">
        <Fluid>
            <div class="flex justify-between align-items-center mb-4 px-2">
                <h1 class="text-2xl font-bold text-green-800 m-0">
                    {{ t('user_mgmt_title') || 'User Management' }}
                </h1>
                <div class="flex gap-2">
                    <LocaleSwitcher />
                    <Button
                        :label="t('back')"
                        icon="pi pi-arrow-left"
                        severity="secondary"
                        size="small"
                        @click="doBack"
                    />
                </div>
            </div>

            <Card class="mb-4 shadow-sm border-none overflow-hidden bg-lightgreen-fade">
                <template #content>
                    <div class="grid p-fluid">
                        <div class="col-12 md:col-4">
                            <InputGroup>
                                <InputGroupAddon class="text-xs bg-gray-100 min-w-7rem font-bold"
                                    >UserName</InputGroupAddon
                                >
                                <InputText v-model="searchFilter.USERNAME" />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-4">
                            <InputGroup>
                                <InputGroupAddon class="text-xs bg-gray-100 min-w-7rem font-bold"
                                    >Surname</InputGroupAddon
                                >
                                <InputText v-model="searchFilter.SURNAME" />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-4 flex gap-2">
                            <Button
                                :label="t('search')"
                                icon="pi pi-search"
                                severity="info"
                                @click="doQuery"
                                class="w-full"
                            />
                            <Button
                                :label="t('create_new') || 'Create New'"
                                icon="pi pi-plus"
                                severity="success"
                                @click="openModal('I')"
                                class="w-full text-white"
                            />
                        </div>
                    </div>
                </template>
            </Card>

            <div class="card border-none shadow-md overflow-hidden">
                <DataTable
                    :value="userListData"
                    stripedRows
                    responsiveLayout="stack"
                    breakpoint="960px"
                    class="p-datatable-sm"
                >
                    <Column
                        field="USERNAME"
                        header="UserName"
                        class="font-bold text-blue-700"
                    ></Column>
                    <Column field="FIRST_NAME" header="First Name"></Column>
                    <Column field="SURNAME" header="Surname"></Column>
                    <Column field="JOB_NAME" header="Job"></Column>
                    <Column field="FACILITY_NAME" header="Facility"></Column>
                    <Column header="Action" class="text-center" style="width: 8rem">
                        <template #body="slotProps">
                            <Button
                                :label="t('modify')"
                                icon="pi pi-user-edit"
                                severity="warn"
                                size="small"
                                class="text-white"
                                @click="openModal('U', slotProps.data.USERNAME)"
                            />
                        </template>
                    </Column>
                </DataTable>
            </div>

            <Dialog
                v-model:visible="isModalOpen"
                modal
                :header="t('user_window_title') || 'UserName Data Window'"
                :style="{ width: '60vw' }"
                :breakpoints="{ '960px': '85vw', '641px': '100vw' }"
            >
                <div class="grid p-fluid mt-2">
                    <div class="col-12 md:col-6 mb-2">
                        <label class="block mb-2 font-bold text-700"
                            ><span class="text-red-500">*</span> UserName</label
                        >
                        <InputText
                            v-model="userForm.USERNAME"
                            :disabled="userForm.SQL_ACTION === 'U'"
                        />
                    </div>

                    <div class="col-12 md:col-6 mb-2">
                        <div class="flex align-items-center gap-2 mb-2">
                            <Checkbox
                                v-model="userForm.CHANGE_PWD"
                                :binary="true"
                                inputId="change_pwd_check"
                            />
                            <label for="change_pwd_check" class="font-bold text-700 cursor-pointer"
                                >Change Password</label
                            >
                        </div>
                        <div class="position-relative" v-if="userForm.CHANGE_PWD">
                            <InputGroup>
                                <InputText
                                    :type="showPassword ? 'text' : 'password'"
                                    v-model="userForm.PASSWORD_RAW"
                                />
                                <InputGroupAddon
                                    class="bg-white cursor-pointer"
                                    @click="togglePassword"
                                >
                                    <i
                                        :class="['pi', showPassword ? 'pi-eye-slash' : 'pi-eye']"
                                    ></i>
                                </InputGroupAddon>
                            </InputGroup>
                        </div>
                    </div>

                    <div class="col-12 md:col-4 mb-2">
                        <label class="block mb-2 font-bold text-700">Status</label>
                        <Select
                            v-model="userForm.INACTIVATE"
                            :options="[
                                { label: 'Active', value: 'N' },
                                { label: 'Inactivate', value: 'Y' },
                            ]"
                            optionLabel="label"
                            optionValue="value"
                        />
                    </div>

                    <div class="col-12 md:col-4 mb-2">
                        <label class="block mb-2 font-bold text-700"
                            ><span class="text-red-500">*</span> First Name</label
                        >
                        <InputText v-model="userForm.FIRST_NAME" />
                    </div>
                    <div class="col-12 md:col-4 mb-2">
                        <label class="block mb-2 font-bold text-700">Middle Name</label>
                        <InputText v-model="userForm.MIDDLE_NAME" />
                    </div>
                    <div class="col-12 md:col-4 mb-2">
                        <label class="block mb-2 font-bold text-700"
                            ><span class="text-red-500">*</span> Surname</label
                        >
                        <InputText v-model="userForm.SURNAME" />
                    </div>

                    <div class="col-12 md:col-4 mb-2">
                        <label class="block mb-2 font-bold text-700">Job</label>
                        <Select
                            v-model="userForm.JOB_ID"
                            :options="jobList"
                            optionLabel="NAME"
                            optionValue="ID"
                        />
                    </div>
                    <div class="col-12 md:col-4 mb-2">
                        <label class="block mb-2 font-bold text-700">Facility</label>
                        <Select
                            v-model="userForm.FACILITY_ID"
                            :options="facilityList"
                            optionLabel="NAME"
                            optionValue="ID"
                        />
                    </div>
                    <div class="col-12 md:col-4 mb-2">
                        <label class="block mb-2 font-bold text-700">Role</label>
                        <Select
                            v-model="userForm.ROLE"
                            :options="roleList"
                            optionLabel="NAME"
                            optionValue="ID"
                        />
                    </div>
                </div>

                <template #footer>
                    <Button
                        :label="t('close')"
                        icon="pi pi-times"
                        severity="secondary"
                        text
                        @click="isModalOpen = false"
                    />
                    <Button
                        :label="t('save')"
                        icon="pi pi-check"
                        severity="success"
                        @click="doSave"
                    />
                </template>
            </Dialog>
        </Fluid>
    </div>
</template>

<style scoped>
.cursor-pointer {
    cursor: pointer;
}
bg-lightgreen-fade {
    background-color: #f1f8e9;
}
</style>
