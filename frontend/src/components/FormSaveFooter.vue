<script setup lang="ts">
import Button from 'primevue/button';
import { useI18n } from 'vue-i18n';

interface Props {
    showCancel?: boolean;
    saveLabel?: string;
    cancelLabel?: string;
    saveIcon?: string;
    saveLoading?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
    showCancel: false,
    saveIcon: 'pi pi-check',
    saveLoading: false,
});

const emit = defineEmits<{
    save: [];
    cancel: [];
}>();

const { t } = useI18n();

const resolvedSaveLabel = computed(() => props.saveLabel ?? t('save'));
const resolvedCancelLabel = computed(() => props.cancelLabel ?? t('cancel_edit'));

import { computed } from 'vue';
</script>

<template>
    <div class="save-footer">
        <div class="flex justify-content-end gap-2 p-2">
            <Button
                v-if="showCancel"
                :label="resolvedCancelLabel"
                severity="secondary"
                variant="outlined"
                icon="pi pi-times"
                @click="emit('cancel')"
            />
            <Button
                :label="resolvedSaveLabel"
                :icon="saveIcon"
                :loading="saveLoading"
                severity="success"
                @click="emit('save')"
            />
        </div>
    </div>
</template>

<style scoped>
.save-footer {
    position: sticky;
    bottom: 0;
    z-index: 10;
    background-color: var(--surface-card, #ffffff);
    border-top: 1px solid var(--color-border, #e5e7eb);
    margin-top: 0.5rem;
}

html.dark .save-footer {
    background-color: var(--surface-card);
    border-top-color: var(--color-border);
}
</style>
