<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';

// PrimeVue 組件
import FormSectionCard from '@/components/FormSectionCard.vue';
import Accordion from 'primevue/accordion';
import AccordionContent from 'primevue/accordioncontent';
import AccordionHeader from 'primevue/accordionheader';
import AccordionPanel from 'primevue/accordionpanel';
import Button from 'primevue/button';
import DatePicker from 'primevue/datepicker';
import Fluid from 'primevue/fluid';
import Image from 'primevue/image';
import InputGroup from 'primevue/inputgroup';
import InputGroupAddon from 'primevue/inputgroupaddon';
import InputNumber from 'primevue/inputnumber';
import SelectButton from 'primevue/selectbutton';
import Textarea from 'primevue/textarea';

defineProps<{ patientSex?: string; patientAge?: number }>();

const { t } = useI18n();

const form = reactive<HomeVisitFormState>({
    RECORD_DATE: '',
    RECORD_TIME: '',
    FEELING: '1',
    SBP: null,
    DBP: null,
    FBS: null,
    PULSE: null,
    SPO2: null,
    RBS: null,
    TEMPERATURE: null,
    RESPIRATION: null,
    REMARK: '',
});

const localState = reactive({
    record_date_obj: null as Date | null,
    fbs_mmol: null as number | null,
    rbs_mmol: null as number | null,
    hasWound: false,
    dressing: '',
    wounds: Array.from({ length: 5 }, (_, i) => ({
        id: i + 1,
        l: null as number | null,
        w: null as number | null,
        d: null as number | null,
        name: '',
        preview: null as string | null,
        rawFile: null as File | null,
    })) as WoundFormEntry[],
});

// 監聽 DatePicker 的日期，自動轉換為後端要的字串格式
watch(
    () => localState.record_date_obj,
    (newDate) => {
        if (newDate) {
            const yyyy = newDate.getFullYear();
            const mm = String(newDate.getMonth() + 1).padStart(2, '0');
            const dd = String(newDate.getDate()).padStart(2, '0');
            form.RECORD_DATE = `${yyyy}-${mm}-${dd}`;

            const hh = String(newDate.getHours()).padStart(2, '0');
            const min = String(newDate.getMinutes()).padStart(2, '0');
            const ss = String(newDate.getSeconds()).padStart(2, '0');
            form.RECORD_TIME = `${hh}:${min}:${ss}`;
        } else {
            form.RECORD_DATE = '';
            form.RECORD_TIME = '';
        }
    },
    { immediate: true },
);

const feelingOptions = computed(() => [
    { label: t('well'), value: '1' },
    { label: t('unwell'), value: '2' },
]);

const woundOptions = computed(() => [
    { label: t('no'), value: false },
    { label: t('yes'), value: true },
]);

const handleGlucoseChange = (type: 'fbs' | 'rbs', unit: 'mg' | 'mmol', val: number | null) => {
    const numVal = val !== null && val !== undefined ? Number(val) : null;

    if (type === 'fbs') {
        if (numVal === null || isNaN(numVal)) {
            form.FBS = null;
            localState.fbs_mmol = null;
            return;
        }
        if (unit === 'mg') {
            form.FBS = numVal;
            localState.fbs_mmol = Number((numVal / 18).toFixed(1));
        } else {
            localState.fbs_mmol = numVal;
            form.FBS = Math.round(numVal * 18);
        }
    } else {
        if (numVal === null || isNaN(numVal)) {
            form.RBS = null;
            localState.rbs_mmol = null;
            return;
        }
        if (unit === 'mg') {
            form.RBS = numVal;
            localState.rbs_mmol = Number((numVal / 18).toFixed(1));
        } else {
            localState.rbs_mmol = numVal;
            form.RBS = Math.round(numVal * 18);
        }
    }
};

// 圖片上傳
const onFileSelect = (index: number, event: Event) => {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (file) {
        localState.wounds[index].rawFile = file;
        localState.wounds[index].name = file.name;
        const reader = new FileReader();
        reader.onload = (e: ProgressEvent<FileReader>) => {
            localState.wounds[index].preview = e.target?.result as string;
        };
        reader.readAsDataURL(file);
    }
};

const fileInputs = ref<HTMLInputElement[]>([]);

const triggerFileInput = (index: number) => {
    if (fileInputs.value[index]) {
        fileInputs.value[index].click();
    }
};

// 送出表單資料
const getFormData = () => {
    return {
        form: { ...form } as Record<string, unknown>,
        localState: {
            record_date_obj: localState.record_date_obj,
            fbs_mmol: localState.fbs_mmol,
            rbs_mmol: localState.rbs_mmol,
            hasWound: localState.hasWound,
            dressing: localState.dressing,
            wounds: localState.wounds.map((w) => ({
                id: w.id,
                l: w.l,
                w: w.w,
                d: w.d,
                name: w.name,
                preview: w.preview,
                rawFile: w.rawFile,
            })),
        },
    };
};

// 填入歷史資料
const setFormData = (data: Record<string, unknown>) => {
    form.RECORD_DATE =
        typeof data.RECORD_DATE === 'string'
            ? data.RECORD_DATE
            : typeof data.record_date === 'string'
              ? data.record_date
              : '';
    form.RECORD_TIME =
        typeof data.RECORD_TIME === 'string'
            ? data.RECORD_TIME
            : typeof data.record_time === 'string'
              ? data.record_time
              : '';
    form.FEELING =
        typeof data.FEELING === 'string'
            ? data.FEELING
            : typeof data.feeling === 'string'
              ? data.feeling
              : '1';

    form.SBP =
        typeof data.SBP === 'number' ? data.SBP : typeof data.sbp === 'number' ? data.sbp : null;
    form.DBP =
        typeof data.DBP === 'number' ? data.DBP : typeof data.dbp === 'number' ? data.dbp : null;
    form.FBS =
        typeof data.FBS === 'number' ? data.FBS : typeof data.fbs === 'number' ? data.fbs : null;
    form.RBS =
        typeof data.RBS === 'number' ? data.RBS : typeof data.rbs === 'number' ? data.rbs : null;
    form.PULSE =
        typeof data.PULSE === 'number'
            ? data.PULSE
            : typeof data.pulse === 'number'
              ? data.pulse
              : null;
    form.SPO2 =
        typeof data.SPO2 === 'number'
            ? data.SPO2
            : typeof data.spo2 === 'number'
              ? data.spo2
              : null;
    form.TEMPERATURE =
        typeof data.TEMPERATURE === 'number'
            ? data.TEMPERATURE
            : typeof data.temperature === 'number'
              ? data.temperature
              : null;
    form.RESPIRATION =
        typeof data.RESPIRATION === 'number'
            ? data.RESPIRATION
            : typeof data.respiration === 'number'
              ? data.respiration
              : null;
    form.REMARK =
        typeof data.REMARK === 'string'
            ? data.REMARK
            : typeof data.remark === 'string'
              ? data.remark
              : '';

    const safeDateStr: string = form.RECORD_DATE ? String(form.RECORD_DATE).replace(/-/g, '') : '';
    if (safeDateStr && safeDateStr.length === 8) {
        const y = parseInt(safeDateStr.substring(0, 4));
        const m = parseInt(safeDateStr.substring(4, 6)) - 1;
        const d = parseInt(safeDateStr.substring(6, 8));

        let hh = 0,
            mm = 0,
            ss = 0;
        const safeTimeStr: string = form.RECORD_TIME
            ? String(form.RECORD_TIME).replace(/:/g, '')
            : '';
        if (safeTimeStr && safeTimeStr.length >= 4) {
            hh = parseInt(safeTimeStr.substring(0, 2)) || 0;
            mm = parseInt(safeTimeStr.substring(2, 4)) || 0;
            ss = parseInt(safeTimeStr.substring(4, 6)) || 0;
        }
        localState.record_date_obj = new Date(y, m, d, hh, mm, ss);
    } else {
        localState.record_date_obj = null;
    }

    if (form.FBS) {
        localState.fbs_mmol = Number((form.FBS / 18).toFixed(1));
    } else {
        localState.fbs_mmol = null;
    }

    if (form.RBS) {
        localState.rbs_mmol = Number((form.RBS / 18).toFixed(1));
    } else {
        localState.rbs_mmol = null;
    }

    const hasWoundVal = data.WOUND !== undefined ? data.WOUND : data.wound;
    localState.hasWound = hasWoundVal === true || hasWoundVal === 'Y' || hasWoundVal === 'true';

    const dressingVal = data.DRESSING !== undefined ? data.DRESSING : data.dressing;
    localState.dressing = dressingVal === true ? 'Yes' : dressingVal ? String(dressingVal) : '';

    localState.wounds.forEach((w) => {
        w.l = null;
        w.w = null;
        w.d = null;
        w.name = '';
        w.preview = null;
        w.rawFile = null;
    });

    const woundDetails = data.WOUNDS || data.wounds;
    if (woundDetails && Array.isArray(woundDetails)) {
        woundDetails.forEach((wItem: unknown) => {
            const w = wItem as Record<string, unknown>;
            if (!w) return;

            const sortVal = w.SORT ?? w.wound_sort ?? 1;
            const sort = Number(sortVal);
            const idx = sort - 1;
            if (idx >= 0 && idx < 5) {
                const lengthVal = w.L ?? w.wound_length ?? null;
                const widthVal = w.W ?? w.wound_width ?? null;
                const depthVal = w.D ?? w.wound_depth ?? null;
                const imgVal = w.IMG ?? w.image_name ?? '';

                localState.wounds[idx].l = lengthVal !== null ? Number(lengthVal) : null;
                localState.wounds[idx].w = widthVal !== null ? Number(widthVal) : null;
                localState.wounds[idx].d = depthVal !== null ? Number(depthVal) : null;
                localState.wounds[idx].name = String(imgVal);

                if (localState.wounds[idx].name) {
                    localState.wounds[idx].preview = `/images/${localState.wounds[idx].name}`;
                }
            }
        });
    }
};

const resetForm = () => {
    form.RECORD_DATE = '';
    form.RECORD_TIME = '';
    form.FEELING = '1';
    form.SBP = null;
    form.DBP = null;
    form.FBS = null;
    form.RBS = null;
    form.PULSE = null;
    form.SPO2 = null;
    form.TEMPERATURE = null;
    form.RESPIRATION = null;
    form.REMARK = '';

    localState.record_date_obj = new Date();
    localState.fbs_mmol = null;
    localState.rbs_mmol = null;
    localState.hasWound = false;
    localState.dressing = '';
    localState.wounds.forEach((w) => {
        w.l = null;
        w.w = null;
        w.d = null;
        w.name = '';
        w.preview = null;
        w.rawFile = null;
    });
};

defineExpose({
    getFormData,
    setFormData,
    resetForm,
});

onMounted(() => {
    localState.record_date_obj = new Date();
});
</script>

<template>
    <Fluid>
        <div class="flex flex-column gap-3 md:gap-4 p-2">
            <div class="flex flex-wrap gap-3">
                <InputGroup class="w-full md:w-20rem shadow-sm">
                    <InputGroupAddon class="bg-white">
                        <i class="pi pi-calendar text-blue-500"></i>
                    </InputGroupAddon>
                    <DatePicker
                        v-model="localState.record_date_obj"
                        showTime
                        hourFormat="24"
                        fluid
                    />
                </InputGroup>
            </div>

            <FormSectionCard icon="pi pi-activity" :title="t('vital_signs')" variant="blue">
                <template #actions>
                    <Button
                        :label="t('sync_today')"
                        icon="pi pi-sync"
                        severity="info"
                        size="small"
                        variant="outlined"
                        rounded
                    />
                </template>
                <div class="grid p-fluid mt-1">
                    <div class="col-12 md:col-4 mb-3">
                        <label class="block mb-2 font-bold text-700">{{ t('feeling') }}</label>
                        <SelectButton
                            v-model="form.FEELING"
                            :options="feelingOptions"
                            optionLabel="label"
                            optionValue="value"
                        />
                    </div>

                    <div class="col-12 md:col-8 mb-3">
                        <label class="block mb-2 font-bold text-700">{{ t('bp_pulse') }}</label>
                        <div class="grid formgrid">
                            <div class="col-4">
                                <InputNumber v-model="form.SBP" :placeholder="t('sbp')" />
                            </div>
                            <div class="col-4">
                                <InputNumber v-model="form.DBP" :placeholder="t('dbp')" />
                            </div>
                            <div class="col-4">
                                <InputNumber v-model="form.PULSE" :placeholder="t('pulse')" />
                            </div>
                        </div>
                    </div>

                    <div class="col-12 md:col-6 mb-3">
                        <label class="block mb-2 font-bold text-700">{{ t('fbs') }}</label>
                        <div class="grid formgrid">
                            <div class="col-12 sm:col-6">
                                <InputGroup>
                                    <InputNumber
                                        v-model="form.FBS"
                                        @update:modelValue="
                                            (val) => handleGlucoseChange('fbs', 'mg', val)
                                        "
                                        placeholder="mg/dL"
                                    />
                                    <InputGroupAddon class="bg-gray-100">mg/dL</InputGroupAddon>
                                </InputGroup>
                            </div>
                            <div class="col-12 sm:col-6">
                                <InputGroup>
                                    <InputNumber
                                        v-model="localState.fbs_mmol"
                                        :minFractionDigits="1"
                                        @update:modelValue="
                                            (val) => handleGlucoseChange('fbs', 'mmol', val)
                                        "
                                        placeholder="mmol/L"
                                    />
                                    <InputGroupAddon class="bg-gray-100">mmol/L</InputGroupAddon>
                                </InputGroup>
                            </div>
                        </div>
                    </div>

                    <div class="col-12 md:col-6 mb-3">
                        <label class="block mb-2 font-bold text-700">{{ t('rbs') }}</label>
                        <div class="grid formgrid">
                            <div class="col-12 sm:col-6">
                                <InputGroup>
                                    <InputNumber
                                        v-model="form.RBS"
                                        @update:modelValue="
                                            (val) => handleGlucoseChange('rbs', 'mg', val)
                                        "
                                        placeholder="mg/dL"
                                    />
                                    <InputGroupAddon class="bg-gray-100">mg/dL</InputGroupAddon>
                                </InputGroup>
                            </div>
                            <div class="col-12 sm:col-6">
                                <InputGroup>
                                    <InputNumber
                                        v-model="localState.rbs_mmol"
                                        :minFractionDigits="1"
                                        @update:modelValue="
                                            (val) => handleGlucoseChange('rbs', 'mmol', val)
                                        "
                                        placeholder="mmol/L"
                                    />
                                    <InputGroupAddon class="bg-gray-100">mmol/L</InputGroupAddon>
                                </InputGroup>
                            </div>
                        </div>
                    </div>

                    <div class="col-12 md:col-4 mb-3">
                        <label class="block mb-2 font-bold text-700">{{ t('spo2') }}</label>
                        <InputGroup>
                            <InputNumber v-model="form.SPO2" placeholder="SPO2" />
                            <InputGroupAddon class="bg-gray-100">%</InputGroupAddon>
                        </InputGroup>
                    </div>

                    <div class="col-12 md:col-4 mb-3">
                        <label class="block mb-2 font-bold text-700">{{ t('temp') }}</label>
                        <InputGroup>
                            <InputNumber
                                v-model="form.TEMPERATURE"
                                :minFractionDigits="1"
                                placeholder="Temperature"
                            />
                            <InputGroupAddon class="bg-gray-100">°C</InputGroupAddon>
                        </InputGroup>
                    </div>

                    <div class="col-12 md:col-4 mb-3">
                        <label class="block mb-2 font-bold text-700">{{ t('resp') }}</label>
                        <InputGroup>
                            <InputNumber v-model="form.RESPIRATION" placeholder="Respiration" />
                            <InputGroupAddon class="bg-gray-100">breaths/min</InputGroupAddon>
                        </InputGroup>
                    </div>
                </div>
            </FormSectionCard>

            <FormSectionCard icon="pi pi-box" :title="t('wound_mgmt')" variant="teal">
                <div class="mb-4 mt-1">
                    <label class="mr-3 font-bold text-700">{{ t('wound_ask') }}</label>
                    <SelectButton
                        v-model="localState.hasWound"
                        :options="woundOptions"
                        optionLabel="label"
                        optionValue="value"
                        class="mt-2 md:mt-0 inline-block"
                    />
                </div>

                <div
                    v-if="localState.hasWound"
                    class="flex flex-column gap-3 transition-all duration-300"
                >
                    <label class="font-bold text-700">{{ t('dressing') }}</label>
                    <Textarea
                        v-model="localState.dressing"
                        rows="2"
                        autoResize
                        fluid
                        class="mb-3"
                    />

                    <Accordion :value="['0']">
                        <AccordionPanel
                            v-for="(w, index) in localState.wounds"
                            :key="w.id"
                            :value="index.toString()"
                        >
                            <AccordionHeader>
                                <div class="flex align-items-center gap-2">
                                    <i class="pi pi-tag text-teal-600"></i>
                                    <span class="font-bold">{{ t('wound_num') }}{{ w.id }}</span>
                                    <small v-if="w.l" class="text-500"
                                        >({{ w.l }} x {{ w.w }} x {{ w.d }} cm)</small
                                    >
                                </div>
                            </AccordionHeader>
                            <AccordionContent>
                                <div class="grid mt-2">
                                    <div class="col-12 md:col-6 flex flex-column gap-3 p-fluid">
                                        <InputGroup
                                            v-for="dim in ['l', 'w', 'd'] as const"
                                            :key="dim"
                                        >
                                            <InputGroupAddon
                                                class="w-3rem bg-gray-50 font-bold text-500"
                                                >{{ dim.toUpperCase() }}</InputGroupAddon
                                            >
                                            <InputNumber v-model="w[dim]" :minFractionDigits="1" />
                                            <InputGroupAddon class="bg-gray-50 text-500"
                                                >cm</InputGroupAddon
                                            >
                                        </InputGroup>

                                        <input
                                            type="file"
                                            :ref="
                                                (el) => {
                                                    if (el)
                                                        fileInputs[index] = el as HTMLInputElement;
                                                }
                                            "
                                            class="hidden"
                                            @change="onFileSelect(index, $event)"
                                            accept="image/*"
                                        />
                                        <Button
                                            :label="t('choose_photo')"
                                            icon="pi pi-camera"
                                            severity="secondary"
                                            @click="triggerFileInput(index)"
                                        />
                                    </div>

                                    <div
                                        class="col-12 md:col-6 flex justify-content-center align-items-center bg-gray-50 border-round p-3 border-1 border-300 border-dashed mt-3 md:mt-0"
                                    >
                                        <Image
                                            v-if="w.preview"
                                            :src="w.preview"
                                            alt="Wound"
                                            width="100%"
                                            preview
                                            class="max-w-15rem border-round shadow-sm"
                                        />
                                        <div
                                            v-else
                                            class="text-400 flex flex-column align-items-center gap-2"
                                        >
                                            <i class="pi pi-image text-3xl"></i>
                                            <span>{{ t('no_photo') }}</span>
                                        </div>
                                    </div>
                                </div>
                            </AccordionContent>
                        </AccordionPanel>
                    </Accordion>
                </div>
            </FormSectionCard>

            <div class="flex flex-column gap-2 mb-4">
                <label class="font-bold text-700 ml-1">
                    <i class="pi pi-pen-to-square mr-2"></i>{{ t('remark') }}
                </label>
                <Textarea v-model="form.REMARK" rows="3" fluid class="shadow-sm" />
            </div>
        </div>
    </Fluid>
</template>

<style scoped>
.hidden {
    display: none;
}
:deep(.p-card-body) {
    padding: 1.25rem;
}
:deep(.p-accordion-content) {
    padding: 1rem 0 0 0;
}
</style>
