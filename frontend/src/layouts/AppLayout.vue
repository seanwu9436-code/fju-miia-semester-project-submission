<script setup lang="ts">
import Button from 'primevue/button';
import { computed } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute, useRouter } from 'vue-router';
import LocaleSwitcher from '../components/LocaleSwitcher.vue';
import { useThemeStore } from '../stores/themeStore';
import { authService } from '../utils/auth';

interface NavItem {
    icon: string;
    label: string;
    path: string;
    requiresRole?: string[];
}

const router = useRouter();
const route = useRoute();
const { t } = useI18n();
const themeStore = useThemeStore();

const isDarkMode = computed(() => themeStore.isDark);
const currentRole = computed(() => authService.getRoleId() || 'staff');

const navItems = computed<NavItem[]>(() => {
    const items: NavItem[] = [
        { icon: 'pi pi-home', label: 'menu', path: '/menu' },
        {
            icon: 'pi pi-users',
            label: 'patient',
            path: '/patients',
            requiresRole: ['staff', 'developer'],
        },
        { icon: 'pi pi-heart', label: 'health', path: '/health-screening' },
        { icon: 'pi pi-home', label: 'home', path: '/home-visit' },
        {
            icon: 'pi pi-chart-bar',
            label: 'report',
            path: '/report/dashboard',
            requiresRole: ['staff', 'developer'],
        },
        { icon: 'pi pi-user', label: 'profile', path: '/profile' },
    ];

    return items.filter(
        (item) => !item.requiresRole || item.requiresRole.includes(currentRole.value),
    );
});

const isActive = (path: string) => route.path === path;

const toggleTheme = (): void => {
    themeStore.toggleTheme();
};

const handleLogout = (): void => {
    authService.clearSession();
    router.push('/login');
};
</script>

<template>
    <div class="app-layout flex h-screen">
        <!-- Sidebar -->
        <aside class="sidebar flex flex-column h-full">
            <div
                class="logo-section p-3 flex align-items-center justify-content-center border-bottom-1 surface-border"
            >
                <div
                    class="logo-icon w-3rem h-3rem flex align-items-center justify-content-center border-round-lg"
                    style="background: linear-gradient(135deg, #6366f1 0%, #ec4899 100%)"
                >
                    <i class="pi pi-heart-fill text-xl text-white"></i>
                </div>
            </div>

            <nav class="nav-menu flex-1 py-3">
                <RouterLink
                    v-for="item in navItems"
                    :key="item.path"
                    :to="item.path"
                    class="nav-item flex align-items-center justify-content-center py-3 px-2 border-left-4 transition-all text-center"
                    :class="{ 'nav-item-active': isActive(item.path) }"
                    :title="t(item.label)"
                >
                    <i :class="[item.icon, 'text-2xl']"></i>
                </RouterLink>
            </nav>

            <div
                class="sidebar-footer flex flex-column gap-4 p-4 border-top-1 surface-border align-items-center"
            >
                <Button
                    :icon="isDarkMode ? 'pi pi-moon' : 'pi pi-sun'"
                    variant="text"
                    @click="toggleTheme"
                    class="p-0"
                    :title="isDarkMode ? 'Light Mode' : 'Dark Mode'"
                />
                <LocaleSwitcher />
                <Button
                    icon="pi pi-sign-out"
                    severity="danger"
                    variant="text"
                    @click="handleLogout"
                    class="p-0"
                    :title="t('logout')"
                />
            </div>
        </aside>

        <!-- Main Content -->
        <div class="main-wrapper flex flex-column flex-1 h-full">
            <main class="app-content flex-1 p-4 overflow-auto">
                <RouterView />
            </main>
            <footer class="app-footer text-center py-2 text-400 text-xs italic border-top-1">
                {{ t('footer') }}
            </footer>
        </div>
    </div>
</template>

<style scoped>
.app-layout {
    min-height: 100vh;
}

.sidebar {
    width: 80px;
    border-right: 1px solid var(--color-border);
    background-color: var(--surface-sidebar);
    transition: width 0.3s ease;
}

@media (max-width: 768px) {
    .sidebar {
        width: 40px;
    }

    .logo-section {
        min-height: 50px;
        padding: 0.5rem !important;
    }

    .sidebar-footer {
        min-height: 100px;
        padding: 0.75rem !important;
        gap: 1rem !important;
    }

    .nav-item {
        padding: 0.75rem 0.25rem !important;
        font-size: 0.875rem;
    }

    .nav-item i {
        font-size: 1.25rem !important;
    }
}

.logo-section {
    min-height: 60px;
}

.nav-menu {
    display: flex;
    flex-direction: column;
    gap: 0;
}

.nav-item {
    color: var(--color-text-secondary);
    text-decoration: none;
    border-left-color: transparent;
    cursor: pointer;
    transition: all 0.3s ease;
}

.nav-item:hover {
    background-color: color-mix(in srgb, var(--p-primary-color) 12%, transparent);
    color: var(--p-primary-color);
}

.nav-item-active {
    border-left-color: var(--p-primary-color);
    color: var(--p-primary-color);
    background-color: color-mix(in srgb, var(--p-primary-color) 12%, transparent);
}

.sidebar-footer {
    min-height: 60px;
}

.app-content {
    flex: 1;
    background-color: var(--surface-page);
}

.app-footer {
    padding: 0.5rem 1rem;
    background-color: var(--surface-sidebar);
    border-top: 1px solid var(--color-border);
    font-size: 0.75rem;
}

@media (max-width: 768px) {
    .main-wrapper {
        padding: 0 !important;
    }

    .app-content {
        padding: 0.5rem !important;
    }

    .app-footer {
        padding: 0.25rem 0.5rem !important;
        font-size: 0.65rem;
    }
}
</style>
