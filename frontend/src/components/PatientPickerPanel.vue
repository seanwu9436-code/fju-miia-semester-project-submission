<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { computeAge } from '../utils/patient';
import request from '../utils/request';

import Button from 'primevue/button';
import InputGroup from 'primevue/inputgroup';
import InputGroupAddon from 'primevue/inputgroupaddon';
import InputText from 'primevue/inputtext';
import Tag from 'primevue/tag';

const emit = defineEmits<{ select: [patient: PatientListItem] }>();

const { t } = useI18n();

const searchCaseId = ref<string>('');
const searchName = ref<string>('');
const allPatients = ref<PatientListItem[]>([]);
const isLoading = ref<boolean>(false);

const results = computed(() => {
    const caseIdQ = searchCaseId.value.toLowerCase().trim();
    const nameQ = searchName.value.toLowerCase().trim();
    return allPatients.value.filter((p) => {
        const fullName = `${p.LAST_NAME || ''} ${p.FIRST_NAME || ''}`.toLowerCase();
        const matchesCaseId = !caseIdQ || (p.CASE_ID || '').toLowerCase().includes(caseIdQ);
        const matchesName = !nameQ || fullName.includes(nameQ);
        return matchesCaseId && matchesName;
    });
});

const fetchPatients = async (): Promise<void> => {
    isLoading.value = true;
    try {
        const rawData = (await request.post('/servlet/api/doQueryPatient', {
            S_REGISTERED_DATE: '',
            S_CASE_ID: '',
            S_NIC: '',
            S_FIRST_NAME: '',
            S_LAST_NAME: '',
            S_CITY: '',
            S_DISTRICT: '',
        })) as RawPatientItem[];

        allPatients.value = (rawData || []).map((item) => ({
            CASE_ID: item.case_id || '',
            FIRST_NAME: item.first_name || '',
            LAST_NAME: item.last_name || '',
            SEX: String(item.sex || '') === '2' ? 'F' : 'M',
            BIRTH: item.birth || '',
            NIC: item.nic || '',
            CITY: item.city || '',
            DISTRICT: item.district || '',
            COMMUNITY_NAME: item.community_name || '',
            REPORT_NO: item.report_no || '',
        }));
    } catch (error) {
        console.error('PatientPickerPanel: fetch failed', error);
    } finally {
        isLoading.value = false;
    }
};

onMounted(fetchPatients);
</script>

<template>
    <div class="patient-picker p-3">
        <div class="search-bar flex gap-2 mb-3 align-items-center flex-wrap">
            <InputGroup class="flex-1" style="min-width: 160px">
                <InputGroupAddon class="text-xs bg-slate-50 font-semibold" style="min-width: 6rem">
                    {{ t('case_id') }}
                </InputGroupAddon>
                <InputText v-model="searchCaseId" />
            </InputGroup>
            <InputGroup class="flex-1" style="min-width: 160px">
                <InputGroupAddon class="text-xs bg-slate-50 font-semibold" style="min-width: 6rem">
                    {{ t('last_name') }}
                </InputGroupAddon>
                <InputText v-model="searchName" />
            </InputGroup>
            <Button
                :label="t('search_btn')"
                icon="pi pi-search"
                :loading="isLoading"
                class="search-btn flex-shrink-0"
                @click="fetchPatients"
            />
        </div>

        <div class="picker-list">
            <div v-if="results.length === 0 && !isLoading" class="p-4 text-center text-500">
                {{ t('no_data') }}
            </div>
            <div
                v-for="patient in results"
                :key="patient.CASE_ID"
                class="picker-row flex align-items-center gap-3 p-2 border-bottom-1 surface-border cursor-pointer"
                @click="emit('select', patient)"
            >
                <Tag
                    :value="patient.SEX"
                    :severity="patient.SEX === 'M' ? 'info' : 'danger'"
                    class="flex-shrink-0"
                />
                <div class="flex-1 min-w-0">
                    <div class="font-bold text-sm">
                        {{ patient.LAST_NAME }} {{ patient.FIRST_NAME }}
                    </div>
                    <div class="text-xs text-500">
                        {{ patient.CASE_ID }} &nbsp;·&nbsp; {{ patient.BIRTH }} ({{
                            computeAge(patient.BIRTH)
                        }}y)
                    </div>
                </div>
                <i class="pi pi-chevron-right text-400 flex-shrink-0"></i>
            </div>
        </div>
    </div>
</template>

<style scoped>
.patient-picker {
    background-color: var(--surface-card);
    border-radius: 8px;
}

.picker-list {
    height: calc(100vh - 170px);
    overflow-y: auto;
}

.picker-row:hover {
    background-color: color-mix(in srgb, var(--p-primary-color) 8%, transparent);
}

.picker-row:last-child {
    border-bottom: none !important;
}

.search-btn {
    align-self: flex-start;
}

@media (max-width: 480px) {
    .search-btn {
        width: 100%;
    }
}
</style>
