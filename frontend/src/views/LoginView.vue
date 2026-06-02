<script setup lang="ts">
import Button from 'primevue/button';
import Card from 'primevue/card';
import InputText from 'primevue/inputtext';
import Message from 'primevue/message';
import Password from 'primevue/password';
import { computed, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter } from 'vue-router';
import LocaleSwitcher from '../components/LocaleSwitcher.vue';
import { useGoogleAuthStore } from '../stores/googleAuthStore';
import { useThemeStore } from '../stores/themeStore';
import { authService } from '../utils/auth';
import request from '../utils/request';

const router = useRouter();
const { t } = useI18n();
const themeStore = useThemeStore();
const googleAuthStore = useGoogleAuthStore();

const isDarkMode = computed(() => themeStore.isDark);

const toggleTheme = (): void => {
    themeStore.toggleTheme();
};

// 登入模式，預設優先顯示使用者登入
const loginMode = ref<'staff' | 'case'>('case');

// 帳號密碼登入
const username = ref('');
const password = ref('');

// 使用者登入
const caseUsername = ref('');
const casePassword = ref('');

const loading = ref(false);
const errorMessage = ref('');

// 帳號密碼登入
const handleLogin = async () => {
    errorMessage.value = '';

    if (!username.value || !password.value) {
        errorMessage.value = '請輸入帳號與密碼';
        return;
    }

    loading.value = true;
    try {
        const response = (await request.post('/servlet/api/login', {
            username: username.value,
            password: password.value,
        })) as LoginResponse;

        if (response && response.status === 'success') {
            authService.setToken(response.token);
            authService.setUsername(response.username);
            authService.setRoleId(response.role_id || '');
            authService.setFirstName(response.first_name || '');
            router.push('/menu');
        } else {
            errorMessage.value = response.message || '帳號或密碼錯誤，請重新輸入。';
        }
    } catch (error) {
        errorMessage.value =
            (error as { message?: string }).message || '系統連線異常，請稍後再試。';
    } finally {
        loading.value = false;
    }
};

const googleLoading = ref(false);

const handleGoogleLogin = async () => {
    googleLoading.value = true;
    try {
        const redirectUri = window.location.origin + '/login';
        const res = (await request.get('/servlet/api/auth/google/init', {
            params: { redirect_uri: redirectUri },
        })) as { url: string };
        window.location.href = res.url;
    } catch {
        errorMessage.value = 'Google 登入初始化失敗，請稍後再試。';
        googleLoading.value = false;
    }
};

const handleGoogleCallback = async (code: string) => {
    googleLoading.value = true;
    errorMessage.value = '';
    const redirectUri = window.location.origin + '/login';
    try {
        const response = (await request.post('/servlet/api/auth/google/callback', {
            code,
            redirect_uri: redirectUri,
        })) as LoginResponse & { pending_token?: string };

        window.history.replaceState({}, '', '/login');

        if (response && response.status === 'success') {
            authService.setToken(response.token);
            authService.setUsername(response.username);
            authService.setRoleId('patient');
            if (response.case_id) {
                authService.setCaseId(response.case_id);
            }
            authService.setFirstName(response.first_name || '');
            router.push('/menu');
        } else if (response && response.status === 'needs_registration') {
            googleAuthStore.setPending(
                response.pending_token || '',
                response.first_name || '',
                response.last_name || '',
            );
            router.push('/google-complete');
        } else {
            errorMessage.value = response.message || 'Google 登入失敗，請稍後再試。';
        }
    } catch {
        errorMessage.value = 'Google 登入失敗，請稍後再試。';
    } finally {
        googleLoading.value = false;
    }
};

// Handle Google OAuth callback on page load
const urlParams = new URLSearchParams(window.location.search);
const googleCode = urlParams.get('code');
if (googleCode) {
    loginMode.value = 'case';
    handleGoogleCallback(googleCode);
}

const handleCaseLogin = async () => {
    errorMessage.value = '';

    if (!caseUsername.value.trim() || !casePassword.value) {
        errorMessage.value = '請輸入帳號與密碼';
        return;
    }

    loading.value = true;
    try {
        const response = (await request.post('/servlet/api/loginByCaseId', {
            username: caseUsername.value.trim(),
            password: casePassword.value,
        })) as LoginResponse;

        if (response && response.status === 'success') {
            // 把 case_id 補上 "C" 前綴後存起來
            const fullCaseId = 'C' + (response.case_id || response.username || '');
            authService.setToken(response.token);
            authService.setUsername(fullCaseId);
            authService.setRoleId(response.role_id || 'patient');
            authService.setCaseId(fullCaseId);
            authService.setFirstName(response.first_name || '');
            authService.setLastName(response.last_name || '');
            router.push('/menu');
        } else {
            errorMessage.value = response.message || '帳號或密碼錯誤，請確認後重試。';
        }
    } catch (error) {
        errorMessage.value =
            (error as { message?: string }).message || '系統連線異常，請稍後再試。';
    } finally {
        loading.value = false;
    }
};
</script>

<template>
    <div
        class="login-page flex flex-column min-h-screen p-4"
        :style="{ backgroundColor: isDarkMode ? '#0d0d0d' : '#f8f9fa' }"
    >
        <!-- 頂部語言選擇與主題切換，置於正常流頂部列，避免覆蓋下方內容 -->
        <div class="flex align-items-center justify-content-end gap-3 w-full">
            <span class="text-sm font-bold text-500">{{ t('lang_label') }}</span>
            <LocaleSwitcher />
            <Button
                :icon="isDarkMode ? 'pi pi-moon' : 'pi pi-sun'"
                variant="text"
                @click="toggleTheme"
                class="p-0 text-500"
            />
        </div>

        <!-- 主內容區，置於可伸縮容器並垂直置中，與頂部列分離以避免覆蓋 -->
        <div
            class="login-content flex flex-column align-items-center justify-content-center flex-grow-1 w-full"
        >
            <!-- 標題區 -->
            <div class="text-center mb-5">
                <div class="login-icon-wrap mb-3 mx-auto">
                    <i class="pi pi-heart-fill login-icon"></i>
                </div>
                <h1 class="text-4xl font-bold text-800 mb-2">{{ t('login_title') }}</h1>
                <h2 class="text-xl text-500 m-0 font-normal">{{ t('login_subtitle') }}</h2>
            </div>

            <!-- 錯誤訊息 -->
            <div class="w-full max-w-30rem mb-3" v-if="errorMessage">
                <Message severity="error" variant="simple">
                    {{ errorMessage }}
                </Message>
            </div>

            <!-- 登入模式切換 Tab -->
            <div class="mode-tabs flex border-round-lg overflow-hidden mb-4 w-full max-w-30rem">
                <button
                    id="tab-case-login"
                    class="tab-btn flex-1 py-2 font-semibold text-sm transition-all"
                    :class="loginMode === 'case' ? 'tab-active' : 'tab-inactive'"
                    @click="
                        loginMode = 'case';
                        errorMessage = '';
                    "
                >
                    <i class="pi pi-id-card mr-1"></i> {{ t('case_login_tab') }}
                </button>
                <button
                    id="tab-staff-login"
                    class="tab-btn flex-1 py-2 font-semibold text-sm transition-all"
                    :class="loginMode === 'staff' ? 'tab-active' : 'tab-inactive'"
                    @click="
                        loginMode = 'staff';
                        errorMessage = '';
                    "
                >
                    <i class="pi pi-user mr-1"></i> {{ t('staff_login_tab') }}
                </button>
            </div>

            <!-- 登入表單卡片，寬度與上方分頁一致，避免斷點跳動造成不一致 -->
            <div class="w-full max-w-30rem">
                <!-- ── 帳號密碼登入 ── -->
                <div v-if="loginMode === 'staff'" class="w-full">
                    <Card class="login-card cursor-default shadow-4 border-none overflow-hidden">
                        <template #content>
                            <div class="flex flex-column gap-3 p-2">
                                <div class="flex align-items-center gap-3 mb-2">
                                    <div
                                        class="w-3rem h-3rem flex align-items-center justify-content-center border-round-xl shadow-2 bg-blue-500 flex-shrink-0"
                                    >
                                        <i class="pi pi-lock text-xl text-white"></i>
                                    </div>
                                    <span class="text-xl font-bold text-700">{{
                                        t('staff_login_tab')
                                    }}</span>
                                </div>

                                <div class="flex flex-column gap-2">
                                    <label for="username" class="font-semibold text-600 text-sm">{{
                                        t('username_lbl')
                                    }}</label>
                                    <InputText
                                        id="username"
                                        v-model="username"
                                        :placeholder="t('username_placeholder')"
                                        @keyup.enter="handleLogin"
                                    />
                                </div>

                                <div class="flex flex-column gap-2">
                                    <label for="password" class="font-semibold text-600 text-sm">{{
                                        t('password_lbl')
                                    }}</label>
                                    <Password
                                        id="password"
                                        v-model="password"
                                        :placeholder="t('password_placeholder')"
                                        :feedback="false"
                                        toggleMask
                                        fluid
                                        @keyup.enter="handleLogin"
                                    />
                                </div>

                                <Button
                                    id="btn-staff-login"
                                    :label="t('login_btn')"
                                    icon="pi pi-sign-in"
                                    class="w-full mt-1 font-bold login-main-btn border-none"
                                    size="large"
                                    :loading="loading"
                                    @click="handleLogin"
                                />
                            </div>
                        </template>
                    </Card>
                </div>

                <!-- ── 使用者登入 ── -->
                <div v-if="loginMode === 'case'" class="w-full">
                    <Card class="login-card cursor-default shadow-4 border-none overflow-hidden">
                        <template #content>
                            <div class="flex flex-column gap-3 p-2">
                                <div class="flex align-items-center gap-3 mb-2">
                                    <div
                                        class="w-3rem h-3rem flex align-items-center justify-content-center border-round-xl shadow-2 bg-teal-500 flex-shrink-0"
                                    >
                                        <i class="pi pi-id-card text-xl text-white"></i>
                                    </div>
                                    <span class="text-xl font-bold text-700">{{
                                        t('case_login_tab')
                                    }}</span>
                                </div>

                                <div
                                    class="case-info-banner flex align-items-center gap-2 p-3 border-round-lg"
                                >
                                    <i class="pi pi-info-circle text-blue-500"></i>
                                    <span class="text-xs text-600">{{ t('case_login_tip') }}</span>
                                </div>

                                <div class="flex flex-column gap-2">
                                    <label
                                        for="case-username-input"
                                        class="font-semibold text-600 text-sm"
                                        >{{ t('username_lbl') }}</label
                                    >
                                    <InputText
                                        id="case-username-input"
                                        v-model="caseUsername"
                                        :placeholder="t('username_placeholder')"
                                        @keyup.enter="handleCaseLogin"
                                    />
                                </div>

                                <div class="flex flex-column gap-2">
                                    <label
                                        for="case-password-input"
                                        class="font-semibold text-600 text-sm"
                                        >{{ t('password_lbl') }}</label
                                    >
                                    <Password
                                        id="case-password-input"
                                        v-model="casePassword"
                                        :placeholder="t('password_placeholder')"
                                        :feedback="false"
                                        toggleMask
                                        fluid
                                        @keyup.enter="handleCaseLogin"
                                    />
                                </div>

                                <Button
                                    id="btn-case-login"
                                    :label="t('case_login_btn')"
                                    icon="pi pi-sign-in"
                                    class="w-full mt-1 font-bold case-login-btn border-none"
                                    size="large"
                                    :loading="loading"
                                    @click="handleCaseLogin"
                                />

                                <div class="flex align-items-center gap-2 my-1">
                                    <div class="flex-1 border-top-1 surface-border"></div>
                                    <span class="text-400 text-xs">或</span>
                                    <div class="flex-1 border-top-1 surface-border"></div>
                                </div>

                                <Button
                                    id="btn-google-login"
                                    :label="t('google_login_btn')"
                                    class="w-full google-login-btn border-none font-semibold"
                                    size="large"
                                    :loading="googleLoading"
                                    @click="handleGoogleLogin"
                                >
                                    <template #icon>
                                        <svg
                                            class="mr-2"
                                            width="18"
                                            height="18"
                                            viewBox="0 0 48 48"
                                        >
                                            <path
                                                fill="#EA4335"
                                                d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z"
                                            />
                                            <path
                                                fill="#4285F4"
                                                d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z"
                                            />
                                            <path
                                                fill="#FBBC05"
                                                d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z"
                                            />
                                            <path
                                                fill="#34A853"
                                                d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z"
                                            />
                                        </svg>
                                    </template>
                                </Button>
                            </div>
                        </template>
                    </Card>
                </div>
            </div>

            <!-- 底部操作區，註冊僅限使用者，故只在使用者登入分頁顯示 -->
            <div
                v-if="loginMode === 'case'"
                class="flex flex-column align-items-center gap-3 mt-4 w-full max-w-30rem"
            >
                <div class="text-center mt-1">
                    <span class="text-500 text-sm">{{ t('no_account_prompt') }}</span>
                    <Button
                        id="btn-register-patient"
                        :label="t('register_now_btn')"
                        icon="pi pi-user-plus"
                        class="p-0 ml-1 font-bold text-sm"
                        severity="info"
                        variant="text"
                        @click="router.push('/patients-edit')"
                    />
                </div>
            </div>

            <div class="mt-6 text-400 text-sm italic">{{ t('footer') }}</div>
        </div>
    </div>
</template>

<style scoped>
/* ── 頁面背景（與主畫面一致） ── */
.login-page {
    background: var(--login-bg-color, #f8f9fa);
    min-height: 100vh;
}

/* ── 卡片 ── */
.login-card {
    transition: all 0.3s ease;
}
.login-card:hover {
    box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12) !important;
}

/* ── 圖示 ── */
.login-icon-wrap {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 64px;
    height: 64px;
    border-radius: 20px;
    background: linear-gradient(135deg, #6366f1 0%, #ec4899 100%);
    box-shadow: 0 8px 24px rgba(99, 102, 241, 0.35);
}
.login-icon {
    font-size: 2rem;
    color: #fff;
}

/* ── Tab 切換 ── */
.mode-tabs {
    background: #f3f4f6;
    padding: 4px;
    gap: 4px;
    border-radius: 12px;
}
.tab-btn {
    border: none;
    cursor: pointer;
    border-radius: 8px;
    outline: none;
    transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}
.tab-active {
    background: #ffffff;
    color: #6366f1;
    box-shadow: 0 2px 8px rgba(99, 102, 241, 0.18);
}
.tab-inactive {
    background: transparent;
    color: #9ca3af;
}
.tab-inactive:hover {
    color: #6b7280;
    background: rgba(255, 255, 255, 0.5);
}

/* ── 主登入按鈕 ── */
.login-main-btn {
    background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%) !important;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.login-main-btn:hover {
    filter: brightness(1.08);
    transform: translateY(-1.5px);
    box-shadow: 0 4px 16px rgba(99, 102, 241, 0.4) !important;
}
.login-main-btn:active {
    transform: translateY(0.5px);
}

/* ── 使用者登入按鈕 ── */
.case-login-btn {
    background: linear-gradient(135deg, #0ea5e9 0%, #6366f1 100%) !important;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.case-login-btn:hover {
    filter: brightness(1.08);
    transform: translateY(-1.5px);
    box-shadow: 0 4px 16px rgba(14, 165, 233, 0.4) !important;
}
.case-login-btn:active {
    transform: translateY(0.5px);
}

/* ── 說明橫幅 ── */
.case-info-banner {
    background: #eff6ff;
    border: 1px solid #bfdbfe;
}

/* ── Google 登入按鈕 ── */
.google-login-btn {
    background: #ffffff !important;
    color: #3c4043 !important;
    border: 1px solid #dadce0 !important;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.google-login-btn:hover {
    background: #f8f9fa !important;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12) !important;
}

/* ── 與 MenuView 一致的卡片 body 樣式 ── */
:deep(.p-card-body) {
    padding: 1.25rem;
}
:deep(.p-card-content) {
    padding: 0;
}

/* ── 深色模式樣式 ── */
:global(html.dark) .login-card {
    background-color: #1e1e1e !important;
    color: #e0e0e0 !important;
}

:global(html.dark) .login-card :deep(.p-card-body) {
    background-color: #1e1e1e !important;
    color: #e0e0e0 !important;
}

:global(html.dark) .mode-tabs {
    background: #2a2a2a !important;
}

:global(html.dark) .tab-active {
    background: #1e1e1e !important;
    color: #64b5f6 !important;
    box-shadow: 0 2px 8px rgba(100, 181, 246, 0.2) !important;
}

:global(html.dark) .tab-inactive {
    background: transparent !important;
    color: #999999 !important;
}

:global(html.dark) .tab-inactive:hover {
    color: #b0b0b0 !important;
    background: rgba(255, 255, 255, 0.1) !important;
}

:global(html.dark) .login-main-btn {
    background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%) !important;
}

:global(html.dark) .case-login-btn {
    background: linear-gradient(135deg, #0ea5e9 0%, #6366f1 100%) !important;
}

:global(html.dark) .google-login-btn {
    background: #2a2a2a !important;
    color: #e0e0e0 !important;
    border: 1px solid #444444 !important;
}

:global(html.dark) .google-login-btn:hover {
    background: #333333 !important;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.4) !important;
}

:global(html.dark) .case-info-banner {
    background: #1a3a42 !important;
    border: 1px solid #2a5a66 !important;
}

:global(html.dark) :deep(.p-inputtext),
:global(html.dark) :deep(.p-password) {
    background-color: #2a2a2a !important;
    border-color: #444444 !important;
    color: #e0e0e0 !important;
}

:global(html.dark) :deep(.p-inputtext:focus),
:global(html.dark) :deep(.p-password:focus) {
    background-color: #333333 !important;
    border-color: #6366f1 !important;
}
</style>

<style>
html.dark .login-card {
    background-color: #1e1e1e !important;
    color: #e0e0e0 !important;
}

html.dark .login-card .p-card-body {
    background-color: #1e1e1e !important;
    color: #e0e0e0 !important;
}

html.dark .mode-tabs {
    background: #2a2a2a !important;
}

html.dark .tab-active {
    background: #1e1e1e !important;
    color: #64b5f6 !important;
    box-shadow: 0 2px 8px rgba(100, 181, 246, 0.2) !important;
}

html.dark .tab-inactive {
    background: transparent !important;
    color: #999999 !important;
}

html.dark .tab-inactive:hover {
    color: #b0b0b0 !important;
    background: rgba(255, 255, 255, 0.1) !important;
}

html.dark .case-info-banner {
    background: #1a3a42 !important;
    border: 1px solid #2a5a66 !important;
}

html.dark .google-login-btn {
    background: #2a2a2a !important;
    color: #e0e0e0 !important;
    border: 1px solid #444444 !important;
}

html.dark .google-login-btn:hover {
    background: #333333 !important;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.4) !important;
}

html.dark .p-inputtext,
html.dark .p-password {
    background-color: #2a2a2a !important;
    border-color: #444444 !important;
    color: #e0e0e0 !important;
}

html.dark .p-inputtext:focus,
html.dark .p-password:focus {
    background-color: #333333 !important;
    border-color: #6366f1 !important;
}
</style>
