<script setup lang="ts">
import Button from 'primevue/button';
import { useI18n } from 'vue-i18n';

// 全站唯一的語系切換元件，locale 變更後由 i18n.ts 集中寫回 localStorage
const { t, locale } = useI18n({ useScope: 'global' });

const toggleLocale = (): void => {
    locale.value = locale.value === 'zh' ? 'en' : 'zh';
};
</script>

<template>
    <Button
        icon="pi pi-language"
        variant="text"
        class="p-0"
        :title="t('lang_label')"
        @click="toggleLocale"
    />
</template>
