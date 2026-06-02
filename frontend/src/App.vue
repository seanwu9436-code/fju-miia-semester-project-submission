<script setup lang="ts">
import { RouterView } from 'vue-router';
import { useThemeStore } from './stores/themeStore';

const themeStore = useThemeStore();
themeStore.initTheme();
</script>

<template>
    <RouterView />
</template>

<style>
/* style.css 已統一管理 body 樣式，此處僅作保底重置 */
body {
    margin: 0;
    padding: 0;
}
</style>
