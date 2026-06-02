<script setup lang="ts">
import Highcharts from 'highcharts';
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import { taiwanCities, taiwanDistricts } from '../../data/taiwanLocations';
import request from '../../utils/request';

import Button from 'primevue/button';
import Card from 'primevue/card';
import Checkbox from 'primevue/checkbox';
import DatePicker from 'primevue/datepicker';
import Fluid from 'primevue/fluid';
import InputGroup from 'primevue/inputgroup';
import InputGroupAddon from 'primevue/inputgroupaddon';
import Select from 'primevue/select';

const { t, locale } = useI18n();

const noData = ref<boolean>(false);

const dashboardCategories = ref<DashboardCategoryItem[]>([
    { NO: 'D01', NAME_EN: 'Hypertension', NAME_ZH: '高血壓篩檢' },
    { NO: 'D02', NAME_EN: 'Diabetes', NAME_ZH: '糖尿病篩檢' },
    { NO: 'D03', NAME_EN: 'CVD Screening', NAME_ZH: '心血管疾病篩檢' },
]);

const filter = reactive<FilterCriteriaState>({
    CITY: 'All',
    DISTRICT: 'All',
    START_DATE: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000),
    END_DATE: new Date(),
    CATEGORIES: ['D01', 'D02', 'D03'],
});

const districtOptions = computed(() => {
    const city = filter.CITY;
    if (city && taiwanDistricts[city]) {
        return ['All', ...taiwanDistricts[city]];
    }
    return ['All'];
});

watch(
    () => filter.CITY,
    (newCity) => {
        if (newCity && taiwanDistricts[newCity]) {
            const currentDistricts = ['All', ...taiwanDistricts[newCity]];
            if (!currentDistricts.includes(filter.DISTRICT)) {
                filter.DISTRICT = 'All';
            }
        } else {
            filter.DISTRICT = 'All';
        }
    },
);

/**
 * 依據後端多維度統計結果，動態初始化與渲染 Highcharts 長條圖表 (Column Chart)
 * @param data 統計指標資料點集合陣列
 */
const drawChart = (data: StatDataPoint[]): void => {
    Highcharts.chart('dashboard_container', {
        chart: { type: 'column' },
        title: { text: t('stat_title') },
        xAxis: {
            categories: data.map((d) => (locale.value === 'zh' ? d.TITLE_ZH : d.TITLE_EN)),
        },
        yAxis: {
            title: {
                text: locale.value === 'zh' ? '人數' : 'Count',
            },
        },
        credits: { enabled: false },
        series: [
            {
                name: t('conform'),
                type: 'column',
                data: data.map((d) => (typeof d.CONFORM === 'number' ? d.CONFORM : null)),
                color: '#fbbf24',
            },
            {
                name: t('total'),
                type: 'column',
                data: data.map((d) => (typeof d.TOTAL === 'number' ? d.TOTAL : null)),
                color: '#10b981',
            },
        ],
    });
};

/**
 * 校驗日期過濾條件區間，並向後端發起非同步篩檢指標成效統計查詢
 */
const doQuery = async (): Promise<void> => {
    if (filter.START_DATE && filter.END_DATE && filter.START_DATE > filter.END_DATE) {
        alert(t('err_date'));
        return;
    }

    try {
        const queryParams: Record<string, string> = {};
        if (filter.CITY && filter.CITY !== 'All') {
            queryParams.S_CITY = filter.CITY;
        }
        if (filter.DISTRICT && filter.DISTRICT !== 'All') {
            queryParams.S_DISTRICT = filter.DISTRICT;
        }

        const patients = (await request.post('/servlet/api/doQueryPatient', queryParams)) as any[];
        if (!patients || patients.length === 0) {
            noData.value = true;
            drawChart([]);
            return;
        }

        // 考慮將資料庫端點最佳化以提升擴充性
        const payload = patients.map((p) => ({
            case_id: p.case_id || p.CASE_ID,
        }));

        const hsRes = (await request.post('/servlet/api/getAllPatientHSData', payload)) as any[][];

        const records: any[] = [];
        if (hsRes && hsRes.length > 0) {
            hsRes.forEach((ptRecords) => {
                if (Array.isArray(ptRecords)) {
                    ptRecords.forEach((rec) => {
                        records.push(rec);
                    });
                }
            });
        }

        // Apply date filters if selected
        let filtered = records;
        if (filter.START_DATE) {
            const start = new Date(filter.START_DATE);
            filtered = filtered.filter((r) => new Date(r.record_date || r.create_date) >= start);
        }
        if (filter.END_DATE) {
            const end = new Date(filter.END_DATE);
            end.setHours(23, 59, 59, 999);
            filtered = filtered.filter((r) => new Date(r.record_date || r.create_date) <= end);
        }

        // Calculate statistics dynamically
        let totalBP = 0;
        let conformBP = 0;
        let totalSugar = 0;
        let conformSugar = 0;
        let totalCVD = 0;
        let conformCVD = 0;

        filtered.forEach((r) => {
            // 高血壓標準為 SBP 大於 130 或 DBP 大於 90
            const sbpVal = r.sbp ? parseFloat(r.sbp) : null;
            const dbpVal = r.dbp ? parseFloat(r.dbp) : null;
            if (sbpVal !== null || dbpVal !== null) {
                totalBP++;
                if ((sbpVal !== null && sbpVal > 130) || (dbpVal !== null && dbpVal > 90)) {
                    conformBP++;
                }
            }

            // 糖尿病標準為 FBS 大於 126 或 RBS 大於 200
            const fbsVal = r.fbs ? parseFloat(r.fbs) : null;
            const rbsVal = r.rbs ? parseFloat(r.rbs) : null;
            if (fbsVal !== null || rbsVal !== null) {
                totalSugar++;
                if ((fbsVal !== null && fbsVal > 126) || (rbsVal !== null && rbsVal > 200)) {
                    conformSugar++;
                }
            }

            // 心血管疾病風險評估
            const cvRisk = r.cv === true || r.cv === 'true' || r.cv === 'Y' || r.cv === '1';
            const cvRiskScore = r.cv_risk_score ? parseInt(r.cv_risk_score) : null;
            if (cvRisk || cvRiskScore !== null) {
                totalCVD++;
                if (cvRisk || (cvRiskScore !== null && cvRiskScore >= 20)) {
                    conformCVD++;
                }
            }
        });

        const statResults: StatDataPoint[] = [];

        // Push based on selected categories or show all if none selected
        const categories = filter.CATEGORIES.length > 0 ? filter.CATEGORIES : ['D01', 'D02', 'D03'];

        if (categories.includes('D01')) {
            statResults.push({
                TITLE_ZH: '高血壓篩檢',
                TITLE_EN: 'Hypertension Screening',
                CONFORM: conformBP,
                TOTAL: totalBP,
            });
        }
        if (categories.includes('D02')) {
            statResults.push({
                TITLE_ZH: '糖尿病篩檢',
                TITLE_EN: 'Diabetes Screening',
                CONFORM: conformSugar,
                TOTAL: totalSugar,
            });
        }
        if (categories.includes('D03')) {
            statResults.push({
                TITLE_ZH: '心血管疾病篩檢',
                TITLE_EN: 'CVD Screening',
                CONFORM: conformCVD,
                TOTAL: totalCVD,
            });
        }

        noData.value = statResults.length === 0;
        drawChart(statResults);
    } catch (error) {
        console.error('Fetch dashboard stats failed:', error);
        noData.value = true;
        drawChart([]);
    }
};

onMounted(() => {
    doQuery();
});

watch(locale, (): void => {
    doQuery();
});
</script>

<template>
    <div class="p-2 md:p-4">
        <Fluid>
            <div class="mb-4 px-2">
                <h1 class="text-2xl font-bold text-700 m-0">{{ t('stat_title') }}</h1>
            </div>

            <Card class="mb-4 border-none shadow-sm">
                <template #content>
                    <div class="grid p-fluid">
                        <div class="col-12 md:col-3">
                            <InputGroup>
                                <InputGroupAddon class="text-xs font-bold">{{
                                    t('city')
                                }}</InputGroupAddon>
                                <Select
                                    v-model="filter.CITY"
                                    :options="['All', ...taiwanCities]"
                                    placeholder="選擇縣市"
                                />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-3">
                            <InputGroup>
                                <InputGroupAddon class="text-xs font-bold">{{
                                    t('district')
                                }}</InputGroupAddon>
                                <Select
                                    v-model="filter.DISTRICT"
                                    :options="districtOptions"
                                    placeholder="選擇地區"
                                    :disabled="filter.CITY === 'All' || !filter.CITY"
                                />
                            </InputGroup>
                        </div>

                        <div class="col-12 md:col-3">
                            <DatePicker
                                v-model="filter.START_DATE"
                                :placeholder="t('start_date')"
                                dateFormat="yy/mm/dd"
                                showIcon
                                fluid
                            />
                        </div>

                        <div class="col-12 md:col-3">
                            <DatePicker
                                v-model="filter.END_DATE"
                                :placeholder="t('end_date')"
                                dateFormat="yy/mm/dd"
                                showIcon
                                fluid
                            />
                        </div>
                    </div>

                    <div class="mt-4 p-3 bg-gray-50 border-round">
                        <label class="block mb-3 font-bold text-base md:text-lg">{{
                            t('category')
                        }}</label>
                        <div class="grid p-fluid">
                            <div
                                v-for="cat in dashboardCategories"
                                :key="cat.NO"
                                class="col-12 md:col-4 flex align-items-center mb-2 md:mb-0"
                            >
                                <Checkbox
                                    :inputId="cat.NO"
                                    :value="cat.NO"
                                    v-model="filter.CATEGORIES"
                                    class="mr-3"
                                />
                                <label
                                    :for="cat.NO"
                                    class="text-lg md:text-xl font-bold cursor-pointer select-none whitespace-nowrap text-700"
                                >
                                    {{ locale === 'zh' ? cat.NAME_ZH : cat.NAME_EN }}
                                </label>
                            </div>
                        </div>
                    </div>

                    <!-- 篩檢指標資料來源說明區 -->
                    <div
                        class="mt-4 p-3 bg-blue-50 border-round text-sm text-700 leading-normal border-left-3 border-blue-500"
                    >
                        <div class="font-bold mb-2 text-blue-800">
                            {{
                                locale === 'zh'
                                    ? '篩檢指標資料來源說明'
                                    : 'Data Source Description for Screening Metrics'
                            }}
                        </div>
                        <ul class="list-disc pl-4 m-0 flex flex-column gap-1">
                            <template v-if="locale === 'zh'">
                                <li>
                                    <strong>高血壓篩檢</strong>：分析個案生理量測的<strong
                                        >血壓值（收縮壓 &gt; 130 mmHg 或舒張壓 &gt; 90
                                        mmHg）</strong
                                    >。
                                </li>
                                <li>
                                    <strong>糖尿病篩檢</strong>：分析個案血糖量測的<strong
                                        >空腹血糖 (FBS &gt; 126 mg/dL) 或隨機血糖 (RBS &gt; 200
                                        mg/dL)</strong
                                    >。
                                </li>
                                <li>
                                    <strong>心血管疾病篩檢</strong>：分析個案填寫的<strong
                                        >既往心血管疾病史或 10 年心血管風險評估分數 (&ge;
                                        20%)</strong
                                    >。
                                </li>
                            </template>
                            <template v-else>
                                <li>
                                    <strong>Hypertension</strong>: Analyzes blood pressure readings
                                    (<strong>SBP &gt; 130 mmHg or DBP &gt; 90 mmHg</strong>).
                                </li>
                                <li>
                                    <strong>Diabetes</strong>: Analyzes blood glucose readings
                                    (<strong>FBS &gt; 126 mg/dL or RBS &gt; 200 mg/dL</strong>).
                                </li>
                                <li>
                                    <strong>CVD Screening</strong>: Analyzes documented
                                    <strong
                                        >CVD history or 10-year risk assessment scores (&ge;
                                        20%)</strong
                                    >.
                                </li>
                            </template>
                        </ul>
                    </div>

                    <div class="flex justify-content-end gap-2 mt-4">
                        <Button
                            :label="t('search_btn')"
                            icon="pi pi-search"
                            class="w-full md:w-10rem"
                            @click="doQuery"
                        />
                    </div>
                </template>
            </Card>

            <Card class="border-none shadow-md overflow-hidden">
                <template #content>
                    <div
                        id="dashboard_container"
                        v-show="!noData"
                        class="w-full"
                        style="height: 400px"
                    ></div>
                    <div v-if="noData" class="p-5 text-center text-orange-500 font-bold">
                        <i class="pi pi-exclamation-circle mr-2"></i>{{ t('no_match_data') }}
                    </div>
                </template>
            </Card>
        </Fluid>
    </div>
</template>

<style scoped>
@media (max-width: 768px) {
    :deep(.highcharts-title) {
        font-size: 14px !important;
    }
}
</style>
