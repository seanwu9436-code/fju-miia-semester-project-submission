import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

declare const process: { env: { VITE_BACKEND_URL?: string } };

const backendTarget = process.env.VITE_BACKEND_URL || 'http://localhost:8080';

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    host: '0.0.0.0',
    port: 5173,
    watch: {
      // ✅ 在 Podman / Docker volume + Windows 環境下需要開啟 polling
      // 否則 Vite HMR 無法偵測到 Windows 側的檔案變更
      usePolling: true,
      interval: 1000,
    },
    proxy: {
      // 🚀 設定代理，解決開發時的跨網域 (CORS) 問題
      '/servlet': {
        target: backendTarget,
        changeOrigin: true,
      },
      '/oauth2': {
        target: backendTarget,
        changeOrigin: true,
      },
      '/login/oauth2': {
        target: backendTarget,
        changeOrigin: true,
      },
      '/images': {
        target: backendTarget,
        changeOrigin: true,
      }
    }
  },
})