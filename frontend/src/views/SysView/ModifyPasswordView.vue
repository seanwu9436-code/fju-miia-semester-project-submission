<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter } from 'vue-router';

import LocaleSwitcher from '../../components/LocaleSwitcher.vue';

// 引入 PrimeVue 組件
import Button from 'primevue/button';
import Card from 'primevue/card';
import Dialog from 'primevue/dialog';
import Fluid from 'primevue/fluid';
import InputGroup from 'primevue/inputgroup';
import InputGroupAddon from 'primevue/inputgroupaddon';
import InputText from 'primevue/inputtext';
import Password from 'primevue/password';

const router = useRouter();
const { t } = useI18n();

const userData = reactive({
    USERNAME: 'admin',
    FIRST_NAME: 'Xiao-mei',
    MIDDLE_NAME: '',
    SURNAME: 'Wang',
});

const pwdForm = reactive({
    PASSWORD: '',
    C_PASSWORD: '',
});

const isModalOpen = ref(false);

// 必填與安全防呆檢查
const doSave = () => {
    if (!pwdForm.PASSWORD) {
        alert(t('input_pwd_prompt') || 'Please input Password.');
        return;
    }
    if (!pwdForm.C_PASSWORD) {
        alert(t('input_cpwd_prompt') || 'Please input Confirm New Password.');
        return;
    }
    if (pwdForm.PASSWORD !== pwdForm.C_PASSWORD) {
        alert(
            t('pwd_mismatch_err') ||
                'The password field and the confirm password field do not match!',
        );
        return;
    }

    // 模擬 API 呼叫
    console.log('Updating password successfully with payload:', pwdForm.PASSWORD);

    // 觸發顯示 PrimeVue Dialog 成功彈窗
    isModalOpen.value = true;
};

const doBack = () => router.push('/');

const handleModalClose = () => {
    pwdForm.PASSWORD = '';
    pwdForm.C_PASSWORD = '';
    isModalOpen.value = false;
    router.push('/'); // 儲存成功後安全回首頁
};
</script>

<template>
    <div class="p-2 md:p-4">
        <Fluid>
            <div class="flex justify-between align-items-center mb-4 px-2">
                <h1 class="text-2xl font-bold text-blue-800 m-0">
                    {{ t('change_pwd_title') || 'Change Password' }}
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

            <div class="grid justify-content-center">
                <div class="col-12 md:col-8 lg:col-6">
                    <Card class="mb-4 shadow-sm border-none overflow-hidden bg-blue-50">
                        <template #title>
                            <span class="text-sm font-bold text-600"
                                ><i class="pi pi-user mr-2"></i
                                >{{ t('user_info_header') || 'User Account Info' }}</span
                            >
                        </template>
                        <template #content>
                            <div class="grid p-fluid">
                                <div class="col-12 md:col-4">
                                    <InputGroup>
                                        <InputGroupAddon class="text-xs font-bold bg-gray-100"
                                            >UserName</InputGroupAddon
                                        >
                                        <InputText
                                            v-model="userData.USERNAME"
                                            readonly
                                            class="bg-white"
                                        />
                                    </InputGroup>
                                </div>
                                <div class="col-12 md:col-4">
                                    <InputGroup>
                                        <InputGroupAddon class="text-xs font-bold bg-gray-100"
                                            >Firstname</InputGroupAddon
                                        >
                                        <InputText
                                            v-model="userData.FIRST_NAME"
                                            readonly
                                            class="bg-white"
                                        />
                                    </InputGroup>
                                </div>
                                <div class="col-12 md:col-4">
                                    <InputGroup>
                                        <InputGroupAddon class="text-xs font-bold bg-gray-100"
                                            >Surname</InputGroupAddon
                                        >
                                        <InputText
                                            v-model="userData.SURNAME"
                                            readonly
                                            class="bg-white"
                                        />
                                    </InputGroup>
                                </div>
                            </div>
                        </template>
                    </Card>

                    <Card class="shadow-md border-none overflow-hidden">
                        <template #title>
                            <span class="text-sm font-bold text-red-600"
                                ><i class="pi pi-key mr-2"></i
                                >{{ t('change_pwd_header') || 'Change New Password' }}</span
                            >
                        </template>
                        <template #content>
                            <div class="flex flex-column gap-4 mt-2">
                                <div class="flex flex-column gap-2 p-fluid">
                                    <label class="font-bold text-sm text-700"
                                        ><span class="text-red-500">*</span> New Password</label
                                    >
                                    <Password
                                        v-model="pwdForm.PASSWORD"
                                        toggleMask
                                        :feedback="false"
                                        placeholder="Enter new password"
                                    />
                                </div>

                                <div class="flex flex-column gap-2 p-fluid">
                                    <label class="font-bold text-sm text-700"
                                        ><span class="text-red-500">*</span> Confirm Password</label
                                    >
                                    <Password
                                        v-model="pwdForm.C_PASSWORD"
                                        toggleMask
                                        :feedback="false"
                                        placeholder="Confirm your password"
                                    />
                                </div>

                                <div class="mt-2 p-fluid">
                                    <Button
                                        :label="t('save_new_pwd') || 'SAVE NEW PASSWORD'"
                                        icon="pi pi-check-circle"
                                        severity="success"
                                        size="large"
                                        class="text-white font-bold"
                                        @click="doSave"
                                    />
                                </div>
                            </div>
                        </template>
                    </Card>
                </div>
            </div>

            <Dialog
                v-model:visible="isModalOpen"
                modal
                :header="t('sys_msg_title') || 'System Message'"
                :style="{ width: '30vw' }"
                :breakpoints="{ '960px': '50vw', '641px': '90vw' }"
                :closable="false"
            >
                <div class="flex flex-column align-items-center gap-3 py-4 text-center">
                    <i class="pi pi-check-circle text-green-500 text-5xl"></i>
                    <span class="text-lg font-bold text-green-800">PASSWORD SAVE SUCCESS.</span>
                </div>
                <template #footer>
                    <div class="flex justify-content-center w-full">
                        <Button
                            :label="t('close')"
                            severity="secondary"
                            class="px-5"
                            @click="handleModalClose"
                        />
                    </div>
                </template>
            </Dialog>
        </Fluid>
    </div>
</template>

<style scoped>
/* 密碼重設自訂精簡樣式 */
:deep(.p-password input) {
    width: 100%;
}
</style>
