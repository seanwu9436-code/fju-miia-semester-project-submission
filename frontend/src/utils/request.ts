import axios from 'axios';
import { i18n } from '../i18n';
import { authService } from './auth';

// Because Proxy is configured in vite.config.ts, baseURL can be left empty for dev auto-proxy
const baseURL = '';

const request = axios.create({
    baseURL,
    timeout: 15000,
});

// 請求攔截器自動注入 token
request.interceptors.request.use(
    (config) => {
        const token = authService.getToken();
        if (token) {
            // Follow standard Authorization Header specification, remove redundant token field
            config.headers['Authorization'] = `Bearer ${token}`;
        }
        return config;
    },
    (error) => {
        return Promise.reject(error);
    },
);

// 回應攔截器統一解析資料
request.interceptors.response.use(
    (response) => {
        return response.data;
    },
    (error) => {
        // 攔截 401/403 未授權與憑證失效，自動清空 Session 並踢回登入頁面
        if (error.response && (error.response.status === 401 || error.response.status === 403)) {
            authService.clearSession();
            if (window.location.pathname !== '/login') {
                window.location.href = '/login';
            }
            return Promise.reject(new Error('登入憑證已逾期，請重新登入。'));
        }

        // Use i18n multi-language framework for error messages, avoiding hardcoded strings
        let errorMsg = i18n.global.t('network_err');
        if (error.response && error.response.data) {
            errorMsg = error.response.data.message || errorMsg;
        }
        return Promise.reject(new Error(errorMsg));
    },
);

export default request;
