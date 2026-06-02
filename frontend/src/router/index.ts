import { createRouter, createWebHistory } from 'vue-router';
import { authService } from '../utils/auth';

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            redirect: '/login',
        },
        {
            path: '/login',
            name: 'login',
            component: () => import('../views/LoginView.vue'),
        },
        {
            path: '/patients-edit',
            name: 'patients-edit',
            component: () => import('../views/PatientView/PatientEditView.vue'),
        },
        {
            path: '/google-complete',
            name: 'google-complete',
            component: () => import('../views/GoogleCompleteView.vue'),
        },
        {
            path: '/',
            component: () => import('../layouts/AppLayout.vue'),
            children: [
                {
                    path: 'menu',
                    name: 'menu',
                    component: () => import('../views/MenuView.vue'),
                },
                {
                    path: 'patients',
                    name: 'patients-list',
                    component: () => import('../views/PatientView/PatientListView.vue'),
                },
                {
                    path: 'patients-pid',
                    name: 'patients-pid',
                    component: () => import('../views/PatientView/PatientPidView.vue'),
                },
                {
                    path: 'health-screening',
                    name: 'health',
                    component: () => import('../views/HealthView/HealthScreeningView.vue'),
                },
                {
                    path: 'home-visit',
                    name: 'home-visit',
                    component: () => import('../views/HomeVisit/HomeVisitView.vue'),
                },
                {
                    path: 'report/dashboard',
                    name: 'report-dashboard',
                    component: () => import('../views/ReportView/DashboardView.vue'),
                },
                {
                    path: 'report/list',
                    name: 'report-list',
                    component: () => import('../views/ReportView/ReportListView.vue'),
                },
                {
                    path: 'profile',
                    name: 'profile',
                    component: () => import('../views/SysView/ProfileView.vue'),
                },
            ],
        },
    ],
});
router.beforeEach((to, _from, next) => {
    const isAuthenticated = authService.isAuthenticated();
    const roleId = authService.getRoleId() || 'staff';
    const publicPages = ['login', 'patients-edit', 'google-complete'];

    if (!publicPages.includes(to.name as string) && !isAuthenticated) {
        next({ name: 'login' });
    } else if (to.name === 'login' && isAuthenticated) {
        // admin 登入後直接進 patients-list；patient 進 menu
        next({ name: roleId === 'patient' ? 'menu' : 'patients-list' });
    } else if (to.name === 'menu' && isAuthenticated && roleId !== 'patient') {
        // admin 直接存取 /menu 時也 redirect 到 patients-list
        next({ name: 'patients-list' });
    } else {
        // Role-Based Access Control (RBAC)
        if (isAuthenticated && roleId === 'patient') {
            // Patient restricted from visiting list, pid, and report dashboard/list
            const restrictedRoutes = [
                'patients-list',
                'patients-pid',
                'report-dashboard',
                'report-list',
            ];
            if (restrictedRoutes.includes(to.name as string)) {
                next({ name: 'menu' }); // Intercept and redirect to main menu
                return;
            }
        }
        next();
    }
});

export default router;
