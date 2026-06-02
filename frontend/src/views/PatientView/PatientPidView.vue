<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter } from 'vue-router';
import LocaleSwitcher from '../../components/LocaleSwitcher.vue';
import request from '../../utils/request';

import Button from 'primevue/button';
import Card from 'primevue/card';
import Column from 'primevue/column';
import DataTable from 'primevue/datatable';
import Dialog from 'primevue/dialog';
import Tag from 'primevue/tag';

const router = useRouter();
const { t } = useI18n();

const isModalOpen = ref<boolean>(false);
const sluhisDataList = ref<SluhisPatientRecord[]>([]);
const selectedRecord = ref<SluhisPatientRecord | null>(null);
const patientListData = ref<LocalPatientItem[]>([]);

const fetchPatientList = async (): Promise<void> => {
    try {
        const rawData = (await request.post('/servlet/api/doQueryPatient', {})) as Record<
            string,
            unknown
        >[];
        patientListData.value = (rawData || []).map((item) => ({
            CASE_ID: String(item.case_id || item.CASE_ID || ''),
            FIRST_NAME: String(item.first_name || item.FIRST_NAME || ''),
            LAST_NAME: String(item.last_name || item.LAST_NAME || ''),
            SEX: String(item.sex || item.SEX || ''),
            BIRTH: String(item.birth || item.BIRTH || ''),
            DISTRICT: String(item.district || item.DISTRICT || ''),
            NIC: String(item.nic || item.NIC || ''),
            PATIENT_ID: String(item.patient_id || item.PATIENT_ID || ''),
            USER_CLASS: String(item.user_class || item.USER_CLASS || ''),
        }));
    } catch (error) {
        console.error('獲取病患清單失敗:', error);
    }
};

onMounted(() => {
    fetchPatientList();
});

/**
 * 向外部 SLUHIS 系統查詢指定個案的身分記錄，並開啟關聯視窗
 */
const doEditPatientData = async (patient: LocalPatientItem): Promise<void> => {
    try {
        const rawData = (await request.post('/servlet/api/getSluhisPatientData', {
            case_id: patient.CASE_ID,
            nic: patient.NIC,
        })) as SluhisPatientRecord[];
        sluhisDataList.value = rawData || [];
    } catch (error) {
        console.error('獲取 SLUHIS 資料失敗:', error);
        sluhisDataList.value = [];
    }
    isModalOpen.value = true;
};

/**
 * 封存外部系統 PID 與本機個案之連結關係
 */
const doSave = async (): Promise<void> => {
    if (!selectedRecord.value) {
        alert(t('select_prompt'));
        return;
    }
    try {
        await request.post('/servlet/api/linkPatientPid', {
            patient_id: selectedRecord.value.PATIENT_ID,
        });
        isModalOpen.value = false;
        await fetchPatientList();
    } catch (error) {
        console.error('連結失敗:', error);
        alert(t('link_failed'));
    }
};
</script>

<template>
    <div class="p-2 md:p-4">
        <div class="flex justify-between align-items-center mb-4">
            <!-- 左上角放置返回與標題 -->
            <div class="flex align-items-center gap-3">
                <Button
                    :label="t('back')"
                    icon="pi pi-arrow-left"
                    severity="secondary"
                    size="small"
                    @click="router.back()"
                />
                <h2 class="text-xl font-bold text-blue-700 m-0">{{ t('pid_title') }}</h2>
            </div>
            <!-- 右上角放置語系切換 -->
            <div>
                <LocaleSwitcher />
            </div>
        </div>

        <Card class="border-none shadow-sm overflow-hidden">
            <template #content>
                <DataTable
                    :value="patientListData"
                    stripedRows
                    class="p-datatable-sm"
                    responsiveLayout="stack"
                >
                    <Column field="CASE_ID" header="CASE ID" class="font-bold"></Column>
                    <Column header="Name">
                        <template #body="slotProps">
                            {{ slotProps.data.LAST_NAME }} {{ slotProps.data.FIRST_NAME }}
                        </template>
                    </Column>
                    <Column :header="t('sex')">
                        <template #body="slotProps">
                            <Tag
                                :value="slotProps.data.SEX === 'M' ? t('male') : t('female')"
                                :severity="slotProps.data.SEX === 'M' ? 'info' : 'danger'"
                            />
                        </template>
                    </Column>
                    <Column field="BIRTH" header="Birth"></Column>
                    <Column field="NIC" header="NIC"></Column>
                    <Column field="PATIENT_ID" header="PID"></Column>
                    <Column class="text-right">
                        <template #body="slotProps">
                            <Button
                                :label="t('modify_btn')"
                                icon="pi pi-id-card"
                                severity="warn"
                                size="small"
                                @click="doEditPatientData(slotProps.data)"
                            />
                        </template>
                    </Column>
                </DataTable>
            </template>
        </Card>

        <Dialog
            v-model:visible="isModalOpen"
            modal
            :header="t('window_title')"
            :style="{ width: '90vw' }"
            :breakpoints="{ '960px': '95vw' }"
        >
            <DataTable
                :value="sluhisDataList"
                v-model:selection="selectedRecord"
                selectionMode="single"
                dataKey="PATIENT_ID"
                stripedRows
                scrollable
                scrollHeight="400px"
                class="p-datatable-sm"
            >
                <Column selectionMode="single" style="width: 3rem"></Column>
                <Column field="FIRST_NAME" header="First Name"></Column>
                <Column field="LAST_NAME" header="Last Name"></Column>
                <Column field="SEX_NAME" :header="t('sex')"></Column>
                <Column field="BIRTH_DATE" header="Birth"></Column>
                <Column field="VOTERS_NUMBER" header="Voters #"></Column>
                <Column field="PATIENT_ID" header="Pid"></Column>
            </DataTable>

            <template #footer>
                <Button
                    :label="t('close')"
                    icon="pi pi-times"
                    severity="secondary"
                    text
                    @click="isModalOpen = false"
                />
                <Button
                    :label="t('save_link')"
                    icon="pi pi-check"
                    severity="success"
                    @click="doSave"
                />
            </template>
        </Dialog>
    </div>
</template>

<style scoped>
:deep(.p-datatable-tbody > tr > td) {
    font-size: 0.8rem;
}
</style>
