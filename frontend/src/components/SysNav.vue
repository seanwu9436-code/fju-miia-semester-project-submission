<script setup lang="ts">
import { ref } from 'vue';

// 模擬 JSP 中的 session.getAttribute("USERNAME")
const userName = ref('Rou-zhen Chen');

const handleLogout = () => {
    if (confirm('Are you sure you want to sign out?')) {
        // 導向登出 API 或首頁
        window.location.href = '/login';
    }
};
</script>

<template>
    <nav class="navbar navbar-expand-sm bg-light navbar-light border-bottom shadow-sm">
        <div class="container-fluid d-flex justify-content-between align-items-center">
            <!-- 系統名稱 -->
            <a class="navbar-brand fw-bold" href="/">
                <i class="fa-solid fa-laptop-medical me-2"></i>i-Screen Sys
            </a>

            <!-- 使用者資訊與登出 -->
            <div class="d-flex align-items-center">
                <span class="me-3 fs-6"> <i class="fa-solid fa-user me-1"></i>{{ userName }} </span>
                <button
                    type="button"
                    class="btn btn-outline-primary btn-sm px-3"
                    @click="handleLogout"
                >
                    Sign out <i class="fa-solid fa-right-from-bracket ms-1"></i>
                </button>
            </div>
        </div>
    </nav>
</template>

<style scoped>
.navbar {
    height: 60px;
    z-index: 1050;
}
</style>
