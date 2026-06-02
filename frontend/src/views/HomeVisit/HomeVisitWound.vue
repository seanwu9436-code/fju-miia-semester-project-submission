<script setup lang="ts">
import { onMounted, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import { stripCaseIdPrefix } from '../../utils/patient';
import request from '../../utils/request';

import Button from 'primevue/button';
import Card from 'primevue/card';
import Fluid from 'primevue/fluid';
import Image from 'primevue/image';

const props = defineProps<{
    caseId: string;
}>();

const { t } = useI18n();
const hasMore = ref<boolean>(false);
const woundHistory = ref<WoundHistoryRecord[]>([]);

const fetchHistory = async (): Promise<void> => {
    if (!props.caseId) return;
    try {
        const rawCaseId = stripCaseIdPrefix(props.caseId);
        console.log('HomeVisitWound fetching history for caseId:', rawCaseId);
        const res = (await request.post('/servlet/api/getAllPatientHomeVisitData', [
            { case_id: rawCaseId },
        ])) as any;
        console.log('Wound history response:', res);

        const woundRows = res.wound || [];

        // Group by report_no
        const groups: {
            [key: string]: {
                recordDate: string;
                recordTime: string;
                reportNo: string;
                wounds: WoundRecord[];
            };
        } = {};

        woundRows.forEach((row: any) => {
            const reportNo = row.report_no || row.REPORT_NO;
            if (!reportNo) return;

            const sortVal = row.wound_sort || row.WOUND_SORT;
            if (!sortVal) return;

            if (!groups[reportNo]) {
                groups[reportNo] = {
                    recordDate: row.record_date || row.RECORD_DATE || '',
                    recordTime: row.record_time || row.RECORD_TIME || '',
                    reportNo: reportNo,
                    wounds: [],
                };
            }

            groups[reportNo].wounds.push({
                SORT: Number(sortVal),
                IMG: row.image_name || row.IMAGE_NAME || '',
                L: Number(
                    row.wound_length !== undefined ? row.wound_length : row.WOUND_LENGTH || 0,
                ),
                W: Number(row.wound_width !== undefined ? row.wound_width : row.WOUND_WIDTH || 0),
                D: Number(row.wound_depth !== undefined ? row.wound_depth : row.WOUND_DEPTH || 0),
            } as WoundRecord);
        });

        // Convert to WoundHistoryRecord[] and sort by date & time descending
        const sortedHistory = Object.values(groups)
            .map((g) => {
                const dateStr = g.recordDate.replace(/-/g, '');
                const timeStr = g.recordTime.replace(/:/g, '');

                let formattedDate = g.recordDate;
                if (dateStr.length === 8) {
                    formattedDate = `${dateStr.substring(0, 4)}/${dateStr.substring(4, 6)}/${dateStr.substring(6, 8)}`;
                }
                let formattedTime = g.recordTime;
                if (timeStr.length >= 4) {
                    formattedTime = `${timeStr.substring(0, 2)}:${timeStr.substring(2, 4)}`;
                }

                // Sort wounds by SORT ascending
                const sortedWounds = [...g.wounds].sort((a, b) => a.SORT - b.SORT);

                return {
                    RECORD_AT: `${formattedDate} ${formattedTime}`.trim(),
                    WOUNDS: sortedWounds,
                    rawDate: dateStr,
                    rawTime: timeStr,
                };
            })
            .sort((a, b) => {
                const dateCompare = b.rawDate.localeCompare(a.rawDate);
                if (dateCompare !== 0) return dateCompare;
                return b.rawTime.localeCompare(a.rawTime);
            });

        woundHistory.value = sortedHistory;
    } catch (error) {
        console.error('Failed to fetch wound history:', error);
    }
};

watch(
    () => props.caseId,
    () => {
        fetchHistory();
    },
);

defineExpose({
    fetchHistory,
});

onMounted(() => {
    fetchHistory();
});

/**
 * 觸發非同步分頁請求，自後端加載更多歷史訪視傷口之追蹤紀錄
 */
const loadMore = (): void => {
    console.log('Loading more data...');
    hasMore.value = false;
};
</script>

<template>
    <div class="p-2">
        <Fluid>
            <div class="flex flex-column gap-4">
                <div v-for="record in woundHistory" :key="record.RECORD_AT" class="w-full">
                    <Card class="border-none shadow-sm overflow-hidden">
                        <template #title>
                            <div
                                class="flex align-items-center gap-2 p-3 bg-teal-50 border-bottom-1 border-100"
                            >
                                <i class="pi pi-calendar text-teal-700 text-lg"></i>
                                <span class="font-bold text-teal-800 text-lg">{{
                                    record.RECORD_AT
                                }}</span>
                            </div>
                        </template>
                        <template #content>
                            <div class="flex flex-wrap gap-4 p-4 justify-content-start bg-white">
                                <div
                                    v-for="w in record.WOUNDS"
                                    :key="w.SORT"
                                    class="flex flex-column align-items-center gap-3 p-3 border-1 border-100 border-round bg-gray-50 hover:shadow-2 transition-duration-200"
                                    style="width: 160px"
                                >
                                    <div
                                        class="flex align-items-center justify-content-between w-full border-bottom-1 border-200 pb-2"
                                    >
                                        <span
                                            class="font-bold text-teal-700 flex align-items-center gap-1"
                                        >
                                            <i class="pi pi-tag"></i>
                                            {{ t('wound_num') }}{{ w.SORT }}
                                        </span>
                                    </div>

                                    <div
                                        class="wound-img-container flex align-items-center justify-content-center border-round overflow-hidden bg-white shadow-1"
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
                                            class="flex flex-column align-items-center justify-content-center text-400 w-full h-full py-4 bg-gray-100"
                                        >
                                            <i class="pi pi-image text-3xl"></i>
                                            <span class="text-xs mt-1">{{ t('no_photo') }}</span>
                                        </div>
                                    </div>

                                    <div
                                        class="text-sm font-semibold font-mono bg-teal-50 text-teal-800 p-2 border-round w-full text-center"
                                    >
                                        <span class="text-xs text-500 block mb-1 font-sans"
                                            >L × W × D</span
                                        >
                                        {{ w.L }} × {{ w.W }} × {{ w.D }} cm
                                    </div>
                                </div>
                            </div>
                        </template>
                    </Card>
                </div>

                <!-- Empty state -->
                <Card v-if="woundHistory.length === 0" class="border-none shadow-sm">
                    <template #content>
                        <div class="p-5 text-center text-500 font-bold bg-white">
                            <i class="pi pi-info-circle mr-2 text-xl"></i>{{ t('no_data') }}
                        </div>
                    </template>
                </Card>

                <div v-if="hasMore" class="flex justify-content-center mt-4 mb-2">
                    <Button
                        :label="t('show_more')"
                        icon="pi pi-angle-double-down"
                        severity="secondary"
                        variant="outlined"
                        @click="loadMore"
                        class="px-6 w-full md:w-auto"
                    />
                </div>
            </div>
        </Fluid>
    </div>
</template>

<style scoped>
.wound-img-container {
    width: 120px;
    height: 90px;
}

:deep(.p-image-img) {
    object-fit: cover;
    height: 90px;
    width: 120px;
    border-radius: 6px;
}

:deep(.p-card-body) {
    padding: 0;
}

:deep(.p-card-content) {
    padding: 0;
}
</style>
