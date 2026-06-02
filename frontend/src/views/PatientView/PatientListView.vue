<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter } from 'vue-router';
import { taiwanCities, taiwanDistricts } from '../../data/taiwanLocations';
import { computeAge } from '../../utils/patient';
import request from '../../utils/request';

import Button from 'primevue/button';
import Card from 'primevue/card';
import Column from 'primevue/column';
import DataTable from 'primevue/datatable';
import DatePicker from 'primevue/datepicker';
import Fluid from 'primevue/fluid';
import InputGroup from 'primevue/inputgroup';
import InputGroupAddon from 'primevue/inputgroupaddon';
import InputText from 'primevue/inputtext';
import Select from 'primevue/select';
import Tag from 'primevue/tag';

const router = useRouter();
const { t } = useI18n();

const searchCriteria = reactive<SearchCriteriaState>({
    S_REGISTERED_DATE: null,
    S_CASE_ID: '',
    S_NIC: '',
    S_FIRST_NAME: '',
    S_LAST_NAME: '',
    S_CITY: 'All',
    S_DISTRICT: 'All',
});

const districtOptions = computed(() => {
    const city = searchCriteria.S_CITY;
    if (city && taiwanDistricts[city]) {
        return ['All', ...taiwanDistricts[city]];
    }
    return ['All'];
});

watch(
    () => searchCriteria.S_CITY,
    (newCity) => {
        if (newCity && taiwanDistricts[newCity]) {
            const currentDistricts = ['All', ...taiwanDistricts[newCity]];
            if (!currentDistricts.includes(searchCriteria.S_DISTRICT)) {
                searchCriteria.S_DISTRICT = 'All';
            }
        } else {
            searchCriteria.S_DISTRICT = 'All';
        }
    },
);

// 初始資料列表改為空，從資料庫動態加載
const patientListData = ref<PatientListItem[]>([]);

const formatDate = (date: Date): string => {
    const y = date.getFullYear();
    const m = String(date.getMonth() + 1).padStart(2, '0');
    const d = String(date.getDate()).padStart(2, '0');
    return `${y}-${m}-${d}`;
};

/**
 * 從後端 API 取得病人資料清單並轉譯欄位
 */
const fetchPatientList = async (): Promise<void> => {
    try {
        const payload = {
            S_REGISTERED_DATE: searchCriteria.S_REGISTERED_DATE
                ? formatDate(searchCriteria.S_REGISTERED_DATE)
                : '',
            S_CASE_ID: searchCriteria.S_CASE_ID || '',
            S_NIC: searchCriteria.S_NIC || '',
            S_FIRST_NAME: searchCriteria.S_FIRST_NAME || '',
            S_LAST_NAME: searchCriteria.S_LAST_NAME || '',
            S_CITY:
                searchCriteria.S_CITY && searchCriteria.S_CITY !== 'All'
                    ? searchCriteria.S_CITY
                    : '',
            S_DISTRICT:
                searchCriteria.S_DISTRICT && searchCriteria.S_DISTRICT !== 'All'
                    ? searchCriteria.S_DISTRICT
                    : '',
        };

        console.log('正在向後端發送病患搜尋查詢:', payload);
        const rawData = (await request.post(
            '/servlet/api/doQueryPatient',
            payload,
        )) as RawPatientItem[];
        console.log('後端回傳病患清單:', rawData);

        const communityTranslation: Record<string, string> = {
            'Fu Jen Community': '輔大社區',
            'Fu Jen': '輔大社區',
        };

        patientListData.value = (rawData || []).map((item: RawPatientItem) => {
            const sexValue = item.sex || '';
            const sexDisplay = sexValue === '1' ? 'M' : sexValue === '2' ? 'F' : sexValue;

            const rawComm = item.community_name || '';
            const communityName = communityTranslation[rawComm] || rawComm || '輔大社區';

            return {
                CASE_ID: item.case_id || '',
                FIRST_NAME: item.first_name || '',
                LAST_NAME: item.last_name || '',
                SEX: sexDisplay,
                BIRTH: item.birth || '',
                NIC: item.nic || '',
                CITY: item.city || '',
                DISTRICT: item.district || '',
                COMMUNITY_NAME: communityName,
                REPORT_NO: item.report_no || '',
            };
        });
    } catch (error) {
        console.error('獲取使用者清單失敗:', error);
    }
};

onMounted(() => {
    fetchPatientList();
});

/**
 * 路由跳轉至指定個案之基本資料編輯介面
 * @param CASE_ID 個案識別碼
 */
const doEditPatientData = (CASE_ID: string): void => {
    router.push({ name: 'patients-edit', query: { CASE_ID } });
};

/**
 * 路由跳轉至特定個案之健康篩檢報告模組
 * @param CASE_ID 個案識別碼
 * @param REPORT_NO 篩檢報告流水號
 */
const doEditHealthReport = (CASE_ID: string, REPORT_NO: string): void => {
    router.push({ name: 'health', query: { CASE_ID, REPORT_NO } });
};

/**
 * 路由跳轉至特定個案之居家探視模組
 * @param CASE_ID 個案識別碼
 */
const doEditHomeVisit = (CASE_ID: string): void => {
    router.push({ name: 'home-visit', query: { CASE_ID } });
};

/**
 * 強制返回首頁主選單 (MenuView)，解決被踢回登入頁面的路由漏洞
 */
</script>

<template>
    <div class="p-2 md:p-4 min-h-screen page-bg">
        <Fluid>
            <Card class="mb-4 filter-card border-none shadow-1">
                <template #title>
                    <span class="text-sm font-bold text-500">
                        <i class="pi pi-search mr-2"></i>{{ t('search_box') }}
                    </span>
                </template>
                <template #content>
                    <div class="grid p-fluid">
                        <div class="col-12 md:col-4">
                            <InputGroup>
                                <InputGroupAddon
                                    class="text-xs bg-slate-50 min-w-7rem text-600 font-semibold border-right-none"
                                >
                                    {{ t('date_reg') }}
                                </InputGroupAddon>
                                <DatePicker
                                    v-model="searchCriteria.S_REGISTERED_DATE"
                                    dateFormat="yy/mm/dd"
                                    showIcon
                                    fluid
                                />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-4">
                            <InputGroup>
                                <InputGroupAddon
                                    class="text-xs bg-slate-50 min-w-7rem text-600 font-semibold border-right-none"
                                >
                                    Case ID
                                </InputGroupAddon>
                                <InputText v-model="searchCriteria.S_CASE_ID" />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-4">
                            <InputGroup>
                                <InputGroupAddon
                                    class="text-xs bg-slate-50 min-w-7rem text-600 font-semibold border-right-none"
                                >
                                    {{ t('last_name') }}
                                </InputGroupAddon>
                                <InputText v-model="searchCriteria.S_LAST_NAME" />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-4">
                            <InputGroup>
                                <InputGroupAddon
                                    class="text-xs bg-slate-50 min-w-7rem text-600 font-semibold border-right-none"
                                >
                                    {{ t('city') }}
                                </InputGroupAddon>
                                <Select
                                    v-model="searchCriteria.S_CITY"
                                    :options="['All', ...taiwanCities]"
                                    placeholder="選擇縣市"
                                />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-4">
                            <InputGroup>
                                <InputGroupAddon
                                    class="text-xs bg-slate-50 min-w-7rem text-600 font-semibold border-right-none"
                                >
                                    {{ t('district') }}
                                </InputGroupAddon>
                                <Select
                                    v-model="searchCriteria.S_DISTRICT"
                                    :options="districtOptions"
                                    placeholder="選擇地區"
                                    :disabled="
                                        searchCriteria.S_CITY === 'All' || !searchCriteria.S_CITY
                                    "
                                />
                            </InputGroup>
                        </div>
                    </div>
                    <div class="flex justify-content-end gap-2 mt-3">
                        <Button
                            :label="t('search_btn')"
                            icon="pi pi-search"
                            class="w-full md:w-10rem btn-search"
                            @click="fetchPatientList()"
                        />
                        <Button
                            :label="t('create_btn')"
                            icon="pi pi-plus"
                            severity="success"
                            class="w-full md:w-10rem btn-create"
                            @click="doEditPatientData('')"
                        />
                    </div>
                </template>
            </Card>

            <div class="table-card border-none shadow-1 overflow-hidden">
                <DataTable :value="patientListData" stripedRows class="p-datatable-sm">
                    <Column
                        field="CASE_ID"
                        :header="t('case_id')"
                        class="font-bold text-slate-700"
                        :pt="{ bodyCell: { 'data-label': t('case_id') } }"
                    ></Column>
                    <Column
                        :header="t('name_lbl')"
                        :pt="{ bodyCell: { 'data-label': t('name_lbl') } }"
                    >
                        <template #body="slotProps">
                            <span class="font-bold text-slate-800"
                                >{{ slotProps.data.LAST_NAME }}
                                {{ slotProps.data.FIRST_NAME }}</span
                            >
                        </template>
                    </Column>
                    <Column
                        :header="t('sex_birth')"
                        :pt="{ bodyCell: { 'data-label': t('sex_birth') } }"
                    >
                        <template #body="slotProps">
                            <div class="flex align-items-center gap-2">
                                <Tag
                                    :value="slotProps.data.SEX === 'M' ? 'M' : 'F'"
                                    :severity="slotProps.data.SEX === 'M' ? 'info' : 'danger'"
                                />
                                <span class="text-xs text-600 font-semibold">
                                    {{ slotProps.data.BIRTH }} ({{
                                        computeAge(slotProps.data.BIRTH)
                                    }}y)
                                </span>
                            </div>
                        </template>
                    </Column>
                    <Column
                        :header="t('city') + ' / ' + t('district')"
                        :pt="{ bodyCell: { 'data-label': t('city') + ' / ' + t('district') } }"
                    >
                        <template #body="slotProps">
                            <span class="text-slate-600 font-medium"
                                >{{ slotProps.data.CITY || '-' }} /
                                {{ slotProps.data.DISTRICT || '-' }}</span
                            >
                        </template>
                    </Column>

                    <Column :header="t('action')" :pt="{ bodyCell: { 'data-label': '' } }">
                        <template #body="slotProps">
                            <div class="flex gap-2 action-cell">
                                <Button
                                    :label="t('modify')"
                                    icon="pi pi-user-edit"
                                    severity="warn"
                                    variant="outlined"
                                    size="small"
                                    class="action-btn"
                                    @click="doEditPatientData(slotProps.data.CASE_ID)"
                                />
                                <Button
                                    :label="t('screening')"
                                    icon="pi pi-heart-fill"
                                    severity="info"
                                    variant="outlined"
                                    size="small"
                                    class="action-btn"
                                    @click="
                                        doEditHealthReport(
                                            slotProps.data.CASE_ID,
                                            slotProps.data.REPORT_NO,
                                        )
                                    "
                                />
                                <Button
                                    :label="t('home')"
                                    icon="pi pi-home"
                                    severity="success"
                                    variant="outlined"
                                    size="small"
                                    class="action-btn"
                                    @click="doEditHomeVisit(slotProps.data.CASE_ID)"
                                />
                            </div>
                        </template>
                    </Column>

                    <template #empty>
                        <div class="p-4 text-center text-slate-500 font-semibold">
                            {{ t('no_data') }}
                        </div>
                    </template>
                </DataTable>
            </div>
        </Fluid>
    </div>
</template>

<style scoped>
.page-bg {
    background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
    transition: all 0.3s ease;
}
.filter-card {
    border-radius: 16px;
    background: #ffffff;
    transition: all 0.3s ease;
}
.filter-card:hover {
    box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.05) !important;
}
.table-card {
    border-radius: 16px;
    background: #ffffff;
    transition: all 0.3s ease;
}
.table-card:hover {
    box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.05) !important;
}
.btn-search {
    background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%) !important;
    border: none !important;
    transition: all 0.3s ease;
    font-weight: 600;
}
.btn-search:hover {
    filter: brightness(1.08);
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3) !important;
}
.btn-create {
    background: linear-gradient(135deg, #10b981 0%, #059669 100%) !important;
    border: none !important;
    transition: all 0.3s ease;
    font-weight: 600;
}
.btn-create:hover {
    filter: brightness(1.08);
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(5, 150, 105, 0.3) !important;
}
.action-btn {
    font-weight: 600;
    transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}
.action-btn:hover {
    transform: translateY(-1px);
}
:deep(.p-datatable-tbody > tr) {
    transition: background-color 0.2s ease;
}
:deep(.p-datatable-tbody > tr:hover) {
    background-color: #f8fafc !important;
}
:deep(.p-datatable-tbody > tr > td) {
    padding: 1rem;
    vertical-align: middle;
}
:deep(.p-tag) {
    padding: 0.25rem 0.6rem;
    font-weight: 700;
    border-radius: 6px;
}
:deep(.p-tag-info) {
    background-color: #e0f2fe !important;
    color: #0369a1 !important;
}
:deep(.p-tag-danger) {
    background-color: #ffe4e6 !important;
    color: #b91c1c !important;
}
:deep(.p-card-body) {
    padding: 1.5rem;
}

@media (max-width: 960px) {
    :deep(.p-datatable-thead) {
        display: none;
    }
    :deep(.p-datatable-tbody > tr) {
        display: block;
        margin-bottom: 0.75rem;
        border: 1px solid #e5e7eb;
        border-radius: 10px;
        overflow: hidden;
    }
    :deep(.p-datatable-tbody > tr > td) {
        display: flex;
        justify-content: space-between;
        align-items: center;
        gap: 0.5rem;
        border: none;
        border-bottom: 1px solid #f1f5f9;
        padding: 0.5rem 0.75rem;
    }
    :deep(.p-datatable-tbody > tr > td:last-child) {
        border-bottom: none;
        justify-content: flex-end;
    }
    :deep(.p-datatable-tbody > tr > td::before) {
        content: attr(data-label);
        font-weight: 700;
        color: #6b7280;
        text-align: left;
        white-space: nowrap;
        flex-shrink: 0;
        min-width: 5rem;
    }
    :deep(.p-datatable-tbody > tr > td:last-child::before) {
        display: none;
    }
    :deep(.p-datatable-empty-message > td) {
        display: block;
        text-align: center;
        border-bottom: none;
    }
    :deep(.p-datatable-empty-message > td::before) {
        display: none;
    }
    /* action 欄按鈕：手機上隱藏文字標籤，只保留 icon */
    .action-cell :deep(.p-button-label) {
        display: none;
    }
    .action-cell :deep(.p-button-icon) {
        margin: 0;
    }
}

/* ── Dark Mode ── */
html.dark .page-bg {
    background: var(--surface-page);
}
html.dark .filter-card,
html.dark .table-card {
    background: var(--surface-card);
}
html.dark :deep(.p-datatable-tbody > tr:hover) {
    background-color: var(--surface-section) !important;
}
html.dark :deep(.p-tag-info) {
    background-color: rgba(99, 179, 237, 0.2) !important;
    color: #90cdf4 !important;
}
html.dark :deep(.p-tag-danger) {
    background-color: rgba(252, 129, 129, 0.2) !important;
    color: #fc8181 !important;
}
</style>
