<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import {
    formatBP,
    formatCvdRisk,
    formatDrink,
    formatRecordDate,
    formatSmoke,
    getCvdRiskSeverity,
    getDmRiskLabel,
    getDmRiskSeverity,
    getVal,
    shouldRefer,
} from '../../utils/formatters';
import request from '../../utils/request';

import Button from 'primevue/button';
import Card from 'primevue/card';
import Column from 'primevue/column';
import DataTable from 'primevue/datatable';
import DatePicker from 'primevue/datepicker';
import Fluid from 'primevue/fluid';
import InputGroup from 'primevue/inputgroup';
import InputGroupAddon from 'primevue/inputgroupaddon';
import Select from 'primevue/select';
import Tag from 'primevue/tag';

const { t } = useI18n();

const reportCategories: ReportCategoryItem[] = [
    { NO: 'R001', NAME: 'Screening Detail' },
    { NO: 'R002', NAME: 'Wound Progress' },
];

const filter = reactive<ReportCriteriaFilter>({
    REPORT_CLASS: '',
    HEALTH_REGION: '',
    START_DATE: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000),
    END_DATE: new Date(),
});

const dataList = ref<ReportRecordData[]>([]);

/**
 * 依據多維度篩選過濾條件，向後端發起非同步報表清單檢索請求
 */
const doQuery = async (): Promise<void> => {
    try {
        const queryParams: Record<string, string> = {};
        if (filter.HEALTH_REGION && filter.HEALTH_REGION !== 'All') {
            queryParams.S_DISTRICT = filter.HEALTH_REGION;
        }

        const patients = (await request.post('/servlet/api/doQueryPatient', queryParams)) as any[];
        if (!patients || patients.length === 0) {
            dataList.value = [];
            return;
        }

        const payload = patients.map((p) => ({
            case_id: p.case_id || p.CASE_ID,
        }));

        const hsRes = (await request.post('/servlet/api/getAllPatientHSData', payload)) as any[][];

        const formattedRecords: ReportRecordData[] = [];
        if (hsRes && hsRes.length > 0) {
            hsRes.forEach((ptRecords) => {
                if (Array.isArray(ptRecords)) {
                    ptRecords.forEach((rec) => {
                        const pt = patients.find((p) => (p.case_id || p.CASE_ID) === rec.case_id);
                        const patientName = pt
                            ? [pt.last_name, pt.first_name].filter(Boolean).join('')
                            : 'Unknown';

                        formattedRecords.push({
                            CASE_ID: 'C' + rec.case_id,
                            PATIENT_NAME: patientName,
                            rawRecord: rec,
                        });
                    });
                }
            });
        }

        let filtered = formattedRecords;
        if (filter.START_DATE) {
            const start = new Date(filter.START_DATE);
            filtered = filtered.filter((r) => {
                const dateStr = String(r.rawRecord.record_date ?? r.rawRecord.RECORD_DATE ?? '');
                let d: Date;
                if (dateStr.length === 8 && !dateStr.includes('-')) {
                    d = new Date(
                        `${dateStr.substring(0, 4)}-${dateStr.substring(4, 6)}-${dateStr.substring(6, 8)}`,
                    );
                } else {
                    d = new Date(dateStr);
                }
                return d >= start;
            });
        }
        if (filter.END_DATE) {
            const end = new Date(filter.END_DATE);
            end.setHours(23, 59, 59, 999);
            filtered = filtered.filter((r) => {
                const dateStr = String(r.rawRecord.record_date ?? r.rawRecord.RECORD_DATE ?? '');
                let d: Date;
                if (dateStr.length === 8 && !dateStr.includes('-')) {
                    d = new Date(
                        `${dateStr.substring(0, 4)}-${dateStr.substring(4, 6)}-${dateStr.substring(6, 8)}`,
                    );
                } else {
                    d = new Date(dateStr);
                }
                return d <= end;
            });
        }

        dataList.value = filtered;
    } catch (error) {
        console.error('Query reports failed:', error);
        dataList.value = [];
    }
};

onMounted(() => {
    doQuery();
});

/**
 * 觸發當前報表資料集之二進位制大物件 (Blob) 封裝，並導出符合各臨床維度之 Excel 試算表檔案
 */
const doDownload = (): void => {
    if (dataList.value.length === 0) {
        alert(t('no_download_records'));
        return;
    }

    const headers = [
        '個案編號',
        '病患姓名',
        '報告編號',
        '紀錄日期',
        '吸菸',
        '飲酒',
        '身高',
        '體重',
        'BMI',
        '腰圍',
        '脈搏',
        '血壓',
        'RBS',
        'FBS',
        '膽固醇',
        '內臟脂肪',
        '體脂肪',
        'CVD風險',
        '糖尿病風險',
        '轉介',
        '備註',
    ];

    const rows = dataList.value.map((item) => {
        const row = item.rawRecord;
        return [
            item.CASE_ID,
            item.PATIENT_NAME,
            getVal(row, 'report_no', 'REPORT_NO'),
            formatRecordDate(row),
            formatSmoke(row),
            formatDrink(row),
            getVal(row, 'height', 'HEIGHT'),
            getVal(row, 'weight', 'WEIGHT'),
            getVal(row, 'bmi', 'BMI'),
            getVal(row, 'waist_circum', 'WAIST_CIRCUM'),
            getVal(row, 'pulse', 'PULSE'),
            formatBP(row),
            getVal(row, 'rbs', 'RBS'),
            getVal(row, 'fbs', 'FBS'),
            getVal(row, 'cholesterol', 'CHOLESTEROL'),
            getVal(row, 'visceral_fat', 'VISCERAL_FAT'),
            getVal(row, 'body_fat', 'BODY_FAT'),
            formatCvdRisk(row),
            getDmRiskLabel(row),
            shouldRefer(row) ? 'Y' : '',
            getVal(row, 'remark', 'REMARK'),
        ]
            .map((v) => `"${String(v).replace(/"/g, '""')}"`)
            .join(',');
    });

    const csvContent = '\uFEFF' + headers.join(',') + '\n' + rows.join('\n');
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = `健康篩檢統計報表_${new Date().toISOString().slice(0, 10)}.csv`;
    link.click();
    URL.revokeObjectURL(link.href);
};
</script>

<template>
    <div class="p-2 md:p-4">
        <Fluid>
            <div class="mb-4 px-2">
                <h1 class="text-2xl font-bold text-teal-800 m-0">{{ t('report_list_title') }}</h1>
            </div>

            <Card class="mb-4 border-none shadow-sm overflow-hidden">
                <template #content>
                    <div class="grid p-fluid">
                        <div class="col-12 md:col-6">
                            <InputGroup>
                                <InputGroupAddon class="text-xs bg-gray-50 min-w-7rem font-bold">
                                    {{ t('category') }}
                                </InputGroupAddon>
                                <Select
                                    v-model="filter.REPORT_CLASS"
                                    :options="reportCategories"
                                    optionLabel="NAME"
                                    optionValue="NO"
                                    :placeholder="t('choose')"
                                />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-6">
                            <InputGroup>
                                <InputGroupAddon class="text-xs bg-gray-50 min-w-7rem font-bold">
                                    {{ t('region') }}
                                </InputGroupAddon>
                                <Select
                                    v-model="filter.HEALTH_REGION"
                                    :options="['1', '2', 'All']"
                                    :placeholder="t('choose')"
                                />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-6">
                            <InputGroup>
                                <InputGroupAddon class="text-xs font-bold">{{
                                    t('start_date')
                                }}</InputGroupAddon>
                                <DatePicker
                                    v-model="filter.START_DATE"
                                    dateFormat="yy/mm/dd"
                                    showIcon
                                />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-6">
                            <InputGroup>
                                <InputGroupAddon class="text-xs font-bold">{{
                                    t('end_date')
                                }}</InputGroupAddon>
                                <DatePicker
                                    v-model="filter.END_DATE"
                                    dateFormat="yy/mm/dd"
                                    showIcon
                                />
                            </InputGroup>
                        </div>
                    </div>

                    <div class="flex flex-wrap justify-content-end gap-2 mt-4">
                        <Button
                            :label="t('search')"
                            icon="pi pi-search"
                            class="w-full md:w-10rem"
                            @click="doQuery"
                        />
                        <Button
                            :label="t('download')"
                            icon="pi pi-file-excel"
                            severity="warn"
                            class="w-full md:w-10rem text-white"
                            @click="doDownload"
                        />
                    </div>
                </template>
            </Card>

            <div class="card border-none shadow-md overflow-hidden">
                <DataTable
                    :value="dataList"
                    stripedRows
                    scrollable
                    scrollWidth="100%"
                    class="p-datatable-sm"
                    paginator
                    :rows="10"
                >
                    <Column header="# " style="min-width: 50px">
                        <template #body="slotProps">{{ slotProps.index + 1 }}</template>
                    </Column>

                    <Column
                        field="CASE_ID"
                        header="Case ID"
                        style="min-width: 120px"
                        class="font-bold"
                    ></Column>
                    <Column field="PATIENT_NAME" header="姓名" style="min-width: 100px"></Column>

                    <Column
                        :field="(row: any) => row.rawRecord.report_no || row.rawRecord.REPORT_NO"
                        header="報告編號"
                        style="min-width: 100px"
                    ></Column>

                    <Column
                        :field="
                            (row: any) => {
                                const rawDate =
                                    row.rawRecord.record_date || row.rawRecord.RECORD_DATE;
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
                        header="篩檢日期"
                        style="min-width: 120px"
                    ></Column>

                    <Column header="吸菸史" style="min-width: 110px">
                        <template #body="slotProps">
                            {{ formatSmoke(slotProps.data.rawRecord) }}
                        </template>
                    </Column>

                    <Column header="飲酒史" style="min-width: 110px">
                        <template #body="slotProps">
                            {{ formatDrink(slotProps.data.rawRecord) }}
                        </template>
                    </Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.rawRecord.height !== undefined
                                    ? row.rawRecord.height
                                    : row.rawRecord.HEIGHT
                        "
                        header="身高 (cm)"
                        style="min-width: 100px"
                    ></Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.rawRecord.weight !== undefined
                                    ? row.rawRecord.weight
                                    : row.rawRecord.WEIGHT
                        "
                        header="體重 (kg)"
                        style="min-width: 100px"
                    ></Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.rawRecord.bmi !== undefined
                                    ? row.rawRecord.bmi
                                    : row.rawRecord.BMI
                        "
                        header="BMI"
                        style="min-width: 80px"
                    ></Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.rawRecord.waist_circum !== undefined
                                    ? row.rawRecord.waist_circum
                                    : row.rawRecord.WAIST_CIRCUM
                        "
                        header="腰圍 (cm)"
                        style="min-width: 100px"
                    ></Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.rawRecord.pulse !== undefined
                                    ? row.rawRecord.pulse
                                    : row.rawRecord.PULSE
                        "
                        header="脈搏 (bpm)"
                        style="min-width: 90px"
                    ></Column>

                    <Column header="血壓 (mmHg)" style="min-width: 110px">
                        <template #body="slotProps">
                            {{ formatBP(slotProps.data.rawRecord) }}
                        </template>
                    </Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.rawRecord.rbs !== undefined
                                    ? row.rawRecord.rbs
                                    : row.rawRecord.RBS
                        "
                        header="RBS (mg/dL)"
                        style="min-width: 100px"
                    ></Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.rawRecord.fbs !== undefined
                                    ? row.rawRecord.fbs
                                    : row.rawRecord.FBS
                        "
                        header="FBS (mg/dL)"
                        style="min-width: 100px"
                    ></Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.rawRecord.cholesterol !== undefined
                                    ? row.rawRecord.cholesterol
                                    : row.rawRecord.CHOLESTEROL
                        "
                        header="膽固醇"
                        style="min-width: 110px"
                    ></Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.rawRecord.visceral_fat !== undefined
                                    ? row.rawRecord.visceral_fat
                                    : row.rawRecord.VISCERAL_FAT
                        "
                        header="內臟脂肪"
                        style="min-width: 110px"
                    ></Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.rawRecord.body_fat !== undefined
                                    ? row.rawRecord.body_fat
                                    : row.rawRecord.BODY_FAT
                        "
                        header="體脂肪 (%)"
                        style="min-width: 100px"
                    ></Column>

                    <Column header="CVD 心血管風險" style="min-width: 130px">
                        <template #body="slotProps">
                            <Tag
                                :value="formatCvdRisk(slotProps.data.rawRecord)"
                                :severity="getCvdRiskSeverity(slotProps.data.rawRecord)"
                                class="text-xs"
                            />
                        </template>
                    </Column>

                    <Column header="糖尿病風險 (FINDRISC)" style="min-width: 170px">
                        <template #body="slotProps">
                            <Tag
                                :value="getDmRiskLabel(slotProps.data.rawRecord)"
                                :severity="getDmRiskSeverity(slotProps.data.rawRecord)"
                                class="text-xs"
                            />
                        </template>
                    </Column>

                    <Column header="轉介" style="min-width: 80px">
                        <template #body="slotProps">
                            <div
                                :class="{
                                    'yellow-highlight': shouldRefer(slotProps.data.rawRecord),
                                }"
                                class="p-1 px-2 border-round text-center"
                            >
                                {{ shouldRefer(slotProps.data.rawRecord) ? 'Y' : '' }}
                            </div>
                        </template>
                    </Column>

                    <Column
                        :field="
                            (row: any) =>
                                row.rawRecord.remark !== undefined
                                    ? row.rawRecord.remark
                                    : row.rawRecord.REMARK
                        "
                        header="備註"
                        style="min-width: 150px"
                    ></Column>

                    <template #empty>
                        <div class="p-5 text-center text-500 font-bold">
                            <i class="pi pi-info-circle mr-2"></i>{{ t('no_report_data') }}
                        </div>
                    </template>
                </DataTable>
            </div>
        </Fluid>
    </div>
</template>

<style scoped>
.yellow-highlight {
    background-color: #ffff00;
    font-weight: bold;
    text-align: center;
    display: inline-block;
}

html.dark .yellow-highlight {
    background-color: #b5a000;
    color: #ffffff;
}
</style>
