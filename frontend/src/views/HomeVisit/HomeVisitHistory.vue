<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { formatDateToSlash } from '../../utils/formatters';
import { stripCaseIdPrefix } from '../../utils/patient';
import { generateHomeVisitPdf } from '../../utils/pdfExport';
import request from '../../utils/request';

import Button from 'primevue/button';
import Column from 'primevue/column';
import DataTable from 'primevue/datatable';
import Image from 'primevue/image';

const props = defineProps<{
    caseId: string;
    isPatientRole?: boolean;
}>();

const emit = defineEmits<{
    (e: 'edit-record', payload: { reportNo: string; record: any }): void;
}>();

const { t } = useI18n();

const historyList = ref<any[]>([]);
const loading = ref<boolean>(false);
const selectedRecords = ref<any[]>([]);

const fetchHistory = async (): Promise<void> => {
    if (!props.caseId) return;
    loading.value = true;
    try {
        const rawCaseId = stripCaseIdPrefix(props.caseId);
        console.log('Fetching history for case ID:', rawCaseId);
        const res = (await request.post('/servlet/api/getAllPatientHomeVisitData', [
            { case_id: rawCaseId },
        ])) as any;
        console.log('Raw history response:', res);

        const dataRows = res.data || [];
        const woundRows = res.wound || [];

        const normalizedData = dataRows.map((row: any) => {
            const norm = {} as any;
            for (const k of Object.keys(row)) {
                norm[k.toUpperCase()] = row[k];
            }

            // Find wounds matching this report
            const reportNo = norm.REPORT_NO || '';
            const matchingWounds = woundRows
                .filter((w: any) => {
                    const wReportNo = w.report_no || w.REPORT_NO || '';
                    return String(wReportNo) === String(reportNo);
                })
                .map((w: any) => {
                    const normW = {} as any;
                    for (const k of Object.keys(w)) {
                        normW[k.toUpperCase()] = w[k];
                    }
                    return normW;
                });

            norm.WOUNDS = matchingWounds;
            return norm;
        });

        historyList.value = normalizedData;
    } catch (error) {
        console.error('Failed to fetch home visit history:', error);
    } finally {
        loading.value = false;
    }
};

/**
 * 處置特定歷史健康篩檢紀錄之刪除請求
 */
const handleDelete = async (data: any): Promise<void> => {
    const reportNo = data.REPORT_NO;
    if (window.confirm(`${t('confirm_del')}${reportNo}?`)) {
        try {
            console.log('Deleting record:', reportNo);
            const res = (await request.get(
                `/servlet/homeVisit/deleteData?report_no=${reportNo}`,
            )) as any;
            if (res === true || res === 'true') {
                alert(t('del_success'));
                fetchHistory();
            } else {
                alert(t('del_failed'));
            }
        } catch (error) {
            console.error('Delete error:', error);
            alert(t('del_failed') + '：' + error);
        }
    }
};

/**
 * 觸發指定歷史篩檢報告之編輯業務
 */
const handleEdit = (data: any): void => {
    emit('edit-record', { reportNo: data.REPORT_NO, record: data });
};

const hasSelection = computed(() => selectedRecords.value.length > 0);

const exportSelectedPdf = () => {
    if (selectedRecords.value.length === 0) {
        alert(t('select_records_first'));
        return;
    }
    generateHomeVisitPdf(selectedRecords.value, props.caseId, '已選歷史紀錄');
};

const exportAllPdf = () => {
    if (historyList.value.length === 0) {
        alert(t('no_history_records'));
        return;
    }
    generateHomeVisitPdf(historyList.value, props.caseId, '全部歷史歷程');
};

defineExpose({
    fetchHistory,
    historyList,
});

onMounted(() => {
    fetchHistory();
});
</script>

<template>
    <div class="card border-none shadow-sm mt-2 overflow-hidden">
        <!-- 下載工具列（使用者角色） -->
        <div
            v-if="isPatientRole"
            class="flex justify-content-end gap-2 p-3 border-bottom-1 border-200"
        >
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

        <DataTable
            :value="historyList"
            v-model:selection="selectedRecords"
            stripedRows
            class="p-datatable-sm"
            paginator
            :rows="5"
        >
            <!-- 使用者角色：多選核取方塊 -->
            <Column
                v-if="isPatientRole"
                selectionMode="multiple"
                headerStyle="width: 3rem"
            ></Column>

            <!-- 醫護人員：刪除按鈕 -->
            <Column v-if="!isPatientRole" style="width: 3rem">
                <template #body="slotProps">
                    <Button
                        icon="pi pi-trash"
                        severity="danger"
                        variant="text"
                        rounded
                        @click="handleDelete(slotProps.data)"
                    />
                </template>
            </Column>

            <Column :header="t('date')" :pt="{ bodyCell: { 'data-label': t('date') } }">
                <template #body="slotProps">
                    {{ formatDateToSlash(slotProps.data.RECORD_DATE) }}
                </template>
            </Column>

            <Column
                field="REPORT_NO"
                :header="t('report_no')"
                class="font-bold text-blue-600"
                :pt="{ bodyCell: { 'data-label': t('report_no') } }"
            ></Column>

            <Column :header="t('bp')" :pt="{ bodyCell: { 'data-label': t('bp') } }">
                <template #body="slotProps">
                    <span v-if="slotProps.data.SBP !== undefined && slotProps.data.SBP !== null">
                        <span class="font-bold text-700">{{ slotProps.data.SBP }}</span> /
                        <span class="text-600">{{ slotProps.data.DBP }}</span>
                    </span>
                </template>
            </Column>

            <Column
                field="FBS"
                :header="t('fbs')"
                :pt="{ bodyCell: { 'data-label': t('fbs') } }"
            ></Column>
            <Column
                field="RBS"
                :header="t('rbs')"
                :pt="{ bodyCell: { 'data-label': t('rbs') } }"
            ></Column>

            <Column :header="t('spo2')" :pt="{ bodyCell: { 'data-label': t('spo2') } }">
                <template #body="slotProps">
                    <span v-if="slotProps.data.SPO2 !== undefined && slotProps.data.SPO2 !== null">
                        {{ slotProps.data.SPO2 }}%
                    </span>
                </template>
            </Column>

            <Column :header="t('temp')" :pt="{ bodyCell: { 'data-label': t('temp') } }">
                <template #body="slotProps">
                    <span
                        v-if="
                            slotProps.data.TEMPERATURE !== undefined &&
                            slotProps.data.TEMPERATURE !== null
                        "
                    >
                        {{ slotProps.data.TEMPERATURE }}°C
                    </span>
                </template>
            </Column>

            <Column
                field="PULSE"
                :header="t('pulse')"
                :pt="{ bodyCell: { 'data-label': t('pulse') } }"
            ></Column>
            <Column
                field="RESPIRATION"
                :header="t('resp')"
                :pt="{ bodyCell: { 'data-label': t('resp') } }"
            ></Column>

            <!-- 傷口圖片欄位 -->
            <Column
                :header="t('wound_images')"
                style="min-width: 120px"
                :pt="{ bodyCell: { 'data-label': t('wound_images') } }"
            >
                <template #body="slotProps">
                    <div
                        v-if="slotProps.data.WOUNDS && slotProps.data.WOUNDS.length > 0"
                        class="flex flex-wrap gap-2 justify-content-center"
                    >
                        <div
                            v-for="w in slotProps.data.WOUNDS"
                            :key="w.SORT"
                            class="flex flex-column align-items-center gap-1 border-1 border-100 border-round p-1 bg-gray-50"
                        >
                            <span class="text-xs text-teal-700 font-bold font-sans"
                                >#{{ w.SORT }}</span
                            >
                            <div
                                class="wound-thumb-container overflow-hidden border-round flex align-items-center justify-content-center bg-white shadow-1"
                            >
                                <Image
                                    v-if="w.IMG"
                                    :src="'/images/' + w.IMG"
                                    alt="Wound Image"
                                    preview
                                    class="w-full h-full border-round hover:scale-105 transition-all duration-200"
                                />
                                <div
                                    v-else
                                    class="flex align-items-center justify-content-center text-400 w-full h-full bg-gray-100"
                                >
                                    <i class="pi pi-image text-sm"></i>
                                </div>
                            </div>
                        </div>
                    </div>
                    <span v-else class="text-500">-</span>
                </template>
            </Column>

            <!-- 醫護人員：編輯按鈕 (已停用修改功能) -->
            <Column v-if="false" :header="t('action')" style="width: 6rem">
                <template #body="slotProps">
                    <Button
                        :label="t('edit_btn')"
                        icon="pi pi-pencil"
                        severity="warn"
                        size="small"
                        class="text-white w-full md:w-auto"
                        @click="handleEdit(slotProps.data)"
                    />
                </template>
            </Column>

            <template #empty>
                <div class="p-4 text-center text-500 font-bold">
                    <i class="pi pi-info-circle mr-2"></i>{{ t('no_data') }}
                </div>
            </template>
        </DataTable>
    </div>
</template>

<style scoped>
@media (min-width: 961px) {
    :deep(.p-datatable-thead > tr > th) {
        text-align: center;
        font-size: 0.85rem;
        background-color: #f8fafc;
    }
    :deep(.p-datatable-tbody > tr > td) {
        text-align: center;
        font-size: 0.85rem;
    }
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
        border: none;
        border-bottom: 1px solid #f1f5f9;
        padding: 0.5rem 0.75rem;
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

.wound-thumb-container {
    width: 60px;
    height: 45px;
}

:deep(.wound-thumb-container .p-image-img) {
    object-fit: cover;
    height: 45px;
    width: 60px;
    border-radius: 4px;
}
</style>
