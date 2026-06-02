<script setup lang="ts">
import Card from 'primevue/card';
import { computed } from 'vue';
import { useI18n } from 'vue-i18n';

interface Props {
    caseId?: string;
    patientId?: string;
    sex?: 'M' | 'F' | string;
    firstName?: string;
    lastName?: string;
    age?: number;
    birth?: string;
    theme?: 'blue' | 'green';
    isLoading?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
    theme: 'blue',
    isLoading: false,
});

const { t } = useI18n();

const bgClass = computed(() => (props.theme === 'green' ? 'bg-green-50' : 'bg-blue-50'));
const accentClass = computed(() => (props.theme === 'green' ? 'text-green-700' : 'text-blue-700'));
const nameClass = computed(() => (props.theme === 'green' ? 'text-green-900' : 'text-800'));

const hasName = computed(() => !!(props.firstName || props.lastName));
const sexLabel = computed(() => {
    if (props.sex === 'M') return t('male');
    if (props.sex === 'F') return t('female');
    return props.sex ?? '';
});
</script>

<template>
    <Card class="mb-3 border-none shadow-sm overflow-hidden" :class="bgClass">
        <template #content>
            <div class="flex flex-wrap align-items-center justify-content-between gap-3">
                <div class="flex flex-column gap-2">
                    <div
                        class="flex flex-wrap align-items-center gap-3 md:gap-4 text-sm font-semibold text-600"
                    >
                        <span v-if="caseId">
                            {{ t('case') }}:
                            <span :class="accentClass">{{ caseId }}</span>
                        </span>
                        <span v-if="patientId">
                            {{ t('pid') }}:
                            <span :class="accentClass">{{ patientId }}</span>
                        </span>
                        <span v-if="sex">
                            {{ t('sex') }}:
                            <span class="text-pink-600">{{ sexLabel }}</span>
                        </span>
                    </div>

                    <div class="text-xl md:text-2xl font-bold" :class="nameClass">
                        <template v-if="!isLoading && hasName">
                            {{ lastName }} {{ firstName }}
                            <span
                                v-if="age || birth"
                                class="text-base md:text-lg font-normal text-500 ml-2"
                            >
                                ({{ age && age > 0 ? age + 'y' : '' }}{{ age && birth ? ', ' : ''
                                }}{{ birth }})
                            </span>
                        </template>
                        <template v-else-if="!isLoading && caseId">
                            <span :class="accentClass">{{ caseId }}</span>
                        </template>
                        <template v-else>
                            <span class="text-400">—</span>
                            <i class="pi pi-spin pi-spinner text-base ml-2 text-400"></i>
                        </template>
                    </div>
                </div>
                <slot />
            </div>
        </template>
    </Card>
</template>
