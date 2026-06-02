<script setup lang="ts">
import Highcharts from 'highcharts';
import { nextTick, onMounted, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import { stripCaseIdPrefix } from '../../utils/patient';
import request from '../../utils/request';

import type { HealthScreeningForm } from '@/schemas/HealthScreeningForm';

import Card from 'primevue/card';
import Fluid from 'primevue/fluid';

const props = defineProps<{ caseId: string }>();
const { t, locale } = useI18n();

const historyData = ref<any[]>([]);
const loading = ref(false);

/**
 * 依據個案識別碼向後端獲取健康篩檢歷史資料
 */
const fetchHistory = async (): Promise<void> => {
    if (!props.caseId) return;
    loading.value = true;
    try {
        const rawCaseId = stripCaseIdPrefix(props.caseId);
        console.log('正在從後端獲取健康篩檢趨勢資料, caseId:', rawCaseId);
        const resList = (await request.post('/servlet/api/getAllPatientHSData', [
            { case_id: rawCaseId },
        ])) as any[];
        console.log('健康篩檢趨勢回傳結果:', resList);

        if (resList && resList.length > 0 && Array.isArray(resList[0])) {
            const rawList = resList[0];
            // 排序歷史紀錄，依 record_date 與 record_time 遞增排序，使折線圖由舊到新繪製
            rawList.sort((a: any, b: any) => {
                const dateA = (a.RECORD_DATE || a.record_date || '').replace(/-/g, '');
                const dateB = (b.RECORD_DATE || b.record_date || '').replace(/-/g, '');
                if (dateA !== dateB) {
                    return dateA.localeCompare(dateB);
                }
                const timeA = (a.RECORD_TIME || a.record_time || '').replace(/:/g, '');
                const timeB = (b.RECORD_TIME || b.record_time || '').replace(/:/g, '');
                return timeA.localeCompare(timeB);
            });
            historyData.value = rawList;
        } else {
            historyData.value = [];
        }
        renderAllCharts();
    } catch (error) {
        console.error('獲取健康篩檢趨勢失敗:', error);
    } finally {
        loading.value = false;
    }
};

/**
 * 依據指定之生理指標識別碼與語系標籤動態初始化 Highcharts 線性趨勢圖表
 * @param id DOM 節點容器識別碼
 * @param title 圖表標題文字
 * @param seriesName 資料序列名稱
 * @param dataKey 對應之健康篩檢表單實體鍵值
 */
const initChart = (
    id: string,
    title: string,
    seriesName: string,
    dataKey: keyof HealthScreeningForm,
    retries = 5,
): void => {
    const el = document.getElementById(id);
    if (!el) {
        if (retries > 0) {
            console.warn(
                `[Highcharts] Container #${id} not found, retrying in 100ms... (${retries} retries left)`,
            );
            setTimeout(() => {
                initChart(id, title, seriesName, dataKey, retries - 1);
            }, 100);
        } else {
            console.error(`[Highcharts] Container #${id} not found after all retries.`);
        }
        return;
    }

    const categories = historyData.value.map((d) => {
        const rawDate = d.RECORD_DATE || d.record_date || '';
        // 如果是無分隔符的 8 碼 (例如 20260525)，將其轉換為 yyyy-MM-dd
        if (rawDate.length === 8 && !rawDate.includes('-')) {
            return `${rawDate.substring(0, 4)}-${rawDate.substring(4, 6)}-${rawDate.substring(6, 8)}`;
        }
        return rawDate;
    });

    const seriesData = historyData.value.map((d) => {
        // 考慮大小寫欄位鍵值 (如 WEIGHT / weight)
        const val = d[dataKey] !== undefined ? d[dataKey] : d[String(dataKey).toLowerCase()];
        if (val === null || val === undefined || val === '') return null;
        const num = Number(val);
        return isNaN(num) ? null : num;
    });

    const getColor = (chartId: string) => {
        if (chartId.includes('weight')) return '#2c3e50';
        if (chartId.includes('bmi')) return '#3498db';
        if (chartId.includes('waist')) return '#16a085';
        if (chartId.includes('pulse')) return '#9b59b6';
        if (chartId.includes('sbp')) return '#e74c3c';
        if (chartId.includes('dbp')) return '#c0392b';
        if (chartId.includes('rbs')) return '#d35400';
        if (chartId.includes('fbs')) return '#e67e22';
        if (chartId.includes('cholesterol')) return '#27ae60';
        if (chartId.includes('visceral_fat')) return '#f39c12';
        if (chartId.includes('body_fat')) return '#f1c40f';
        return '#7f8c8d';
    };

    Highcharts.chart(id, {
        chart: { type: 'line', height: 280 },
        title: {
            text: title,
            align: 'left',
            style: { fontSize: '16px', fontWeight: 'bold' },
        },
        credits: { enabled: false },
        xAxis: { categories: categories, labels: { rotation: -45, style: { fontSize: '10px' } } },
        yAxis: { title: { text: '' } },
        series: [
            {
                name: seriesName,
                type: 'line',
                data: seriesData,
                color: getColor(id),
            },
        ],
    });
};

/**
 * 重新調用配置，刷新所有生理指標之趨勢分析圖表介面
 */
const renderAllCharts = (): void => {
    if (historyData.value.length === 0) return;
    nextTick(() => {
        initChart('weight_div', t('weight'), t('weight'), 'WEIGHT');
        initChart('bmi_div', t('bmi'), t('bmi'), 'BMI');
        initChart('waist_circum_div', t('waist_circum'), t('waist_circum'), 'WAIST_CIRCUM');
        initChart('pulse_div', t('pulse'), t('pulse'), 'PULSE');
        initChart('sbp_div', t('sbp'), t('sbp'), 'SBP');
        initChart('dbp_div', t('dbp'), t('dbp'), 'DBP');
        initChart('rbs_div', t('rbs'), t('rbs'), 'RBS');
        initChart('fbs_div', t('fbs'), t('fbs'), 'FBS');
        initChart('cholesterol_div', t('cholesterol'), t('cholesterol'), 'CHOLESTEROL');
        initChart('visceral_fat_div', t('visceral_fat'), t('visceral_fat'), 'VISCERAL_FAT');
        initChart('body_fat_div', t('body_fat'), t('body_fat'), 'BODY_FAT');
    });
};

watch(locale, (): void => {
    renderAllCharts();
});

watch(
    () => props.caseId,
    (): void => {
        fetchHistory();
    },
);

onMounted((): void => {
    fetchHistory();
});

defineExpose({
    fetchHistory,
});
</script>

<template>
    <Fluid>
        <div class="p-2 md:p-4">
            <h2 class="text-xl font-bold mb-4 text-700 px-2">{{ t('trends_title') }}</h2>

            <div v-if="loading" class="flex justify-content-center align-items-center p-8">
                <i class="pi pi-spin pi-spinner text-4xl text-blue-500"></i>
            </div>

            <div
                v-else-if="historyData.length === 0"
                class="flex align-items-center justify-content-center"
                style="min-height: calc(100vh - 350px)"
            >
                <Card class="shadow-sm border-none">
                    <template #content>
                        <div class="text-center py-6 text-600">
                            <i class="pi pi-chart-line text-4xl mb-3 text-400"></i>
                            <p class="m-0">{{ t('no_data') || '查無歷史紀錄。' }}</p>
                        </div>
                    </template>
                </Card>
            </div>

            <div v-else class="grid">
                <div
                    v-for="chart in [
                        { id: 'weight_div', key: 'WEIGHT' },
                        { id: 'bmi_div', key: 'BMI' },
                        { id: 'waist_circum_div', key: 'WAIST_CIRCUM' },
                        { id: 'pulse_div', key: 'PULSE' },
                        { id: 'sbp_div', key: 'SBP' },
                        { id: 'dbp_div', key: 'DBP' },
                        { id: 'rbs_div', key: 'RBS' },
                        { id: 'fbs_div', key: 'FBS' },
                        { id: 'cholesterol_div', key: 'CHOLESTEROL' },
                        { id: 'visceral_fat_div', key: 'VISCERAL_FAT' },
                        { id: 'body_fat_div', key: 'BODY_FAT' },
                    ]"
                    :key="chart.id"
                    class="col-12 md:col-6 p-2"
                >
                    <Card class="shadow-sm border-none overflow-hidden">
                        <template #content>
                            <div :id="chart.id" style="width: 100%"></div>
                        </template>
                    </Card>
                </div>
            </div>
        </div>
    </Fluid>
</template>

<style scoped>
:deep(.p-card-body) {
    padding: 0.75rem;
}
.grid > div {
    min-width: 0;
}
</style>
