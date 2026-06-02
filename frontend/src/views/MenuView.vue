<script setup lang="ts">
import { computed } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter } from 'vue-router';
import { authService } from '../utils/auth';

import Button from 'primevue/button';
import Card from 'primevue/card';

interface MenuItem {
    label: string;
    icon: string;
    color: string;
    path: string;
    query?: Record<string, string>;
}

const router = useRouter();
const { t } = useI18n();

/**
 * 依據使用者角色（醫護人員 vs 使用者），動態生成並過濾選單配置
 */
const menuItems = computed<MenuItem[]>(() => {
    const roleId = authService.getRoleId() || 'staff';
    const patientCaseId = authService.getCaseId() || authService.getUsername() || '';

    const items: MenuItem[] = [
        { label: t('patient'), icon: 'pi pi-users', color: 'bg-blue-500', path: '/patients' },
        {
            label: t('health'),
            icon: 'pi pi-heart',
            color: 'bg-red-500',
            path: '/health-screening',
            query: roleId === 'patient' && patientCaseId ? { case_id: patientCaseId } : undefined,
        },
        {
            label: t('home'),
            icon: 'pi pi-home',
            color: 'bg-green-500',
            path: '/home-visit',
            query: roleId === 'patient' && patientCaseId ? { case_id: patientCaseId } : undefined,
        },
        {
            label: t('report'),
            icon: 'pi pi-chart-bar',
            color: 'bg-purple-500',
            path: '/report/dashboard',
        },
    ];

    // 如果登入角色是使用者，隱藏使用者管理與統計報表；如果登入角色是醫護人員，只保留使用者管理與統計報表
    if (roleId === 'patient') {
        return items.filter(
            (item) => item.path === '/health-screening' || item.path === '/home-visit',
        );
    } else {
        return items.filter(
            (item) => item.path === '/patients' || item.path === '/report/dashboard',
        );
    }
});

const isPatientRole = computed(() => authService.getRoleId() === 'patient');
const patientCaseId = computed(() => authService.getCaseId() || authService.getUsername() || '');

const copyCaseId = async (): Promise<void> => {
    // 複製時剔除前端用來標記 Case ID 的前綴 'C'，只複製純粹的數字 ID
    const targetText = patientCaseId.value.startsWith('C')
        ? patientCaseId.value.substring(1)
        : patientCaseId.value;

    // 率先驗證 Clipboard API 可用性，防範非 HTTPS 或舊瀏覽器環境崩潰
    if (navigator.clipboard && typeof navigator.clipboard.writeText === 'function') {
        try {
            await navigator.clipboard.writeText(targetText);
            alert(t('case_id_copied'));
            return;
        } catch (err) {
            console.error('Clipboard API 複製失敗，將嘗試備用方案:', err);
        }
    }

    // 備用方案 (Fallback)：建立隱藏文字區塊進行複製，並強制排版至畫面外防止佈局跳動 (Layout Shift)
    const textArea = document.createElement('textarea');
    textArea.value = targetText;
    textArea.style.position = 'fixed';
    textArea.style.left = '-9999px';
    document.body.appendChild(textArea);
    textArea.select();
    try {
        document.execCommand('copy');
        alert(t('case_id_copied'));
    } catch (copyErr) {
        alert(t('copy_failed') + targetText);
    }
    document.body.removeChild(textArea);
};
</script>

<template>
    <div class="flex flex-column align-items-center justify-content-center p-4">
        <div class="text-center mb-6">
            <h1 class="font-bold text-800 mb-2" style="font-size: clamp(1.4rem, 5vw, 2.25rem)">
                {{ t('title') }}
            </h1>
            <h2 class="text-500 m-0 font-normal" style="font-size: clamp(0.9rem, 3vw, 1.25rem)">
                {{ t('subtitle') }}
            </h2>
        </div>

        <!-- LINE 好友與複製 Case ID 卡片，只在使用者角色 (patient) 登入時顯示，醫護人員 (staff) 登入不顯示 -->
        <div
            v-if="isPatientRole"
            class="flex flex-wrap align-items-center gap-3 mb-5 p-3 bg-white border-round-xl border-1 border-100 shadow-1 max-w-max"
        >
            <div class="flex align-items-center gap-2">
                <i class="pi pi-phone text-green-500 font-bold text-lg"></i>
                <span class="font-bold text-700 text-sm">{{ t('line_health_assistant') }}</span>
            </div>
            <div class="flex flex-wrap align-items-center gap-3">
                <!-- LINE 加入好友 -->
                <a href="https://lin.ee/P2AqJXi" target="_blank" class="flex align-items-center">
                    <img
                        src="https://scdn.line-apps.com/n/line_add_friends/btn/zh-Hant.png"
                        :alt="t('line_add_friend')"
                        height="36"
                        border="0"
                    />
                </a>

                <!-- 複製 Case ID 區塊 -->
                <div
                    class="flex align-items-center gap-2 bg-gray-50 px-3 py-1 border-round-lg border-1 border-200"
                >
                    <span class="text-xs text-500 font-bold">{{ t('my_case_id') }}</span>
                    <span class="text-sm font-bold text-blue-700">{{ patientCaseId }}</span>
                    <Button
                        icon="pi pi-copy"
                        @click="copyCaseId"
                        class="copy-btn h-2rem w-2rem border-circle flex align-items-center justify-content-center cursor-pointer shadow-1 transition-all duration-200"
                    />
                </div>
            </div>
        </div>

        <!-- 增加 justify-content-center 以使選單按鈕置中對齊 -->
        <div class="grid w-full max-w-6xl justify-content-center">
            <div
                v-for="item in menuItems"
                :key="item.path"
                class="col-12 md:col-6 lg:col-3 p-3"
                @click="router.push({ path: item.path, query: item.query })"
            >
                <Card
                    class="menu-card cursor-pointer border-none overflow-hidden shadow-1"
                    :style="{ height: '170px' }"
                >
                    <template #content>
                        <!-- 卡片內容置中對齊，呈現極致現代的按鈕感 -->
                        <div
                            class="flex flex-column align-items-center justify-content-center h-full gap-3 text-center"
                        >
                            <div
                                :class="[
                                    item.color,
                                    'icon-wrapper w-4rem h-4rem flex align-items-center justify-content-center border-round-xl shadow-2 flex-shrink-0',
                                ]"
                            >
                                <i :class="[item.icon, 'text-2xl text-white']"></i>
                            </div>
                            <span class="text-xl font-bold text-700 line-height-2">
                                {{ item.label }}
                            </span>
                        </div>
                    </template>
                </Card>
            </div>
        </div>
    </div>
</template>

<style scoped>
:deep(.p-card-body) {
    padding: 0 1.25rem;
    height: 100%;
}
:deep(.p-card-content) {
    height: 100%;
    padding: 0;
    display: flex;
    align-items: center;
    justify-content: center;
}
.menu-card {
    transition: all 0.4s cubic-bezier(0.165, 0.84, 0.44, 1);
}
.menu-card:hover {
    transform: translateY(-6px);
    box-shadow:
        0 15px 30px -5px rgba(0, 0, 0, 0.08),
        0 10px 15px -5px rgba(0, 0, 0, 0.03) !important;
}
.menu-card:hover .icon-wrapper {
    transform: scale(1.1);
}
.icon-wrapper {
    transition: transform 0.3s ease;
}

/* ── 複製個案 ID 按鈕美化 ── */
.copy-btn {
    background-color: #f0fdfa !important;
    border: 1px solid #5eead4 !important;
    color: #0d9488 !important;
    padding: 0 !important;
}
.copy-btn:hover {
    background-color: #ccfbf1 !important;
    border-color: #2dd4bf !important;
    box-shadow: 0 4px 12px rgba(13, 148, 136, 0.2) !important;
    transform: scale(1.08);
}
.copy-btn:active {
    transform: scale(0.92);
}
:global(html.dark) .copy-btn {
    background-color: #115e59 !important;
    border-color: #14b8a6 !important;
    color: #ccfbf1 !important;
}
:global(html.dark) .copy-btn:hover {
    background-color: #134e4a !important;
    border-color: #2dd4bf !important;
    box-shadow: 0 4px 12px rgba(20, 184, 166, 0.3) !important;
}
</style>

<style>
html.dark .flex.flex-column.align-items-center.justify-content-center.min-h-screen {
    background-color: #0d0d0d !important;
}

html.dark .menu-card {
    background-color: #1e1e1e !important;
}

html.dark .text-800 {
    color: #e0e0e0 !important;
}

html.dark .text-500 {
    color: #999999 !important;
}

html.dark .text-700 {
    color: #b0b0b0 !important;
}

html.dark .text-400 {
    color: #777777 !important;
}

html.dark .bg-white {
    background-color: #2a2a2a !important;
    border-color: #444444 !important;
}

html.dark .bg-gray-50 {
    background-color: #0d0d0d !important;
}

html.dark .text-blue-700 {
    color: #64b5f6 !important;
}
</style>
