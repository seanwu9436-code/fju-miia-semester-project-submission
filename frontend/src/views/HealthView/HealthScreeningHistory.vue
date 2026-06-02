<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import {
    formatBP,
    formatCvdRisk,
    formatDrink,
    formatSmoke,
    getCvdRiskSeverity,
    getDmRiskLabel,
    getDmRiskSeverity,
    shouldRefer,
} from '../../utils/formatters';
import { stripCaseIdPrefix } from '../../utils/patient';
import { generateHealthScreeningPdf } from '../../utils/pdfExport';
import request from '../../utils/request';

import Button from 'primevue/button';
import Card from 'primevue/card';
import Column from 'primevue/column';
import DataTable from 'primevue/datatable';
import Tag from 'primevue/tag';

const props = defineProps<{ caseId: string; isPatientRole?: boolean }>();

const emit = defineEmits<{
    (
        e: 'edit-record',
        payload: { caseId: string; reportNo: string; record?: Record<string, unknown> },
    ): void;
}>();

const historyList = ref<Record<string, unknown>[]>([]);
const loading = ref(false);
const selectedRecords = ref<Record<string, unknown>[]>([]);

const { t } = useI18n();

const fetchHistory = async (): Promise<void> => {
    if (!props.caseId) return;
    loading.value = true;
    try {
        const rawCaseId = stripCaseIdPrefix(props.caseId);
        console.log('正在從後端獲取健康篩檢歷史紀錄, caseId:', rawCaseId);
        const resList = (await request.post('/servlet/api/getAllPatientHSData', [
            { case_id: rawCaseId },
        ])) as unknown[];
        console.log('健康篩檢歷史回傳結果:', resList);
        if (resList && resList.length > 0 && Array.isArray(resList[0])) {
            historyList.value = resList[0] as Record<string, unknown>[];
        } else {
            historyList.value = [];
        }
    } catch (error) {
        console.error('獲取健康篩檢歷史失敗:', error);
    } finally {
        loading.value = false;
    }
};

onMounted(() => {
    fetchHistory();
});

watch(
    () => props.caseId,
    () => {
        fetchHistory();
    },
);

/**
 * 觸發歷史個案報告之編輯業務
 */
const handleEdit = (data: Record<string, unknown>): void => {
    emit('edit-record', {
        caseId: String(data.case_id || data.CASE_ID || ''),
        reportNo: String(data.report_no || data.REPORT_NO || ''),
        record: data,
    });
};

const hasSelection = computed(() => selectedRecords.value.length > 0);

const exportSelectedPdf = () => {
    if (selectedRecords.value.length === 0) {
        alert(t('select_records_first'));
        return;
    }
    generateHealthScreeningPdf(selectedRecords.value, props.caseId, '已選歷史紀錄');
};

const exportAllPdf = () => {
    if (historyList.value.length === 0) {
        alert(t('no_history_records'));
        return;
    }
    generateHealthScreeningPdf(historyList.value, props.caseId, '全部歷史歷程');
};

defineExpose({
    fetchHistory,
});
</script>

<template>
    <div class="p-2 md:p-4">
        <Card class="border-none shadow-sm overflow-hidden">
            <template #title>
                <div class="history-header flex flex-column gap-2">
                    <div class="flex align-items-center gap-2 text-blue-700 text-lg">
                        <i class="pi pi-history"></i>
                        <span>{{ t('history_title') }}</span>
                    </div>
                    <!-- 下載工具列（PDF 匯出） -->
                    <div v-if="isPatientRole" class="flex gap-2 flex-wrap">
                        <Button
                            icon="pi pi-file-pdf"
                            :label="t('export_selected_pdf')"
                            severity="info"
                            size="small"
                            :disabled="!hasSelection"
                            @click="exportSelectedPdf"
                        />
                        <Button
                            icon="pi pi-file-pdf"
                            :label="t('export_all_pdf')"
                            severity="success"
                            size="small"
                            outlined
                            @click="exportAllPdf"
                        />
                    </div>
                </div>
            </template>
            <template #content>
                <DataTable
                    :value="historyList"
                    v-model:selection="selectedRecords"
                    :selectionMode="isPatientRole ? undefined : undefined"
                    stripedRows
                    scrollable
                    scrollWidth="100%"
                    class="p-datatable-sm"
                    paginator
                    :rows="10"
                >
                    <!-- 使用者角色：多選核取方塊 -->
                    <Column
                        v-if="isPatientRole"
                        selectionMode="multiple"
                        headerStyle="width: 3rem"
                    ></Column>

                    <Column
                        :field="(row: any) => row.report_no || row.REPORT_NO"
                        :header="t('report_no')"
                        style="min-width: 100px"
                        :pt="{ bodyCell: { 'data-label': t('report_no') } }"
                    ></Column>
                    <Column
                        :field="
                            (row: any) => {
                                const rawDate = row.record_date || row.RECORD_DATE;
                                if (
                                    typeof rawDate === 'string' &&
                                    rawDate.length === 8 &&
                                    !rawDate.includes('-')
                                ) {
                                    return `${rawDate.substring(0, 4)}-${rawDate.substring(4, 6)}-${rawDate.substring(6, 8)}`;
                                }
                                return String(rawDate || '');
                            }
                        "
                        :header="t('record_date')"
                        style="min-width: 120px"
                        :pt="{ bodyCell: { 'data-label': t('record_date') } }"
                    ></Column>

                    <Column
                        :header="t('smoke')"
                        style="min-width: 110px"
                        :pt="{ bodyCell: { 'data-label': t('smoke') } }"
                    >
                        <template #body="slotProps">
                            {{ formatSmoke(slotProps.data) }}
                        </template>
                    </Column>

                    <Column
                        :header="t('drink')"
                        style="min-width: 110px"
                        :pt="{ bodyCell: { 'data-label': t('drink') } }"
                    >
                        <template #body="slotProps">
                            {{ formatDrink(slotProps.data) }}
                        </template>
                    </Column>

                    <Column
                        :field="(row: any) => (row.height !== undefined ? row.height : row.HEIGHT)"
                        :header="t('height')"
                        style="min-width: 100px"
                        :pt="{ bodyCell: { 'data-label': t('height') } }"
                    ></Column>
                    <Column
                        :field="(row: any) => (row.weight !== undefined ? row.weight : row.WEIGHT)"
                        :header="t('weight')"
                        style="min-width: 100px"
                        :pt="{ bodyCell: { 'data-label': t('weight') } }"
                    ></Column>

                    <Column
                        :field="(row: any) => (row.bmi !== undefined ? row.bmi : row.BMI)"
                        :header="t('bmi')"
                        style="min-width: 80px"
                        :pt="{ bodyCell: { 'data-label': t('bmi') } }"
                    ></Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.waist_circum !== undefined ? row.waist_circum : row.WAIST_CIRCUM
                        "
                        :header="t('waist_circum')"
                        style="min-width: 100px"
                        :pt="{ bodyCell: { 'data-label': t('waist_circum') } }"
                    ></Column>
                    <Column
                        :field="(row: any) => (row.pulse !== undefined ? row.pulse : row.PULSE)"
                        :header="t('pulse')"
                        style="min-width: 90px"
                        :pt="{ bodyCell: { 'data-label': t('pulse') } }"
                    ></Column>

                    <Column
                        :header="t('bp')"
                        style="min-width: 110px"
                        :pt="{ bodyCell: { 'data-label': t('bp') } }"
                    >
                        <template #body="slotProps">
                            {{ formatBP(slotProps.data) }}
                        </template>
                    </Column>

                    <Column
                        :field="(row: any) => (row.rbs !== undefined ? row.rbs : row.RBS)"
                        :header="t('rbs')"
                        style="min-width: 100px"
                        :pt="{ bodyCell: { 'data-label': t('rbs') } }"
                    ></Column>
                    <Column
                        :field="(row: any) => (row.fbs !== undefined ? row.fbs : row.FBS)"
                        :header="t('fbs')"
                        style="min-width: 100px"
                        :pt="{ bodyCell: { 'data-label': t('fbs') } }"
                    ></Column>
                    <Column
                        :field="
                            (row: any) =>
                                row.cholesterol !== undefined ? row.cholesterol : row.CHOLESTEROL
                        "
                        :header="t('cholesterol')"
                        style="min-width: 110px"
                        :pt="{ bodyCell: { 'data-label': t('cholesterol') } }"
                    ></Column>
                    <Column
                        :field="
                            (row: any) =>
                                row.visceral_fat !== undefined ? row.visceral_fat : row.VISCERAL_FAT
                        "
                        :header="t('visceral_fat')"
                        style="min-width: 110px"
                        :pt="{ bodyCell: { 'data-label': t('visceral_fat') } }"
                    ></Column>
                    <Column
                        :field="
                            (row: any) => (row.body_fat !== undefined ? row.body_fat : row.BODY_FAT)
                        "
                        :header="t('body_fat')"
                        style="min-width: 100px"
                        :pt="{ bodyCell: { 'data-label': t('body_fat') } }"
                    ></Column>

                    <Column
                        :header="t('cvd_risk')"
                        style="min-width: 120px"
                        :pt="{ bodyCell: { 'data-label': t('cvd_risk') } }"
                    >
                        <template #body="slotProps">
                            <Tag
                                :value="formatCvdRisk(slotProps.data)"
                                :severity="getCvdRiskSeverity(slotProps.data)"
                                class="text-xs"
                            />
                        </template>
                    </Column>

                    <Column
                        :header="t('findrisc_score')"
                        style="min-width: 140px"
                        :pt="{ bodyCell: { 'data-label': t('findrisc_score') } }"
                    >
                        <template #body="slotProps">
                            <Tag
                                :value="getDmRiskLabel(slotProps.data)"
                                :severity="getDmRiskSeverity(slotProps.data)"
                                class="text-xs"
                            />
                        </template>
                    </Column>

                    <Column
                        :header="t('refer')"
                        style="min-width: 80px"
                        :pt="{ bodyCell: { 'data-label': t('refer') } }"
                    >
                        <template #body="slotProps">
                            <div
                                :class="{ 'yellow-highlight': shouldRefer(slotProps.data) }"
                                class="p-1 px-2 border-round text-center"
                            >
                                {{ shouldRefer(slotProps.data) ? 'Y' : '' }}
                            </div>
                        </template>
                    </Column>

                    <Column
                        :field="(row: any) => (row.remark !== undefined ? row.remark : row.REMARK)"
                        :header="t('remark_label')"
                        style="min-width: 150px"
                        :pt="{ bodyCell: { 'data-label': t('remark_label') } }"
                    ></Column>

                    <!-- 醫護人員：編輯按鈕 -->
                    <Column
                        v-if="!isPatientRole"
                        :header="t('action')"
                        style="min-width: 100px"
                        frozen
                        alignFrozen="right"
                    >
                        <template #body="slotProps">
                            <Button
                                icon="pi pi-pencil"
                                :label="t('edit_btn')"
                                severity="warn"
                                size="small"
                                class="text-white"
                                @click="handleEdit(slotProps.data)"
                            />
                        </template>
                    </Column>

                    <template #empty> {{ t('no_data') }} </template>
                </DataTable>
            </template>
        </Card>
    </div>
</template>

<style scoped>
.yellow-highlight {
    background-color: #ffff00;
    font-weight: bold;
    text-align: center;
    display: inline-block;
}

:deep(.p-datatable-thead > tr > th) {
    font-size: 0.8rem;
    background-color: #f8f9fa;
}
:deep(.p-datatable-tbody > tr > td) {
    font-size: 0.8rem;
}

/* 手機(<=960px)將每列轉為直立式卡片，桌機(>=961px)不受影響 */
@media (max-width: 960px) {
    :deep(.p-datatable-thead) {
        display: none;
    }
    :deep(.p-datatable-tbody > tr) {
        display: block;
        margin-bottom: 1rem;
        border: 1px solid #e5e7eb;
        border-radius: 8px;
        overflow: hidden;
    }
    :deep(.p-datatable-tbody > tr > td) {
        display: flex;
        justify-content: space-between;
        align-items: center;
        gap: 1rem;
        text-align: center;
        width: 100%;
        min-width: 0 !important;
        border: none;
        border-bottom: 1px solid #f1f5f9;
        padding: 0.5rem 0.75rem;
        position: static !important;
        box-shadow: none !important;
    }
    :deep(.p-datatable-tbody > tr > td:last-child) {
        border-bottom: none;
    }
    :deep(.p-datatable-empty-message > td) {
        display: block;
        text-align: center;
        border-bottom: none;
    }
    :deep(.p-datatable-empty-message > td::before) {
        display: none;
    }
    :deep(.p-datatable-tbody > tr > td::before) {
        content: attr(data-label);
        font-weight: 700;
        color: #6b7280;
        text-align: left;
        white-space: nowrap;
        flex-shrink: 0;
    }
}
</style>
