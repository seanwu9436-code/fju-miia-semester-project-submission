<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute } from 'vue-router';
import { authService } from '../../utils/auth';
import { computeAge, stripCaseIdPrefix } from '../../utils/patient';
import request from '../../utils/request';

import Fluid from 'primevue/fluid';
import Tab from 'primevue/tab';
import TabList from 'primevue/tablist';
import TabPanel from 'primevue/tabpanel';
import TabPanels from 'primevue/tabpanels';
import Tabs from 'primevue/tabs';

import FormSaveFooter from '../../components/FormSaveFooter.vue';
import PatientInfoHeader from '../../components/PatientInfoHeader.vue';
import PatientPickerPanel from '../../components/PatientPickerPanel.vue';
import HealthScreeningCurve from './HealthScreeningCurve.vue';
import HealthScreeningHistory from './HealthScreeningHistory.vue';
import HealthScreeningRecord from './HealthScreeningRecord.vue';

const route = useRoute();
const { t } = useI18n();

const selectedCaseId = ref<string>(
    (() => {
        const fromQuery = (route.query.case_id as string) || (route.query.CASE_ID as string);
        if (fromQuery) return fromQuery;
        if (authService.getRoleId() === 'patient') {
            return authService.getCaseId() || authService.getUsername() || '';
        }
        return '';
    })(),
);

const patientData = reactive<PatientProfile>({
    case_id: selectedCaseId.value,
    patient_id: '',
    sex: '',
    first_name: '',
    last_name: '',
    birth: '',
    age: 0,
    phone: '',
    report_no: (route.query.report_no as string) || (route.query.REPORT_NO as string) || '',
});

const isPatientRole = computed(() => authService.getRoleId() === 'patient');
const activeValue = ref<string>(authService.getRoleId() === 'patient' ? '1' : '0');
const recordRef = ref<any>(null);
const historyRef = ref<any>(null);
const curveRef = ref<any>(null);

/**
 * 在頁面加載時，向後端獲取此 case_id 個案的真實基本資料
 */
const fetchPatientData = async (): Promise<void> => {
    try {
        // 資料庫的 case_id 不帶 "C" 前綴，查詢前需要去掉
        const rawCaseId = stripCaseIdPrefix(patientData.case_id);

        console.log('正在載入個案之真實基本資料, case_id (raw):', rawCaseId);

        // 呼叫 /servlet/api/getAllPatientData，傳送 [{case_id: ...}] 陣列
        const resList = (await request.post('/servlet/api/getAllPatientData', [
            { case_id: rawCaseId },
        ])) as any[];
        console.log('後端回傳個案真實基本資料:', resList);

        if (resList && resList.length > 0 && (resList[0].patient_id || resList[0].first_name)) {
            const pt = resList[0];
            patientData.patient_id = pt.patient_id || '';
            patientData.first_name = pt.first_name || '';
            patientData.last_name = pt.last_name || '';

            // 性別：資料庫存 '1'=男(M), '2'=女(F)
            const sexVal = String(pt.sex || '');
            patientData.sex = sexVal === '2' ? 'F' : 'M';

            patientData.birth = pt.birth || '';
            patientData.phone = pt.phone || '';

            if (pt.birth) {
                const age = computeAge(String(pt.birth));
                patientData.age = typeof age === 'number' && age > 0 ? age : 0;
            }
        } else if (isPatientRole.value) {
            patientData.first_name = authService.getFirstName() || '';
            patientData.last_name = authService.getLastName() || '';
        } else {
            console.warn('找不到個案資料，case_id:', rawCaseId);
        }
    } catch (error) {
        console.error('載入個案資料失敗:', error);
    }
};

onMounted(() => {
    fetchPatientData();
});

// 當切換分頁時，自動重新載入對應分頁的最新資料
watch(activeValue, async (newVal) => {
    if (newVal === '1') {
        await nextTick();
        if (historyRef.value) {
            historyRef.value.fetchHistory();
        }
    } else if (newVal === '2') {
        await nextTick();
        if (curveRef.value) {
            curveRef.value.fetchHistory();
        }
    }
});

/**
 * 執行糖尿病與酒精篩檢表單之核心業務邏輯存檔
 */
const doSave = async (): Promise<void> => {
    if (!recordRef.value) return;

    try {
        const recordData = recordRef.value.getFormData();
        console.log('取得子組件表單資料:', recordData);

        const formFields: any = {};
        for (const [key, value] of Object.entries(recordData.form)) {
            formFields[key.toLowerCase()] = value;
        }

        // 資料庫 case_id 不帶 "C" 前綴
        const rawCaseId = stripCaseIdPrefix(patientData.case_id);

        // 優先使用當前登入者（操作者）的帳號，若無登入者則以病患的 case_id 作為備份
        const operatorUsername = authService.getUsername() || rawCaseId;

        // 以 patient_id 作為建立者 ID
        const patientUsername = patientData.patient_id || rawCaseId;

        const payload = {
            sqlAction: patientData.report_no ? 'U' : 'I',
            case_id: rawCaseId,
            report_no: patientData.report_no || '',
            age: patientData.age,

            ...formFields,

            // 紀錄日期與時間 (轉為後端要求的 yyyyMMdd 與 HHmmss 純數字格式，去除分隔符)
            record_date: recordData.record_date ? recordData.record_date.replace(/-/g, '') : '',
            record_time: recordData.record_time ? recordData.record_time.replace(/:/g, '') : '',

            // 其他系統必要欄位與暫存/正式狀態碼
            status: 11, // "11" 正式儲存
            device_name: 'web',
            isdc: false,
            create_username: patientUsername,
            modify_username: operatorUsername,
            receive_case_id: rawCaseId,
            receive_report_no: patientData.report_no || '',
        };

        console.log('正在向後端發送健康篩檢資料 API 封包:', payload);
        const resList = (await request.post('/servlet/api/saveHealthScreeningData', [
            payload,
        ])) as any[];
        console.log('健康篩檢存檔成功回傳結果:', resList);

        const result = resList && resList.length > 0 ? resList[0] : null;
        if (!result) {
            throw new Error('儲存失敗：無法取得後端回傳結果');
        }
        if (result.EXCEPTION) {
            throw new Error('後端例外：' + result.EXCEPTION);
        }
        if (
            result.ISOK === false ||
            result.isok === false ||
            result.ISOK === 'false' ||
            result.isok === 'false'
        ) {
            throw new Error('儲存失敗：資料庫寫入未成功');
        }

        alert(t('save_success_health'));

        // 1. 儲存成功後，清除 report_no 並重置表單狀態，以利下一筆紀錄為「新增」模式！
        patientData.report_no = '';
        if (recordRef.value) {
            recordRef.value.resetForm();
        }

        // 2. 局部刷新健康篩檢歷史紀錄列表與趨勢圖表，確保最新資料立刻顯示出來！
        if (historyRef.value) {
            historyRef.value.fetchHistory();
        }
        if (curveRef.value) {
            curveRef.value.fetchHistory();
        }

        // 3. 將頁籤切換至第二個頁籤「歷史紀錄」 (Tab 1)，提升使用者操作體驗！
        activeValue.value = '1';
    } catch (error: any) {
        console.error('健康篩檢資料儲存失敗:', error);
        alert(t('save_failed') + ': ' + (error.message || error));
    }
};

const handleEditRecord = async (payload: any) => {
    console.log('接收到修改歷史報告請求, payload:', payload);

    // 1. 優先使用 payload 裡面的完整 record 物件，如果沒有再從 historyList 尋找
    const record =
        payload.record ||
        historyRef.value?.historyList?.find(
            (item: any) => String(item.report_no || item.REPORT_NO) === String(payload.reportNo),
        );

    console.log('要回填的歷史紀錄:', record);

    if (record) {
        // 2. 紀錄報告編號，並先切換回第一個頁籤「篩檢錄入 (Tab 0)」
        patientData.report_no = payload.reportNo;
        activeValue.value = '0';

        // 延遲以防 DOM 未掛載
        let retries = 10;
        while (!recordRef.value && retries > 0) {
            await nextTick();
            await new Promise((resolve) => setTimeout(resolve, 50));
            retries--;
        }

        // 4. 掛載成功後，安全且順暢地回填資料
        if (recordRef.value) {
            recordRef.value.setFormData(record);
            console.log('修改歷史報告資料回填成功！當前 report_no:', patientData.report_no);
        } else {
            console.error('頁籤已切換，但 recordRef.value 依然為空，回填失敗！');
            alert(t('form_load_failed'));
        }
    } else {
        console.error('找不到此報告編號的歷史紀錄：', payload.reportNo);
    }
};

const cancelEdit = (): void => {
    console.log('使用者點擊取消修改，切回新增模式...');
    patientData.report_no = '';
    if (recordRef.value) {
        recordRef.value.resetForm();
    }
};

const onPatientSelected = (patient: PatientListItem): void => {
    selectedCaseId.value = patient.CASE_ID;
    patientData.case_id = patient.CASE_ID;
    patientData.report_no = patient.REPORT_NO || '';
    fetchPatientData();
};
</script>

<template>
    <div class="p-2 md:p-3">
        <Fluid>
            <template v-if="!isPatientRole && !selectedCaseId">
                <div class="card border-none shadow-sm">
                    <PatientPickerPanel @select="onPatientSelected" />
                </div>
            </template>
            <template v-else>
                <PatientInfoHeader
                    theme="blue"
                    :caseId="patientData.case_id"
                    :patientId="patientData.patient_id"
                    :sex="patientData.sex"
                    :firstName="patientData.first_name"
                    :lastName="patientData.last_name"
                    :age="patientData.age"
                    :birth="patientData.birth"
                    :isLoading="!patientData.first_name && !patientData.last_name"
                />

                <div class="card border-none shadow-sm">
                    <Tabs v-model:value="activeValue">
                        <TabList>
                            <Tab v-if="!isPatientRole" value="0">
                                <i class="pi pi-file-edit mr-2"></i>{{ t('tab_record') }}
                            </Tab>
                            <Tab value="1">
                                <i class="pi pi-history mr-2"></i>{{ t('tab_history') }}
                            </Tab>
                            <Tab value="2">
                                <i class="pi pi-chart-line mr-2"></i>{{ t('tab_curve') }}
                            </Tab>
                        </TabList>

                        <TabPanels>
                            <TabPanel v-if="!isPatientRole" value="0">
                                <HealthScreeningRecord
                                    ref="recordRef"
                                    :patientSex="patientData.sex"
                                    :patientAge="patientData.age"
                                />
                                <FormSaveFooter
                                    :showCancel="!!patientData.report_no"
                                    @cancel="cancelEdit"
                                    @save="doSave"
                                />
                            </TabPanel>

                            <TabPanel value="1">
                                <HealthScreeningHistory
                                    ref="historyRef"
                                    :caseId="patientData.case_id"
                                    :isPatientRole="isPatientRole"
                                    @edit-record="handleEditRecord"
                                />
                            </TabPanel>

                            <TabPanel value="2">
                                <HealthScreeningCurve
                                    ref="curveRef"
                                    :caseId="patientData.case_id"
                                />
                            </TabPanel>
                        </TabPanels>
                    </Tabs>
                </div>
            </template>
        </Fluid>
    </div>
</template>

<style scoped>
:deep(.p-tablist-tab-list) {
    border-bottom: 2px solid #e2e8f0;
}
:deep(.p-tabpanels) {
    padding: 0;
}
:deep(.p-card-body) {
    padding: 1rem;
}

html.dark :deep(.p-tablist-tab-list),
html.dark :deep(.p-tablist) {
    background-color: var(--surface-overlay) !important;
    border-bottom-color: var(--color-border) !important;
}
</style>
