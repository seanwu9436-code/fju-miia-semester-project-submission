<script setup lang="ts">
import Button from 'primevue/button';
import Card from 'primevue/card';
import InputText from 'primevue/inputtext';
import Message from 'primevue/message';
import Select from 'primevue/select';
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { useGoogleAuthStore } from '../stores/googleAuthStore';
import { authService } from '../utils/auth';
import request from '../utils/request';

const router = useRouter();
const googleAuthStore = useGoogleAuthStore();

const firstName = ref('');
const lastName = ref('');
const sex = ref('');
const birth = ref('');
const loading = ref(false);
const errorMessage = ref('');

const sexOptions = [
    { label: 'Male', value: '1' },
    { label: 'Female', value: '2' },
];

onMounted(() => {
    if (!googleAuthStore.hasPending()) {
        router.replace('/login');
        return;
    }
    firstName.value = googleAuthStore.firstName;
    lastName.value = googleAuthStore.lastName;
});

const handleSubmit = async () => {
    errorMessage.value = '';

    if (!firstName.value.trim() || !sex.value || !birth.value) {
        errorMessage.value = '請填寫所有必填欄位';
        return;
    }

    loading.value = true;
    try {
        const response = (await request.post('/servlet/api/auth/google/register', {
            pending_token: googleAuthStore.pendingToken,
            first_name: firstName.value.trim(),
            last_name: lastName.value.trim(),
            sex: sex.value,
            birth: birth.value.replace(/-/g, ''),
        })) as {
            status: string;
            token: string;
            username: string;
            role_id?: string;
            case_id?: string;
            first_name?: string;
            last_name?: string;
            message?: string;
        };

        if (response && response.status === 'success') {
            googleAuthStore.clear();
            authService.setToken(response.token);
            authService.setUsername(response.username);
            authService.setRoleId('patient');
            if (response.case_id) {
                authService.setCaseId(response.case_id);
            }
            authService.setFirstName(response.first_name || firstName.value);
            authService.setLastName(response.last_name || lastName.value);
            router.push('/menu');
        } else {
            errorMessage.value = response.message || '註冊失敗，請稍後再試。';
        }
    } catch {
        errorMessage.value = '系統連線異常，請稍後再試。';
    } finally {
        loading.value = false;
    }
};
</script>

<template>
    <div
        class="complete-page flex flex-column align-items-center justify-content-center min-h-screen p-4"
    >
        <div class="text-center mb-5">
            <div class="icon-wrap mb-3 mx-auto">
                <i class="pi pi-user-plus icon"></i>
            </div>
            <h1 class="text-3xl font-bold text-800 mb-2">完成註冊</h1>
            <p class="text-500 m-0">請填寫以下資訊以完成帳號建立</p>
        </div>

        <div class="w-full max-w-30rem mb-3" v-if="errorMessage">
            <Message severity="error" variant="simple">{{ errorMessage }}</Message>
        </div>

        <Card class="w-full max-w-30rem shadow-4 border-none">
            <template #content>
                <div class="flex flex-column gap-3 p-2">
                    <div class="flex gap-2">
                        <div class="flex flex-column gap-2 flex-1">
                            <label class="font-semibold text-600 text-sm"
                                >名字 <span class="text-red-500">*</span></label
                            >
                            <InputText
                                v-model="firstName"
                                placeholder="First name"
                                class="w-full"
                            />
                        </div>
                        <div class="flex flex-column gap-2 flex-1">
                            <label class="font-semibold text-600 text-sm">姓氏</label>
                            <InputText v-model="lastName" placeholder="Last name" class="w-full" />
                        </div>
                    </div>

                    <div class="flex flex-column gap-2">
                        <label class="font-semibold text-600 text-sm"
                            >性別 <span class="text-red-500">*</span></label
                        >
                        <Select
                            v-model="sex"
                            :options="sexOptions"
                            option-label="label"
                            option-value="value"
                            placeholder="請選擇性別"
                        />
                    </div>

                    <div class="flex flex-column gap-2">
                        <label class="font-semibold text-600 text-sm"
                            >出生日期 <span class="text-red-500">*</span></label
                        >
                        <InputText v-model="birth" type="date" />
                    </div>

                    <Button
                        label="完成並登入"
                        icon="pi pi-check"
                        class="w-full mt-2 font-bold border-none complete-btn"
                        size="large"
                        :loading="loading"
                        @click="handleSubmit"
                    />
                </div>
            </template>
        </Card>
    </div>
</template>

<style scoped>
.complete-page {
    background: #f8f9fa;
    min-height: 100vh;
}
.icon-wrap {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 64px;
    height: 64px;
    border-radius: 20px;
    background: linear-gradient(135deg, #10b981 0%, #6366f1 100%);
    box-shadow: 0 8px 24px rgba(16, 185, 129, 0.35);
}
.icon {
    font-size: 2rem;
    color: #fff;
}
.complete-btn {
    background: linear-gradient(135deg, #10b981 0%, #6366f1 100%) !important;
    transition: all 0.3s ease;
}
.complete-btn:hover {
    filter: brightness(1.08);
    transform: translateY(-1.5px);
}
:deep(.p-card-body) {
    padding: 1.25rem;
}
:deep(.p-card-content) {
    padding: 0;
}
</style>
