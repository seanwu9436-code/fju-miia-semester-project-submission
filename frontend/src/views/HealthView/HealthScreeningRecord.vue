<script setup lang="ts">
import { useThemeStore } from '@/stores/themeStore';
import request from '@/utils/request';
import { computed, reactive, ref, watch } from 'vue';
import { useI18n } from 'vue-i18n';

import type { HealthScreeningForm } from '@/schemas/HealthScreeningForm';

import Checkbox from 'primevue/checkbox';
import DatePicker from 'primevue/datepicker';
import Divider from 'primevue/divider';
import Fluid from 'primevue/fluid';
import InputGroup from 'primevue/inputgroup';
import InputGroupAddon from 'primevue/inputgroupaddon';
import InputNumber from 'primevue/inputnumber';
import Message from 'primevue/message';
import Select from 'primevue/select';
import SelectButton from 'primevue/selectbutton';
import Textarea from 'primevue/textarea';

import FormSectionCard from '@/components/FormSectionCard.vue';

const props = defineProps<{ patientSex: string; patientAge: number }>();
const { t } = useI18n();
const isDark = computed(() => useThemeStore().isDark);
// inactive risk button 在深色模式用深灰，淺色模式用淺灰
const inactiveBg = computed<string>(() => (isDark.value ? '#3a3a3a' : '#e2e8f0'));

// 1. Reactive form matching the schema
const form = reactive<Partial<HealthScreeningForm>>({
    RECORD_DATE: '',
    RECORD_TIME: '',
    CENTER_OUT: true, // true = wellness center (1), false = outside of wellness center (2)

    // Health Behavior - Physical Activity
    PA_VI: '3', // 1: >= 3/week, 2: 1-2/week, 3: None
    PA_WALK: '3', // 1: >= 3/week, 2: 1-2/week, 3: None
    PA_MI: '3', // 1: >= 3/week, 2: 1-2/week, 3: None

    // Health Behavior - Rapid Dietary Assessment
    RDA_FOOD_FV: '5', // 1: Every day, 2: Usually, 3: Sometimes, 4: Seldom, 5: Never
    RDA_FOOD_SD: '4', // 1: Usually, 2: Sometimes, 3: Seldom, 4: Never

    // Alcohol & CAGE
    DRINK: '0', // "0": No, "1": Yes
    QUIT_DRINK: false,
    SO_SHOW_DRINK: false,
    FREQUENCY_DRINK: null, // 1 to 5
    HELP_QUIT_DRINK: false,
    CAGE_DRINK: false,
    CAGE_ANNOYED_DRINK: false,
    CAGE_GUILTY_DRINK: false,
    CAGE_MORNING_DRINK: false,
    CAGE_SUGGEST: false,

    // Smoke
    SMOKE: false,
    QUIT_SMOKE: false,
    CIGAR: false,
    FREQUENCY_CIGAR: null,
    CIGARETTE: false,
    FREQUENCY_CIGARETTE: null,
    MIXED: false,
    FREQUENCY_MIXED: null,
    VAPES: false,
    FREQUENCY_VAPES: null,
    TRIED_QUIT_SMOKE: false,
    HELP_QUIT_SMOKE: false,

    // PHQ-2
    IP_DO_THINGS: '0', // "0", "1", "2", "3"
    FEELING: '0', // "0", "1", "2", "3"
    PHQ_SCORE: 0,

    // Clinical Readings
    HEIGHT: null, // cm
    WEIGHT: null, // kg
    BMI: 0,
    WAIST_CIRCUM: null, // cm
    SBP: null,
    DBP: null,
    PULSE: null,
    VISCERAL_FAT: null,
    BODY_FAT: null,
    SPO2: null,

    // Lab Values
    FBS: null, // mg/dL
    RBS: null, // mg/dL
    CHOLESTEROL: null, // mg/dL
    CHOLESTEROL_HL: null, // "H" or "L" or null
    HBA1C: null,
    PROTEIN: null, // Double mapped to number (1 to 6)
    REMARK: '',

    // Chronic Diseases
    CV: false,
    KIDNEY: false,
    DIABETES: false,
    NO_DISEASES: false,

    // FINDRISC Selected Options
    DM_RISK_AGE: null,
    DM_RISK_FAMILY: '1', // 1: No, 2: Yes (grandparent...), 3: Yes (parent...)
    DM_RISK_WAIST: null,
    DM_RISK_PA: null,
    DM_RISK_FOOD: null,
    DM_RISK_MED: '0', // "0": No, "1": Yes
    DM_RISK_BG: null,
    DM_RISK_BMI: null,
    DM_RISK_SCORE: 0,

    // CVD Risk
    CV_RISK_SCORE: null,

    // Referrals
    REF_POLYCLINIC: false,
    REF_NURSE: false,
    REF_FNP: false,
    REF_PNP: false,
    REF_DOCTOR: false,
    REF_NUTRITIONIST: false,
    REF_PHYSICAL_ACTIVITY: false,
    REF_CDSMP: false,
    REF_PHAREC: false,
    REF_SPECIALIST: false,
    REF_INTERNIST: false,
    REF_NEPHROLOGIST: false,
    REF_OPHTHALMOLOGIST: false,
    REF_PODIATRY: false,
    FOLLOW_UP_MONTH: null,
});

// 2. Local State for Conversions
const ht_ft = ref<number | null>(null);
const ht_in = ref<number | null>(null);
const wt_lbs = ref<number | null>(null);
const waist_in = ref<number | null>(null);
const fbs_mmol = ref<number | null>(null);
const rbs_mmol = ref<number | null>(null);
const cholesterol_mmol = ref<number | null>(null);

// Date Object for Picker
const recordDateObj = ref<Date | null>(new Date());

watch(
    () => recordDateObj.value,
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

// 3. Choice Options Constants (computed to respond to locale updates)
const paOptions = computed(() => {
    return [
        { label: t('pa_opt_1'), value: '1' },
        { label: t('pa_opt_2'), value: '2' },
        { label: t('pa_opt_3'), value: '3' },
    ];
});

const rdaFoodFvOptions = computed(() => {
    return [
        { label: t('fv_opt_1'), value: '1' },
        { label: t('fv_opt_2'), value: '2' },
        { label: t('fv_opt_3'), value: '3' },
        { label: t('fv_opt_4'), value: '4' },
        { label: t('fv_opt_5'), value: '5' },
    ];
});

const rdaFoodSdOptions = computed(() => {
    return [
        { label: t('sd_opt_1'), value: '1' },
        { label: t('sd_opt_2'), value: '2' },
        { label: t('sd_opt_3'), value: '3' },
        { label: t('sd_opt_4'), value: '4' },
    ];
});

const alcoholFreqOptions = computed(() => {
    return [
        { label: t('freq_opt_1'), value: 1 },
        { label: t('freq_opt_2'), value: 2 },
        { label: t('freq_opt_3'), value: 3 },
        { label: t('freq_opt_4'), value: 4 },
        { label: t('freq_opt_5'), value: 5 },
    ];
});

const smokingFreqOptions = computed(() => {
    return [
        { label: t('freq_opt_1'), value: 1 },
        { label: t('freq_opt_2'), value: 2 },
        { label: t('freq_opt_3'), value: 3 },
        { label: t('freq_opt_4'), value: 4 },
        { label: t('freq_opt_5'), value: 5 },
    ];
});

const phqOptions = computed(() => {
    return [
        { label: t('phq_opt_0'), value: '0' },
        { label: t('phq_opt_1'), value: '1' },
        { label: t('phq_opt_2'), value: '2' },
        { label: t('phq_opt_3'), value: '3' },
    ];
});

const urineProteinOptions = computed(() => {
    return [
        { label: t('urine_protein_neg'), value: 1 },
        { label: t('urine_protein_trace'), value: 2 },
        { label: '1+', value: 3 },
        { label: '2+', value: 4 },
        { label: '3+', value: 5 },
        { label: '4+', value: 6 },
    ];
});

const followUpOptions = computed(() => {
    return Array.from({ length: 12 }, (_, i) => ({
        label: `${i + 1} ${t('months')}`,
        value: i + 1,
    }));
});

// 4. Converters
const onHeightCmInput = (val: number | null) => {
    if (val === null || val === 0) {
        ht_ft.value = null;
        ht_in.value = null;
        return;
    }
    const totalInches = val / 2.54;
    ht_ft.value = Math.floor(totalInches / 12);
    ht_in.value = Number((totalInches % 12).toFixed(1));
};

const onHeightImperialInput = () => {
    const feet = ht_ft.value || 0;
    const inches = ht_in.value || 0;
    if (feet === 0 && inches === 0) {
        form.HEIGHT = null;
        return;
    }
    form.HEIGHT = Number(((feet * 12 + inches) * 2.54).toFixed(1));
};

const onWeightKgInput = (val: number | null) => {
    if (val === null || val === 0) {
        wt_lbs.value = null;
        return;
    }
    wt_lbs.value = Number((val * 2.20462).toFixed(1));
};

const onWeightLbsInput = (val: number | null) => {
    if (val === null || val === 0) {
        form.WEIGHT = null;
        return;
    }
    form.WEIGHT = Number((val / 2.20462).toFixed(1));
};

const onWaistCmInput = (val: number | null) => {
    if (val === null || val === 0) {
        waist_in.value = null;
        return;
    }
    waist_in.value = Number((val / 2.54).toFixed(1));
};

const onWaistInInput = (val: number | null) => {
    if (val === null || val === 0) {
        form.WAIST_CIRCUM = null;
        return;
    }
    form.WAIST_CIRCUM = Number((val * 2.54).toFixed(1));
};

const onFbsMgInput = (val: number | null) => {
    if (val === null || val === 0) {
        fbs_mmol.value = null;
        return;
    }
    fbs_mmol.value = Number((val / 18).toFixed(1));
};

const onFbsMmolInput = (val: number | null) => {
    if (val === null || val === 0) {
        form.FBS = null;
        return;
    }
    form.FBS = Math.round(val * 18);
};

const onRbsMgInput = (val: number | null) => {
    if (val === null || val === 0) {
        rbs_mmol.value = null;
        return;
    }
    rbs_mmol.value = Number((val / 18).toFixed(1));
};

const onRbsMmolInput = (val: number | null) => {
    if (val === null || val === 0) {
        form.RBS = null;
        return;
    }
    form.RBS = Math.round(val * 18);
};

const onCholesterolMgInput = (val: number | null) => {
    if (val === null || val === 0) {
        cholesterol_mmol.value = null;
        return;
    }
    cholesterol_mmol.value = Number((val / 18).toFixed(1));
};

const onCholesterolMmolInput = (val: number | null) => {
    if (val === null || val === 0) {
        form.CHOLESTEROL = null;
        return;
    }
    form.CHOLESTEROL = Math.round(val * 18);
};

// 5. Watchers & Auto Calculations
// Auto BMI
watch([() => form.HEIGHT, () => form.WEIGHT], ([height, weight]) => {
    if (height && weight) {
        form.BMI = Number((weight / (height / 100) ** 2).toFixed(2));
    } else {
        form.BMI = 0;
    }
});

// Alcohol reset
watch(
    () => form.DRINK,
    (newVal) => {
        if (newVal === '0') {
            form.QUIT_DRINK = false;
            form.SO_SHOW_DRINK = false;
            form.FREQUENCY_DRINK = null;
            form.HELP_QUIT_DRINK = false;
            form.CAGE_DRINK = false;
            form.CAGE_ANNOYED_DRINK = false;
            form.CAGE_GUILTY_DRINK = false;
            form.CAGE_MORNING_DRINK = false;
            form.CAGE_SUGGEST = false;
        }
    },
);

// CAGE Suggestion & Score
const cageScore = computed(() => {
    if (form.DRINK === '0') return 0;
    let score = 0;
    if (form.CAGE_DRINK) score++;
    if (form.CAGE_ANNOYED_DRINK) score++;
    if (form.CAGE_GUILTY_DRINK) score++;
    if (form.CAGE_MORNING_DRINK) score++;
    return score;
});

watch(cageScore, (newScore) => {
    form.CAGE_SUGGEST = newScore >= 2;
});

// Tobacco reset
watch(
    () => form.SMOKE,
    (newVal) => {
        if (!newVal) {
            form.QUIT_SMOKE = false;
            form.CIGAR = false;
            form.FREQUENCY_CIGAR = null;
            form.CIGARETTE = false;
            form.FREQUENCY_CIGARETTE = null;
            form.MIXED = false;
            form.FREQUENCY_MIXED = null;
            form.VAPES = false;
            form.FREQUENCY_VAPES = null;
            form.TRIED_QUIT_SMOKE = false;
            form.HELP_QUIT_SMOKE = false;
        }
    },
);

// PHQ-2 sum
const phqScore = computed(() => {
    const q1 = Number(form.IP_DO_THINGS || 0);
    const q2 = Number(form.FEELING || 0);
    return q1 + q2;
});

watch(phqScore, (newScore) => {
    form.PHQ_SCORE = newScore;
});

// Chronic Disease Mutex
watch(
    () => form.NO_DISEASES,
    (newVal) => {
        if (newVal) {
            form.CV = false;
            form.KIDNEY = false;
            form.DIABETES = false;
        }
    },
);

watch([() => form.CV, () => form.KIDNEY, () => form.DIABETES], ([cv, kidney, diabetes]) => {
    if (cv || kidney || diabetes) {
        form.NO_DISEASES = false;
    }
});

// FINDRISC Auto-Answers & Score
const calcWaistRisk = () => {
    const waist = form.WAIST_CIRCUM;
    if (waist === null || waist === undefined || waist === 0) return null;
    const isMale = props.patientSex === 'M';
    if (isMale) {
        if (waist < 94) return '1';
        if (waist >= 94 && waist <= 102) return '2';
        return '3';
    } else {
        if (waist < 80) return '1';
        if (waist >= 80 && waist <= 88) return '2';
        return '3';
    }
};

const findriscScore = computed(() => {
    let score = 0;

    // 1. Age
    if (props.patientAge >= 45 && props.patientAge <= 54) score += 2;
    else if (props.patientAge >= 55 && props.patientAge <= 64) score += 3;
    else if (props.patientAge > 64) score += 4;

    // 2. Family
    if (form.DM_RISK_FAMILY === '2') score += 3;
    else if (form.DM_RISK_FAMILY === '3') score += 5;

    // 3. Waist
    const waist = calcWaistRisk();
    if (waist === '2') score += 3;
    else if (waist === '3') score += 4;

    // 4. Physical Activity
    const paNone = form.PA_VI === '3' && form.PA_WALK === '3' && form.PA_MI === '3';
    if (paNone) score += 2;

    // 5. Food
    if (form.RDA_FOOD_FV !== '1') score += 1;

    // 6. Meds
    if (form.DM_RISK_MED === '1') score += 2;

    // 7. BG History
    const isDiabetes = form.DIABETES;
    const rbs = form.RBS || 0;
    const fbs = form.FBS || 0;
    const hba1c = form.HBA1C || 0;
    const hasHighBg = isDiabetes || rbs >= 200 || fbs >= 100 || hba1c >= 6.0;
    if (hasHighBg) score += 5;

    // 8. BMI
    const bmi = form.BMI || 0;
    if (bmi >= 25 && bmi <= 30) score += 1;
    else if (bmi > 30) score += 3;

    return score;
});

// Dynamic CVD 10-Year Risk Score query
const isCvdCalculating = ref<boolean>(false);

const cvRiskAlert = computed(() => {
    const score = form.CV_RISK_SCORE;
    if (score === null || score === undefined) return '';
    if (score === 99) {
        return t('cvd_suggestion_high');
    }
    if (score >= 10) {
        return t('cvd_suggestion_alert');
    }
    return '';
});

const calculateCvdRisk = async () => {
    const age = props.patientAge;
    const sex = props.patientSex;
    const sbp = form.SBP;
    const smokeVal = form.SMOKE ? 'Y' : 'N';
    const isCv = form.CV || form.KIDNEY || form.DIABETES ? 'Y' : 'N';

    let cholMmol = cholesterol_mmol.value;
    if (form.CHOLESTEROL_HL === 'H') {
        cholMmol = Number((301 / 18).toFixed(1));
    } else if (form.CHOLESTEROL_HL === 'L') {
        cholMmol = Number((149 / 18).toFixed(1));
    }

    const bmiVal = form.BMI || 0;

    if (isCv === 'Y') {
        form.CV_RISK_SCORE = 99;
        return;
    }

    if (!age || !sex || !sbp || (!bmiVal && !cholMmol) || !smokeVal) {
        form.CV_RISK_SCORE = null;
        return;
    }

    try {
        isCvdCalculating.value = true;
        const response = (await request.get('/servlet/health/cvRisk', {
            params: {
                bmi: bmiVal || '',
                sbp: sbp,
                cholesterol: cholMmol || '',
                sex: sex,
                age: age,
                smoke: smokeVal,
                with_diabetes: 'N',
            },
        })) as any;

        if (response && response.cv_risk !== undefined) {
            const cvRiskVal = Number(response.cv_risk);
            form.CV_RISK_SCORE = cvRiskVal;
        }
    } catch (error) {
        console.error('Failed to calculate CVD risk:', error);
    } finally {
        isCvdCalculating.value = false;
    }
};

watch(
    [
        () => props.patientAge,
        () => props.patientSex,
        () => form.SBP,
        () => form.BMI,
        () => cholesterol_mmol.value,
        () => form.CHOLESTEROL_HL,
        () => form.SMOKE,
        () => form.CV,
        () => form.KIDNEY,
        () => form.DIABETES,
    ],
    () => {
        calculateCvdRisk();
    },
    { immediate: true },
);

// 6. Expose getters, setters, and reset
defineExpose({
    getFormData() {
        // Compile all auto-calculated FINDRISC responses for submission
        form.DM_RISK_AGE =
            props.patientAge < 45 ? 1 : props.patientAge <= 54 ? 2 : props.patientAge <= 64 ? 3 : 4;
        form.DM_RISK_WAIST = calcWaistRisk();
        form.DM_RISK_PA =
            form.PA_VI === '3' && form.PA_WALK === '3' && form.PA_MI === '3' ? '0' : '1';
        form.DM_RISK_FOOD = form.RDA_FOOD_FV === '1' ? '1' : '2';
        form.DM_RISK_BG =
            form.DIABETES ||
            (form.RBS || 0) >= 200 ||
            (form.FBS || 0) >= 100 ||
            (form.HBA1C || 0) >= 6.0
                ? '1'
                : '0';

        const b = form.BMI || 0;
        form.DM_RISK_BMI = b < 25 ? '1' : b <= 30 ? '2' : '3';
        form.DM_RISK_SCORE = findriscScore.value;

        return {
            form,
            record_date: form.RECORD_DATE,
            record_time: form.RECORD_TIME,
            findriscScore: findriscScore.value,
            cageScore: cageScore.value,
        };
    },
    setFormData(data: any) {
        console.log('Loading record into form:', data);

        // Core fields mapping
        form.RECORD_DATE = data.record_date || data.RECORD_DATE || '';
        form.RECORD_TIME = data.record_time || data.RECORD_TIME || '';

        // Location
        const isWellness =
            data.center_out === true ||
            data.center_out === 'true' ||
            data.center_out === '1' ||
            data.CENTER_OUT === true ||
            data.CENTER_OUT === '1';
        form.CENTER_OUT = isWellness;

        // Health Behaviors
        form.PA_VI = data.pa_vi || data.PA_VI || '3';
        form.PA_WALK = data.pa_walk || data.PA_WALK || '3';
        form.PA_MI = data.pa_mi || data.PA_MI || '3';
        form.RDA_FOOD_FV = data.rda_food_fv || data.RDA_FOOD_FV || '5';
        form.RDA_FOOD_SD = data.rda_food_sd || data.RDA_FOOD_SD || '4';

        // Alcohol
        form.DRINK = data.drink || data.DRINK || '0';
        form.QUIT_DRINK =
            data.quit_drink === true ||
            data.quit_drink === 'true' ||
            data.quit_drink === '1' ||
            data.QUIT_DRINK === true ||
            data.QUIT_DRINK === '1';
        form.SO_SHOW_DRINK =
            data.so_show_drink === true ||
            data.so_show_drink === 'true' ||
            data.so_show_drink === '1' ||
            data.SO_SHOW_DRINK === true ||
            data.SO_SHOW_DRINK === '1';
        form.FREQUENCY_DRINK =
            data.frequency_drink !== undefined
                ? data.frequency_drink
                : data.FREQUENCY_DRINK !== undefined
                  ? data.FREQUENCY_DRINK
                  : null;
        form.HELP_QUIT_DRINK =
            data.help_quit_drink === true ||
            data.help_quit_drink === 'true' ||
            data.help_quit_drink === '1' ||
            data.HELP_QUIT_DRINK === true ||
            data.HELP_QUIT_DRINK === '1';
        form.CAGE_DRINK =
            data.cage_drink === true ||
            data.cage_drink === 'true' ||
            data.cage_drink === '1' ||
            data.CAGE_DRINK === true ||
            data.CAGE_DRINK === '1';
        form.CAGE_ANNOYED_DRINK =
            data.cage_annoyed_drink === true ||
            data.cage_annoyed_drink === 'true' ||
            data.cage_annoyed_drink === '1' ||
            data.CAGE_ANNOYED_DRINK === true ||
            data.CAGE_ANNOYED_DRINK === '1';
        form.CAGE_GUILTY_DRINK =
            data.cage_guilty_drink === true ||
            data.cage_guilty_drink === 'true' ||
            data.cage_guilty_drink === '1' ||
            data.CAGE_GUILTY_DRINK === true ||
            data.CAGE_GUILTY_DRINK === '1';
        form.CAGE_MORNING_DRINK =
            data.cage_morning_drink === true ||
            data.cage_morning_drink === 'true' ||
            data.cage_morning_drink === '1' ||
            data.CAGE_MORNING_DRINK === true ||
            data.CAGE_MORNING_DRINK === '1';

        // Smoke
        form.SMOKE =
            data.smoke === true ||
            data.smoke === 'true' ||
            data.smoke === '1' ||
            data.SMOKE === true ||
            data.SMOKE === '1';
        form.QUIT_SMOKE =
            data.quit_smoke === true ||
            data.quit_smoke === 'true' ||
            data.quit_smoke === '1' ||
            data.QUIT_SMOKE === true ||
            data.QUIT_SMOKE === '1';
        form.CIGAR =
            data.cigar === true ||
            data.cigar === 'true' ||
            data.cigar === '1' ||
            data.CIGAR === true ||
            data.CIGAR === '1';
        form.FREQUENCY_CIGAR = data.frequency_cigar || data.FREQUENCY_CIGAR || null;
        form.CIGARETTE =
            data.cigarette === true ||
            data.cigarette === 'true' ||
            data.cigarette === '1' ||
            data.CIGARETTE === true ||
            data.CIGARETTE === '1';
        form.FREQUENCY_CIGARETTE = data.frequency_cigarette || data.FREQUENCY_CIGARETTE || null;
        form.MIXED =
            data.mixed === true ||
            data.mixed === 'true' ||
            data.mixed === '1' ||
            data.MIXED === true ||
            data.MIXED === '1';
        form.FREQUENCY_MIXED = data.frequency_mixed || data.FREQUENCY_MIXED || null;
        form.VAPES =
            data.vapes === true ||
            data.vapes === 'true' ||
            data.vapes === '1' ||
            data.VAPES === true ||
            data.VAPES === '1';
        form.FREQUENCY_VAPES = data.frequency_vapes || data.FREQUENCY_VAPES || null;
        form.TRIED_QUIT_SMOKE =
            data.tried_quit_smoke === true ||
            data.tried_quit_smoke === 'true' ||
            data.tried_quit_smoke === '1' ||
            data.TRIED_QUIT_SMOKE === true ||
            data.TRIED_QUIT_SMOKE === '1';
        form.HELP_QUIT_SMOKE =
            data.help_quit_smoke === true ||
            data.help_quit_smoke === 'true' ||
            data.help_quit_smoke === '1' ||
            data.HELP_QUIT_SMOKE === true ||
            data.HELP_QUIT_SMOKE === '1';

        // PHQ-2
        form.IP_DO_THINGS = data.ip_do_things || data.IP_DO_THINGS || '0';
        form.FEELING = data.feeling || data.FEELING || '0';
        form.PHQ_SCORE = data.phq_score || data.PHQ_SCORE || 0;

        // Clinical Measurements
        form.HEIGHT = data.height || data.HEIGHT || null;
        form.WEIGHT = data.weight || data.WEIGHT || null;
        form.BMI = data.bmi || data.BMI || 0;
        form.WAIST_CIRCUM = data.waist_circum || data.WAIST_CIRCUM || null;
        form.SBP = data.sbp || data.SBP || null;
        form.DBP = data.dbp || data.DBP || null;
        form.PULSE = data.pulse || data.PULSE || null;
        form.VISCERAL_FAT = data.visceral_fat || data.VISCERAL_FAT || null;
        form.BODY_FAT = data.body_fat || data.BODY_FAT || null;
        form.SPO2 = data.spo2 || data.SPO2 || null;

        // Labs
        form.FBS = data.fbs || data.FBS || null;
        form.RBS = data.rbs || data.RBS || null;
        form.CHOLESTEROL = data.cholesterol || data.CHOLESTEROL || null;
        form.CHOLESTEROL_HL = data.cholesterol_hl || data.CHOLESTEROL_HL || null;
        form.HBA1C = data.hba1c || data.HBA1C || null;
        form.PROTEIN = data.protein || data.PROTEIN || null;
        form.REMARK = data.remark || data.REMARK || '';

        // Diseases
        form.CV =
            data.cv === true ||
            data.cv === 'true' ||
            data.cv === '1' ||
            data.CV === true ||
            data.CV === '1';
        form.KIDNEY =
            data.kidney === true ||
            data.kidney === 'true' ||
            data.kidney === '1' ||
            data.KIDNEY === true ||
            data.KIDNEY === '1';
        form.DIABETES =
            data.diabetes === true ||
            data.diabetes === 'true' ||
            data.diabetes === '1' ||
            data.DIABETES === true ||
            data.DIABETES === '1';
        form.NO_DISEASES =
            data.no_diseases === true ||
            data.no_diseases === 'true' ||
            data.no_diseases === '1' ||
            data.NO_DISEASES === true ||
            data.NO_DISEASES === '1';

        // FINDRISC options
        form.DM_RISK_FAMILY = data.dm_risk_family || data.DM_RISK_FAMILY || '1';
        form.DM_RISK_MED = data.dm_risk_med || data.DM_RISK_MED || '0';
        form.DM_RISK_SCORE = data.dm_risk_score || data.DM_RISK_SCORE || 0;

        // Referrals
        form.REF_POLYCLINIC =
            data.ref_polyclinic === true ||
            data.ref_polyclinic === 'true' ||
            data.ref_polyclinic === '1' ||
            data.REF_POLYCLINIC === true ||
            data.REF_POLYCLINIC === '1';
        form.REF_NURSE =
            data.ref_nurse === true ||
            data.ref_nurse === 'true' ||
            data.ref_nurse === '1' ||
            data.REF_NURSE === true ||
            data.REF_NURSE === '1';
        form.REF_FNP =
            data.ref_fnp === true ||
            data.ref_fnp === 'true' ||
            data.ref_fnp === '1' ||
            data.REF_FNP === true ||
            data.REF_FNP === '1';
        form.REF_PNP =
            data.ref_pnp === true ||
            data.ref_pnp === 'true' ||
            data.ref_pnp === '1' ||
            data.REF_PNP === true ||
            data.REF_PNP === '1';
        form.REF_DOCTOR =
            data.ref_doctor === true ||
            data.ref_doctor === 'true' ||
            data.ref_doctor === '1' ||
            data.REF_DOCTOR === true ||
            data.REF_DOCTOR === '1';
        form.REF_NUTRITIONIST =
            data.ref_nutritionist === true ||
            data.ref_nutritionist === 'true' ||
            data.ref_nutritionist === '1' ||
            data.REF_NUTRITIONIST === true ||
            data.REF_NUTRITIONIST === '1';
        form.REF_PHYSICAL_ACTIVITY =
            data.ref_physical_activity === true ||
            data.ref_physical_activity === 'true' ||
            data.ref_physical_activity === '1' ||
            data.REF_PHYSICAL_ACTIVITY === true ||
            data.REF_PHYSICAL_ACTIVITY === '1';
        form.REF_CDSMP =
            data.ref_cdsmp === true ||
            data.ref_cdsmp === 'true' ||
            data.ref_cdsmp === '1' ||
            data.REF_CDSMP === true ||
            data.REF_CDSMP === '1';
        form.REF_PHAREC =
            data.ref_pharec === true ||
            data.ref_pharec === 'true' ||
            data.ref_pharec === '1' ||
            data.REF_PHAREC === true ||
            data.REF_PHAREC === '1';
        form.REF_SPECIALIST =
            data.ref_specialist === true ||
            data.ref_specialist === 'true' ||
            data.ref_specialist === '1' ||
            data.REF_SPECIALIST === true ||
            data.REF_SPECIALIST === '1';

        form.REF_INTERNIST =
            data.ref_internist === true ||
            data.ref_internist === 'true' ||
            data.ref_internist === '1' ||
            data.REF_INTERNIST === true ||
            data.REF_INTERNIST === '1';
        form.REF_NEPHROLOGIST =
            data.ref_nephrologist === true ||
            data.ref_nephrologist === 'true' ||
            data.ref_nephrologist === '1' ||
            data.REF_NEPHROLOGIST === true ||
            data.REF_NEPHROLOGIST === '1';
        form.REF_OPHTHALMOLOGIST =
            data.ref_ophthalmologist === true ||
            data.ref_ophthalmologist === 'true' ||
            data.ref_ophthalmologist === '1' ||
            data.REF_OPHTHALMOLOGIST === true ||
            data.REF_OPHTHALMOLOGIST === '1';
        form.REF_PODIATRY =
            data.ref_podiatry === true ||
            data.ref_podiatry === 'true' ||
            data.ref_podiatry === '1' ||
            data.REF_PODIATRY === true ||
            data.REF_PODIATRY === '1';

        form.FOLLOW_UP_MONTH = data.follow_up_month || data.FOLLOW_UP_MONTH || null;

        // Perform conversions to local units
        onHeightCmInput(form.HEIGHT ?? null);
        onWeightKgInput(form.WEIGHT ?? null);
        onWaistCmInput(form.WAIST_CIRCUM ?? null);
        onFbsMgInput(form.FBS ?? null);
        onRbsMgInput(form.RBS ?? null);
        onCholesterolMgInput(form.CHOLESTEROL ?? null);

        // Date Picker Object binding
        if (form.RECORD_DATE) {
            let dateStr = form.RECORD_DATE;
            if (dateStr.length === 8 && !dateStr.includes('-')) {
                dateStr = `${dateStr.substring(0, 4)}-${dateStr.substring(4, 6)}-${dateStr.substring(6, 8)}`;
            }
            let timeStr = form.RECORD_TIME || '00:00:00';
            if (timeStr.length === 6 && !timeStr.includes(':')) {
                timeStr = `${timeStr.substring(0, 2)}:${timeStr.substring(2, 4)}:${timeStr.substring(4, 6)}`;
            }
            if (timeStr.length === 5 && timeStr.includes(':')) {
                timeStr = `${timeStr}:00`;
            }
            try {
                const dateMillis = Date.parse(`${dateStr}T${timeStr}`);
                if (!isNaN(dateMillis)) {
                    recordDateObj.value = new Date(dateMillis);
                } else {
                    const spaceMillis = Date.parse(`${dateStr} ${timeStr}`);
                    if (!isNaN(spaceMillis)) {
                        recordDateObj.value = new Date(spaceMillis);
                    }
                }
            } catch (err) {
                console.error('Date parsing failed:', err);
                recordDateObj.value = new Date();
            }
        } else {
            recordDateObj.value = new Date();
        }
    },
    resetForm() {
        console.log('Resetting health screening form...');

        form.CENTER_OUT = true;
        form.PA_VI = '3';
        form.PA_WALK = '3';
        form.PA_MI = '3';
        form.RDA_FOOD_FV = '5';
        form.RDA_FOOD_SD = '4';

        form.DRINK = '0';
        form.QUIT_DRINK = false;
        form.SO_SHOW_DRINK = false;
        form.FREQUENCY_DRINK = null;
        form.HELP_QUIT_DRINK = false;
        form.CAGE_DRINK = false;
        form.CAGE_ANNOYED_DRINK = false;
        form.CAGE_GUILTY_DRINK = false;
        form.CAGE_MORNING_DRINK = false;
        form.CAGE_SUGGEST = false;

        form.SMOKE = false;
        form.QUIT_SMOKE = false;
        form.CIGAR = false;
        form.FREQUENCY_CIGAR = null;
        form.CIGARETTE = false;
        form.FREQUENCY_CIGARETTE = null;
        form.MIXED = false;
        form.FREQUENCY_MIXED = null;
        form.VAPES = false;
        form.FREQUENCY_VAPES = null;
        form.TRIED_QUIT_SMOKE = false;
        form.HELP_QUIT_SMOKE = false;

        form.IP_DO_THINGS = '0';
        form.FEELING = '0';
        form.PHQ_SCORE = 0;

        form.HEIGHT = null;
        form.WEIGHT = null;
        form.BMI = 0;
        form.WAIST_CIRCUM = null;
        form.SBP = null;
        form.DBP = null;
        form.PULSE = null;
        form.VISCERAL_FAT = null;
        form.BODY_FAT = null;
        form.SPO2 = null;

        form.FBS = null;
        form.RBS = null;
        form.CHOLESTEROL = null;
        form.CHOLESTEROL_HL = null;
        form.HBA1C = null;
        form.PROTEIN = null;
        form.REMARK = '';

        form.CV = false;
        form.KIDNEY = false;
        form.DIABETES = false;
        form.NO_DISEASES = false;

        form.DM_RISK_FAMILY = '1';
        form.DM_RISK_MED = '0';
        form.DM_RISK_SCORE = 0;
        form.CV_RISK_SCORE = null;

        form.REF_POLYCLINIC = false;
        form.REF_NURSE = false;
        form.REF_FNP = false;
        form.REF_PNP = false;
        form.REF_DOCTOR = false;
        form.REF_NUTRITIONIST = false;
        form.REF_PHYSICAL_ACTIVITY = false;
        form.REF_CDSMP = false;
        form.REF_PHAREC = false;
        form.REF_SPECIALIST = false;
        form.REF_INTERNIST = false;
        form.REF_NEPHROLOGIST = false;
        form.REF_OPHTHALMOLOGIST = false;
        form.REF_PODIATRY = false;
        form.FOLLOW_UP_MONTH = null;

        // Reset local conversion variables
        ht_ft.value = null;
        ht_in.value = null;
        wt_lbs.value = null;
        waist_in.value = null;
        fbs_mmol.value = null;
        rbs_mmol.value = null;
        cholesterol_mmol.value = null;

        recordDateObj.value = new Date();
    },
});
</script>

<template>
    <div class="p-2 md:p-4 flex flex-column gap-4">
        <Fluid>
            <!-- 頂部資訊與日期選擇器 -->
            <Card
                shadow="none"
                class="border-1 border-300 border-round-xl shadow-sm bg-gradient-to-r from-blue-50 to-indigo-50 overflow-hidden"
            >
                <template #content>
                    <div class="grid align-items-center">
                        <div class="col-12 md:col-6 flex align-items-center gap-3">
                            <InputGroup class="w-full shadow-sm bg-white border-round">
                                <InputGroupAddon class="bg-blue-100 text-blue-800 border-none">
                                    <i class="pi pi-calendar text-lg"></i>
                                </InputGroupAddon>
                                <DatePicker
                                    v-model="recordDateObj"
                                    showTime
                                    hourFormat="24"
                                    :placeholder="t('choose_record_datetime')"
                                    fluid
                                />
                            </InputGroup>
                        </div>
                        <div class="col-12 md:col-6 flex flex-column gap-2">
                            <span class="text-sm font-bold text-600 ml-1">{{
                                t('wellness_center_ask')
                            }}</span>
                            <SelectButton
                                v-model="form.CENTER_OUT"
                                :options="[
                                    { label: t('wellness_center'), value: true },
                                    { label: t('outside_wellness_center'), value: false },
                                ]"
                                optionLabel="label"
                                optionValue="value"
                                class="w-full shadow-sm bg-white"
                            />
                        </div>
                    </div>
                </template>
            </Card>

            <!-- 第一區塊 生活習慣問卷評估 -->
            <FormSectionCard icon="pi pi-compass" :title="t('lifestyle_habits')" variant="indigo">
                <div class="flex flex-column gap-4">
                    <!-- Physical Activity Subgroup -->
                    <div class="p-3 border-round bg-blue-50 border-left-3 border-blue-500">
                        <span class="text-base font-bold text-blue-900 block mb-3">
                            <i class="pi pi-bolt mr-2"></i>{{ t('physical_activity') }}
                        </span>
                        <div class="grid">
                            <div class="col-12 md:col-6 flex flex-column gap-2 mb-3">
                                <label class="text-sm font-bold text-700">{{
                                    t('pa_vigorous_ask')
                                }}</label>
                                <SelectButton
                                    v-model="form.PA_VI"
                                    :options="paOptions"
                                    optionLabel="label"
                                    optionValue="value"
                                />
                            </div>
                            <div class="col-12 md:col-6 flex flex-column gap-2 mb-3">
                                <label class="text-sm font-bold text-700">{{
                                    t('pa_walking_ask')
                                }}</label>
                                <SelectButton
                                    v-model="form.PA_WALK"
                                    :options="paOptions"
                                    optionLabel="label"
                                    optionValue="value"
                                />
                            </div>
                            <div class="col-12 flex flex-column gap-2 mb-3">
                                <label class="text-sm font-bold text-700">{{
                                    t('pa_moderate_ask')
                                }}</label>
                                <SelectButton
                                    v-model="form.PA_MI"
                                    :options="paOptions"
                                    optionLabel="label"
                                    optionValue="value"
                                />
                            </div>
                        </div>
                    </div>

                    <!-- Rapid Dietary Assessment Subgroup -->
                    <div class="p-3 border-round bg-green-50 border-left-3 border-green-500">
                        <span class="text-base font-bold text-green-900 block mb-3">
                            <i class="pi pi-apple mr-2"></i>{{ t('rda_title') }}
                        </span>
                        <div class="grid">
                            <div class="col-12 md:col-6 flex flex-column gap-2 mb-3">
                                <label class="text-sm font-bold text-700">{{
                                    t('rda_fv_ask')
                                }}</label>
                                <Select
                                    v-model="form.RDA_FOOD_FV"
                                    :options="rdaFoodFvOptions"
                                    optionLabel="label"
                                    optionValue="value"
                                    class="bg-white border-round"
                                />
                                <div
                                    class="mt-2 text-xs text-green-700 flex align-items-center gap-1"
                                >
                                    <i class="pi pi-info-circle"></i>
                                    <span>{{ t('rda_fv_tip') }}</span>
                                </div>
                            </div>
                            <div class="col-12 md:col-6 flex flex-column gap-2 mb-3">
                                <label class="text-sm font-bold text-700">{{
                                    t('rda_sd_ask')
                                }}</label>
                                <Select
                                    v-model="form.RDA_FOOD_SD"
                                    :options="rdaFoodSdOptions"
                                    optionLabel="label"
                                    optionValue="value"
                                    class="bg-white border-round"
                                />
                            </div>
                        </div>
                    </div>
                </div>
            </FormSectionCard>

            <!-- 第二區塊 飲酒與 CAGE 評估 -->
            <FormSectionCard icon="pi pi-filter-slash" :title="t('cage_title')" variant="pink">
                <div class="grid">
                    <div class="col-12 md:col-4 mb-3">
                        <label class="block font-bold text-700 mb-2">{{ t('drink_ask') }}</label>
                        <SelectButton
                            v-model="form.DRINK"
                            :options="[
                                { label: t('drink_no'), value: '0' },
                                { label: t('drink_yes'), value: '1' },
                            ]"
                            optionLabel="label"
                            optionValue="value"
                        />
                    </div>
                    <div
                        class="col-12 md:col-8 flex align-items-center gap-4 mt-3 md:mt-0"
                        v-if="form.DRINK === '1'"
                    >
                        <div class="flex align-items-center">
                            <Checkbox
                                v-model="form.QUIT_DRINK"
                                :binary="true"
                                inputId="quit_drink"
                            />
                            <label
                                for="quit_drink"
                                class="ml-2 font-semibold text-700 cursor-pointer"
                                >{{ t('quit_drink') }}</label
                            >
                        </div>
                        <div class="flex align-items-center">
                            <Checkbox
                                v-model="form.SO_SHOW_DRINK"
                                :binary="true"
                                inputId="social_drink"
                            />
                            <label
                                for="social_drink"
                                class="ml-2 font-semibold text-700 cursor-pointer"
                                >{{ t('social_drinking') }}</label
                            >
                        </div>
                    </div>
                </div>

                <!-- CAGE Details & Suggestion -->
                <div
                    v-if="form.DRINK === '1'"
                    class="bg-pink-50 p-4 border-round-lg mt-3 border-1 border-pink-100 transition-all"
                >
                    <div class="grid mb-4">
                        <div class="col-12 md:col-6 flex flex-column gap-2">
                            <label class="text-sm font-bold text-700">{{
                                t('drinking_frequency')
                            }}</label>
                            <Select
                                v-model="form.FREQUENCY_DRINK"
                                :options="alcoholFreqOptions"
                                optionLabel="label"
                                optionValue="value"
                                :placeholder="t('choose')"
                                class="bg-white border-round"
                            />
                        </div>
                        <div class="col-12 md:col-6 flex align-items-center mt-4">
                            <Checkbox
                                v-model="form.HELP_QUIT_DRINK"
                                :binary="true"
                                inputId="help_quit_drink"
                            />
                            <label
                                for="help_quit_drink"
                                class="ml-2 font-bold text-700 cursor-pointer"
                                >{{ t('help_quit_drink') }}</label
                            >
                        </div>
                    </div>

                    <Divider class="border-pink-200" />
                    <span class="text-sm font-bold text-pink-800 block mb-3"
                        ><i class="pi pi-question-circle mr-1"></i
                        >{{ t('cage_questionnaire') }}</span
                    >
                    <div class="flex flex-column gap-3">
                        <div class="flex align-items-center">
                            <Checkbox v-model="form.CAGE_DRINK" :binary="true" inputId="cage_cut" />
                            <label for="cage_cut" class="ml-2 text-sm text-700 cursor-pointer">{{
                                t('cage_cut')
                            }}</label>
                        </div>
                        <div class="flex align-items-center">
                            <Checkbox
                                v-model="form.CAGE_ANNOYED_DRINK"
                                :binary="true"
                                inputId="cage_annoyed"
                            />
                            <label
                                for="cage_annoyed"
                                class="ml-2 text-sm text-700 cursor-pointer"
                                >{{ t('cage_annoyed') }}</label
                            >
                        </div>
                        <div class="flex align-items-center">
                            <Checkbox
                                v-model="form.CAGE_GUILTY_DRINK"
                                :binary="true"
                                inputId="cage_guilty"
                            />
                            <label for="cage_guilty" class="ml-2 text-sm text-700 cursor-pointer">{{
                                t('cage_guilty')
                            }}</label>
                        </div>
                        <div class="flex align-items-center">
                            <Checkbox
                                v-model="form.CAGE_MORNING_DRINK"
                                :binary="true"
                                inputId="cage_eye"
                            />
                            <label for="cage_eye" class="ml-2 text-sm text-700 cursor-pointer">{{
                                t('cage_eye')
                            }}</label>
                        </div>
                    </div>

                    <Message v-if="cageScore >= 2" severity="warn" class="mt-4 shadow-sm">
                        <span class="font-bold"
                            >{{ t('cage_score') }} {{ cageScore }} 分。 {{ t('cage_refer') }}</span
                        >
                    </Message>
                </div>
            </FormSectionCard>

            <!-- 第三區塊 吸菸評估 -->
            <FormSectionCard icon="pi pi-info-circle" :title="t('smoke_title')" variant="orange">
                <div class="flex flex-wrap align-items-center gap-4 mb-4">
                    <div class="flex flex-column gap-2">
                        <label class="block font-bold text-700">{{ t('smoke_ask') }}</label>
                        <SelectButton
                            v-model="form.SMOKE"
                            :options="[
                                { label: t('no'), value: false },
                                { label: t('yes'), value: true },
                            ]"
                            optionLabel="label"
                            optionValue="value"
                            class="w-full md:w-15rem"
                        />
                    </div>
                    <div class="flex align-items-center mt-4">
                        <Checkbox v-model="form.QUIT_SMOKE" :binary="true" inputId="quit_smoke" />
                        <label for="quit_smoke" class="ml-2 font-bold text-700 cursor-pointer">
                            {{ t('quit_smoke') }}
                        </label>
                    </div>
                </div>

                <div
                    v-if="form.SMOKE"
                    class="bg-orange-50 p-3 md:p-4 border-round-lg border-1 border-orange-100 transition-all flex flex-column gap-4"
                >
                    <span class="text-sm font-bold text-orange-800"
                        ><i class="pi pi-question-circle mr-1"></i
                        >{{ t('smoke_detail_title') }}</span
                    >

                    <!-- Cigar -->
                    <div class="grid align-items-center">
                        <div class="col-12 md:col-3 flex align-items-center">
                            <Checkbox v-model="form.CIGAR" :binary="true" inputId="smoke_cigar" />
                            <label
                                for="smoke_cigar"
                                class="ml-2 font-bold text-700 cursor-pointer"
                                >{{ t('cigar') }}</label
                            >
                        </div>
                        <div class="col-12 md:col-9" v-if="form.CIGAR">
                            <div class="flex flex-wrap align-items-center gap-2">
                                <span class="text-sm text-600 mr-2">{{ t('smoke_freq') }}</span>
                                <SelectButton
                                    v-model="form.FREQUENCY_CIGAR"
                                    :options="smokingFreqOptions"
                                    optionLabel="label"
                                    optionValue="value"
                                    size="small"
                                />
                            </div>
                        </div>
                    </div>

                    <Divider class="my-1 border-orange-200" />

                    <!-- Cigarette -->
                    <div class="grid align-items-center">
                        <div class="col-12 md:col-3 flex align-items-center">
                            <Checkbox
                                v-model="form.CIGARETTE"
                                :binary="true"
                                inputId="smoke_cigarette"
                            />
                            <label
                                for="smoke_cigarette"
                                class="ml-2 font-bold text-700 cursor-pointer"
                                >{{ t('cigarette') }}</label
                            >
                        </div>
                        <div class="col-12 md:col-9" v-if="form.CIGARETTE">
                            <div class="flex flex-wrap align-items-center gap-2">
                                <span class="text-sm text-600 mr-2">{{ t('smoke_freq') }}</span>
                                <SelectButton
                                    v-model="form.FREQUENCY_CIGARETTE"
                                    :options="smokingFreqOptions"
                                    optionLabel="label"
                                    optionValue="value"
                                    size="small"
                                />
                            </div>
                        </div>
                    </div>

                    <Divider class="my-1 border-orange-200" />

                    <!-- Mixed -->
                    <div class="grid align-items-center">
                        <div class="col-12 md:col-3 flex align-items-center">
                            <Checkbox v-model="form.MIXED" :binary="true" inputId="smoke_mixed" />
                            <label
                                for="smoke_mixed"
                                class="ml-2 font-bold text-700 cursor-pointer"
                                >{{ t('mixed') }}</label
                            >
                        </div>
                        <div class="col-12 md:col-9" v-if="form.MIXED">
                            <div class="flex flex-wrap align-items-center gap-2">
                                <span class="text-sm text-600 mr-2">{{ t('smoke_freq') }}</span>
                                <SelectButton
                                    v-model="form.FREQUENCY_MIXED"
                                    :options="smokingFreqOptions"
                                    optionLabel="label"
                                    optionValue="value"
                                    size="small"
                                />
                            </div>
                        </div>
                    </div>

                    <Divider class="my-1 border-orange-200" />

                    <!-- Vapes -->
                    <div class="grid align-items-center">
                        <div class="col-12 md:col-3 flex align-items-center">
                            <Checkbox v-model="form.VAPES" :binary="true" inputId="smoke_vapes" />
                            <label
                                for="smoke_vapes"
                                class="ml-2 font-bold text-700 cursor-pointer"
                                >{{ t('vapes') }}</label
                            >
                        </div>
                        <div class="col-12 md:col-9" v-if="form.VAPES">
                            <div class="flex flex-wrap align-items-center gap-2">
                                <span class="text-sm text-600 mr-2">{{ t('smoke_freq') }}</span>
                                <SelectButton
                                    v-model="form.FREQUENCY_VAPES"
                                    :options="smokingFreqOptions"
                                    optionLabel="label"
                                    optionValue="value"
                                    size="small"
                                />
                            </div>
                        </div>
                    </div>

                    <Divider class="my-2 border-orange-300" />

                    <!-- Help Questions -->
                    <div class="flex flex-column md:flex-row gap-4">
                        <div class="flex flex-column gap-2 flex-1">
                            <label class="text-sm font-bold text-700">{{
                                t('tried_quit_smoke')
                            }}</label>
                            <SelectButton
                                v-model="form.TRIED_QUIT_SMOKE"
                                :options="[
                                    { label: t('no'), value: false },
                                    { label: t('yes'), value: true },
                                ]"
                                optionLabel="label"
                                optionValue="value"
                                size="small"
                            />
                        </div>
                        <div class="flex flex-column gap-2 flex-1">
                            <label class="text-sm font-bold text-700">{{
                                t('help_quit_smoke')
                            }}</label>
                            <SelectButton
                                v-model="form.HELP_QUIT_SMOKE"
                                :options="[
                                    { label: t('no'), value: false },
                                    { label: t('yes'), value: true },
                                ]"
                                optionLabel="label"
                                optionValue="value"
                                size="small"
                            />
                        </div>
                    </div>
                </div>
            </FormSectionCard>

            <!-- 第四區塊 憂鬱篩檢 PHQ-2 -->
            <FormSectionCard icon="pi pi-users" :title="t('phq_title')" variant="teal">
                <span class="text-sm font-bold text-600 block mb-3">
                    {{ t('phq_ask') }}
                </span>
                <div class="grid">
                    <div class="col-12 md:col-6 flex flex-column gap-2 mb-3">
                        <label class="text-sm font-semibold text-700">{{ t('phq_q1') }}</label>
                        <Select
                            v-model="form.IP_DO_THINGS"
                            :options="phqOptions"
                            optionLabel="label"
                            optionValue="value"
                            class="bg-white border-round shadow-sm"
                        />
                    </div>
                    <div class="col-12 md:col-6 flex flex-column gap-2 mb-3">
                        <label class="text-sm font-semibold text-700">{{ t('phq_q2') }}</label>
                        <Select
                            v-model="form.FEELING"
                            :options="phqOptions"
                            optionLabel="label"
                            optionValue="value"
                            class="bg-white border-round shadow-sm"
                        />
                    </div>
                </div>
                <div
                    class="p-3 mt-3 border-round bg-teal-50 border-left-3 border-teal-500 flex align-items-center justify-content-between"
                >
                    <span class="text-base font-bold text-teal-900"
                        >{{ t('phq_score_lbl') }} {{ form.PHQ_SCORE }}</span
                    >
                    <span v-if="(form.PHQ_SCORE ?? 0) >= 3" class="text-sm font-bold text-red-600"
                        ><i class="pi pi-info-circle mr-1"></i>{{ t('phq_referral_suggest') }}</span
                    >
                </div>
            </FormSectionCard>

            <!-- 第五區塊 生理狀態與量測 -->
            <FormSectionCard icon="pi pi-heart" :title="t('clinical_title')" variant="blue">
                <!-- height / weight / waist metric & imperial dual input -->
                <div class="p-3 border-round bg-gray-50 border-1 border-300 mb-4">
                    <span class="text-base font-bold text-800 block mb-3">{{
                        t('body_measurements')
                    }}</span>
                    <div class="grid">
                        <!-- height cm & ft/in -->
                        <div class="col-12 md:col-4 mb-3">
                            <label class="text-sm font-bold text-700 block mb-1">{{
                                t('height_cm')
                            }}</label>
                            <InputNumber
                                v-model="form.HEIGHT"
                                mode="decimal"
                                :minFractionDigits="1"
                                :maxFractionDigits="1"
                                @update:model-value="onHeightCmInput"
                            />
                            <div class="flex gap-2 mt-2">
                                <InputGroup>
                                    <InputNumber
                                        v-model="ht_ft"
                                        placeholder="ft"
                                        @update:model-value="onHeightImperialInput"
                                    />
                                    <InputGroupAddon>ft</InputGroupAddon>
                                </InputGroup>
                                <InputGroup>
                                    <InputNumber
                                        v-model="ht_in"
                                        placeholder="in"
                                        @update:model-value="onHeightImperialInput"
                                    />
                                    <InputGroupAddon>in</InputGroupAddon>
                                </InputGroup>
                            </div>
                        </div>
                        <!-- weight kg & lbs -->
                        <div class="col-12 md:col-4 mb-3">
                            <label class="text-sm font-bold text-700 block mb-1">{{
                                t('weight_kg')
                            }}</label>
                            <InputNumber
                                v-model="form.WEIGHT"
                                mode="decimal"
                                :minFractionDigits="1"
                                :maxFractionDigits="1"
                                @update:model-value="onWeightKgInput"
                            />
                            <div class="mt-2">
                                <InputGroup>
                                    <InputNumber
                                        v-model="wt_lbs"
                                        placeholder="lbs"
                                        @update:model-value="onWeightLbsInput"
                                    />
                                    <InputGroupAddon>lbs</InputGroupAddon>
                                </InputGroup>
                            </div>
                        </div>
                        <!-- waist cm & in -->
                        <div class="col-12 md:col-4 mb-3">
                            <label class="text-sm font-bold text-700 block mb-1">{{
                                t('waist_circum_cm')
                            }}</label>
                            <InputNumber
                                v-model="form.WAIST_CIRCUM"
                                mode="decimal"
                                :minFractionDigits="1"
                                :maxFractionDigits="1"
                                @update:model-value="onWaistCmInput"
                            />
                            <div class="mt-2">
                                <InputGroup>
                                    <InputNumber
                                        v-model="waist_in"
                                        placeholder="inches"
                                        @update:model-value="onWaistInInput"
                                    />
                                    <InputGroupAddon>in</InputGroupAddon>
                                </InputGroup>
                            </div>
                        </div>
                    </div>
                    <div
                        class="p-2 bg-blue-100 border-round font-bold text-blue-900 mt-2 inline-block"
                    >
                        BMI: {{ form.BMI || '-' }}
                    </div>
                </div>

                <!-- BP, Pulse, SPO2, Visceral / Body Fat -->
                <div class="grid">
                    <div class="col-12 md:col-3 mb-3">
                        <label class="text-sm font-bold text-700 block mb-1">{{
                            t('blood_pressure_unit')
                        }}</label>
                        <div class="flex gap-2">
                            <InputNumber v-model="form.SBP" :min="0" :max="300" placeholder="SBP" />
                            <span class="align-self-center">/</span>
                            <InputNumber v-model="form.DBP" :min="0" :max="200" placeholder="DBP" />
                        </div>
                    </div>
                    <div class="col-12 md:col-3 mb-3">
                        <label class="text-sm font-bold text-700 block mb-1">{{
                            t('pulse_unit')
                        }}</label>
                        <InputNumber v-model="form.PULSE" :min="0" :max="250" placeholder="Pulse" />
                    </div>
                    <div class="col-12 md:col-2 mb-3">
                        <label class="text-sm font-bold text-700 block mb-1">{{
                            t('spo2_unit')
                        }}</label>
                        <InputNumber v-model="form.SPO2" :min="0" :max="100" placeholder="SpO2" />
                    </div>
                    <div class="col-12 md:col-2 mb-3">
                        <label class="text-sm font-bold text-700 block mb-1">{{
                            t('visceral_fat_unit')
                        }}</label>
                        <InputNumber
                            v-model="form.VISCERAL_FAT"
                            mode="decimal"
                            :min="0"
                            :max="100"
                            :minFractionDigits="1"
                            :placeholder="t('visceral_fat')"
                        />
                    </div>
                    <div class="col-12 md:col-2 mb-3">
                        <label class="text-sm font-bold text-700 block mb-1">{{
                            t('body_fat_unit')
                        }}</label>
                        <InputNumber
                            v-model="form.BODY_FAT"
                            mode="decimal"
                            :min="0"
                            :max="100"
                            :minFractionDigits="1"
                            :placeholder="t('body_fat')"
                        />
                    </div>
                </div>

                <Divider />

                <!-- Blood Sugar inputs (FBS, RBS, HbA1c) -->
                <div class="p-3 border-round bg-orange-50 border-1 border-orange-200">
                    <span class="text-base font-bold text-orange-900 block mb-3"
                        ><i class="pi pi-share-alt mr-2"></i
                        >{{ t('blood_glucose_measurements') }}</span
                    >
                    <div class="grid">
                        <!-- FBS -->
                        <div class="col-12 md:col-4 mb-3">
                            <label class="text-sm font-bold text-700 block mb-1">{{
                                t('fbs_title')
                            }}</label>
                            <InputGroup>
                                <InputNumber
                                    v-model="form.FBS"
                                    mode="decimal"
                                    :minFractionDigits="1"
                                    placeholder="mg/dL"
                                    @update:model-value="onFbsMgInput"
                                />
                                <InputGroupAddon>mg/dL</InputGroupAddon>
                            </InputGroup>
                            <div class="mt-2">
                                <InputGroup>
                                    <InputNumber
                                        v-model="fbs_mmol"
                                        mode="decimal"
                                        :minFractionDigits="1"
                                        placeholder="mmol/L"
                                        @update:model-value="onFbsMmolInput"
                                    />
                                    <InputGroupAddon>mmol/L</InputGroupAddon>
                                </InputGroup>
                            </div>
                        </div>
                        <!-- RBS -->
                        <div class="col-12 md:col-4 mb-3">
                            <label class="text-sm font-bold text-700 block mb-1">{{
                                t('rbs_title')
                            }}</label>
                            <InputGroup>
                                <InputNumber
                                    v-model="form.RBS"
                                    mode="decimal"
                                    :minFractionDigits="1"
                                    placeholder="mg/dL"
                                    @update:model-value="onRbsMgInput"
                                />
                                <InputGroupAddon>mg/dL</InputGroupAddon>
                            </InputGroup>
                            <div class="mt-2">
                                <InputGroup>
                                    <InputNumber
                                        v-model="rbs_mmol"
                                        mode="decimal"
                                        :minFractionDigits="1"
                                        placeholder="mmol/L"
                                        @update:model-value="onRbsMmolInput"
                                    />
                                    <InputGroupAddon>mmol/L</InputGroupAddon>
                                </InputGroup>
                            </div>
                        </div>
                        <!-- HbA1c -->
                        <div class="col-12 md:col-4 mb-3">
                            <label class="text-sm font-bold text-700 block mb-1">{{
                                t('hba1c_unit')
                            }}</label>
                            <InputGroup>
                                <InputNumber
                                    v-model="form.HBA1C"
                                    mode="decimal"
                                    :minFractionDigits="1"
                                    :maxFractionDigits="1"
                                    placeholder="HbA1c"
                                />
                                <InputGroupAddon>%</InputGroupAddon>
                            </InputGroup>
                        </div>
                    </div>
                </div>
            </FormSectionCard>

            <!-- 第六區塊 實驗室生化檢查 -->
            <FormSectionCard icon="pi pi-filter" :title="t('lipids_title')" variant="rose">
                <div class="grid">
                    <!-- Cholesterol -->
                    <div class="col-12 md:col-5 mb-3">
                        <label class="text-sm font-bold text-700 block mb-1">{{
                            t('total_cholesterol')
                        }}</label>
                        <InputGroup>
                            <InputNumber
                                v-model="form.CHOLESTEROL"
                                mode="decimal"
                                :minFractionDigits="1"
                                placeholder="mg/dL"
                                @update:model-value="onCholesterolMgInput"
                            />
                            <InputGroupAddon>mg/dL</InputGroupAddon>
                        </InputGroup>
                        <div class="mt-2">
                            <InputGroup>
                                <InputNumber
                                    v-model="cholesterol_mmol"
                                    mode="decimal"
                                    :minFractionDigits="1"
                                    placeholder="mmol/L"
                                    @update:model-value="onCholesterolMmolInput"
                                />
                                <InputGroupAddon>mmol/L</InputGroupAddon>
                            </InputGroup>
                        </div>
                    </div>

                    <!-- Abnormal Level Selection -->
                    <div class="col-12 md:col-4 mb-3 flex flex-column gap-1">
                        <label class="text-sm font-bold text-700">{{ t('abnormal_hl') }}</label>
                        <SelectButton
                            v-model="form.CHOLESTEROL_HL"
                            :options="[
                                { label: t('high'), value: 'H' },
                                { label: t('low'), value: 'L' },
                            ]"
                            optionLabel="label"
                            optionValue="value"
                            class="w-full bg-white shadow-sm"
                        />
                    </div>

                    <!-- Dipstick urine protein -->
                    <div class="col-12 md:col-3 mb-3 flex flex-column gap-1">
                        <label class="text-sm font-bold text-700">{{
                            t('dipstick_urine_protein')
                        }}</label>
                        <Select
                            v-model="form.PROTEIN"
                            :options="urineProteinOptions"
                            optionLabel="label"
                            optionValue="value"
                            :placeholder="t('choose')"
                            class="bg-white border-round shadow-sm"
                        />
                    </div>

                    <!-- Remark -->
                    <div class="col-12 mb-3 mt-2">
                        <label class="text-sm font-bold text-700 block mb-1">{{
                            t('remark_label')
                        }}</label>
                        <Textarea
                            v-model="form.REMARK"
                            rows="3"
                            autoResize
                            :placeholder="t('enter_remarks')"
                            class="w-full bg-white border-round shadow-sm"
                        />
                    </div>
                </div>
            </FormSectionCard>

            <!-- 第七區塊 風險計算與慢性病史 -->
            <FormSectionCard icon="pi pi-calculator" :title="t('prediction_title')" variant="red">
                <!-- Diseases checklists -->
                <div class="p-3 border-round bg-gray-50 border-1 border-300 mb-4">
                    <span class="text-sm font-bold text-700 block mb-2">{{
                        t('diseases_ask')
                    }}</span>
                    <div class="flex flex-wrap gap-4 align-items-center">
                        <div class="flex align-items-center">
                            <Checkbox v-model="form.CV" :binary="true" inputId="cv_disease" />
                            <label
                                for="cv_disease"
                                class="ml-2 font-semibold text-700 cursor-pointer"
                                >{{ t('cv_disease') }}</label
                            >
                        </div>
                        <div class="flex align-items-center">
                            <Checkbox
                                v-model="form.KIDNEY"
                                :binary="true"
                                inputId="kidney_disease"
                            />
                            <label
                                for="kidney_disease"
                                class="ml-2 font-semibold text-700 cursor-pointer"
                                >{{ t('kidney_disease') }}</label
                            >
                        </div>
                        <div class="flex align-items-center">
                            <Checkbox
                                v-model="form.DIABETES"
                                :binary="true"
                                inputId="diabetes_disease"
                            />
                            <label
                                for="diabetes_disease"
                                class="ml-2 font-semibold text-700 cursor-pointer"
                                >{{ t('diabetes_label') }}</label
                            >
                        </div>
                        <div class="flex align-items-center">
                            <Checkbox
                                v-model="form.NO_DISEASES"
                                :binary="true"
                                inputId="no_diseases"
                            />
                            <label
                                for="no_diseases"
                                class="ml-2 font-semibold text-700 cursor-pointer"
                                >{{ t('no_diseases_label') }}</label
                            >
                        </div>
                    </div>
                </div>

                <!-- CVD Risk Gauge Visual -->
                <div class="grid mb-4">
                    <div class="col-12 md:col-6">
                        <div
                            class="p-4 border-round bg-gradient-to-br from-red-50 to-pink-50 border-1 border-red-200 shadow-sm relative"
                        >
                            <span class="text-base font-bold text-red-900 block mb-2">{{
                                t('cvd_risk_title')
                            }}</span>
                            <div class="flex align-items-center gap-3">
                                <div
                                    class="text-4xl font-extrabold"
                                    :style="{
                                        color:
                                            (form.CV_RISK_SCORE ?? null) === null
                                                ? '#94a3b8'
                                                : form.CV_RISK_SCORE === 99 ||
                                                    (form.CV_RISK_SCORE ?? 0) >= 30
                                                  ? '#990134'
                                                  : (form.CV_RISK_SCORE ?? 0) >= 20
                                                    ? '#CC0001'
                                                    : (form.CV_RISK_SCORE ?? 0) >= 10
                                                      ? '#FE9938'
                                                      : (form.CV_RISK_SCORE ?? 0) >= 5
                                                        ? '#b8860b'
                                                        : '#2d8a4e',
                                    }"
                                >
                                    {{
                                        (form.CV_RISK_SCORE ?? null) === null
                                            ? '-'
                                            : form.CV_RISK_SCORE === 99
                                              ? '≥ 30%'
                                              : `${form.CV_RISK_SCORE}%`
                                    }}
                                </div>
                                <div v-if="isCvdCalculating">
                                    <i class="pi pi-spin pi-spinner text-red-500 text-lg"></i>
                                </div>
                            </div>
                            <div class="flex gap-1 mt-3">
                                <!-- Colors: <5 green, 5-10 yellow, 10-20 orange, 20-30 red, >=30 dark red/purple -->
                                <div
                                    class="flex-1 text-center py-1 text-white text-xs font-bold border-round-sm"
                                    :style="{
                                        backgroundColor:
                                            (form.CV_RISK_SCORE ?? null) !== null &&
                                            (form.CV_RISK_SCORE ?? 0) < 5
                                                ? '#96CA0F'
                                                : inactiveBg,
                                    }"
                                >
                                    &lt;5%
                                </div>
                                <div
                                    class="flex-1 text-center py-1 text-white text-xs font-bold border-round-sm"
                                    :style="{
                                        backgroundColor:
                                            (form.CV_RISK_SCORE ?? null) !== null &&
                                            (form.CV_RISK_SCORE ?? 0) >= 5 &&
                                            (form.CV_RISK_SCORE ?? 0) < 10
                                                ? '#FFFC06'
                                                : inactiveBg,
                                        color:
                                            (form.CV_RISK_SCORE ?? null) !== null &&
                                            (form.CV_RISK_SCORE ?? 0) >= 5 &&
                                            (form.CV_RISK_SCORE ?? 0) < 10
                                                ? '#000000'
                                                : '#FFFFFF',
                                    }"
                                >
                                    5-10%
                                </div>
                                <div
                                    class="flex-1 text-center py-1 text-white text-xs font-bold border-round-sm"
                                    :style="{
                                        backgroundColor:
                                            (form.CV_RISK_SCORE ?? null) !== null &&
                                            (form.CV_RISK_SCORE ?? 0) >= 10 &&
                                            (form.CV_RISK_SCORE ?? 0) < 20
                                                ? '#FE9938'
                                                : inactiveBg,
                                    }"
                                >
                                    10-20%
                                </div>
                                <div
                                    class="flex-1 text-center py-1 text-white text-xs font-bold border-round-sm"
                                    :style="{
                                        backgroundColor:
                                            (form.CV_RISK_SCORE ?? null) !== null &&
                                            (form.CV_RISK_SCORE ?? 0) >= 20 &&
                                            (form.CV_RISK_SCORE ?? 0) < 30
                                                ? '#CC0001'
                                                : inactiveBg,
                                    }"
                                >
                                    20-30%
                                </div>
                                <div
                                    class="flex-1 text-center py-1 text-white text-xs font-bold border-round-sm"
                                    :style="{
                                        backgroundColor:
                                            (form.CV_RISK_SCORE ?? null) !== null &&
                                            ((form.CV_RISK_SCORE ?? 0) >= 30 ||
                                                form.CV_RISK_SCORE === 99)
                                                ? '#990134'
                                                : inactiveBg,
                                    }"
                                >
                                    &ge;30%
                                </div>
                            </div>
                            <Message
                                v-if="cvRiskAlert"
                                severity="error"
                                class="mt-3 shadow-sm border-left-3"
                            >
                                <span class="font-bold text-xs">{{ cvRiskAlert }}</span>
                            </Message>
                        </div>
                    </div>

                    <!-- FINDRISC Details -->
                    <div class="col-12 md:col-6">
                        <div
                            class="p-4 border-round bg-gradient-to-br from-indigo-50 to-blue-50 border-1 border-indigo-200 shadow-sm"
                        >
                            <span class="text-base font-bold text-indigo-900 block mb-2">{{
                                t('findrisc_title')
                            }}</span>
                            <div class="flex align-items-center gap-2 mb-2">
                                <div
                                    class="text-4xl font-extrabold"
                                    :style="{
                                        color:
                                            findriscScore < 7
                                                ? '#2d8a4e'
                                                : findriscScore < 12
                                                  ? '#b8860b'
                                                  : findriscScore < 15
                                                    ? '#e67e22'
                                                    : findriscScore < 21
                                                      ? '#CC0001'
                                                      : '#990134',
                                    }"
                                >
                                    {{ findriscScore }}
                                </div>
                                <div
                                    class="text-sm font-bold"
                                    :style="{
                                        color:
                                            findriscScore < 7
                                                ? '#2d8a4e'
                                                : findriscScore < 12
                                                  ? '#b8860b'
                                                  : findriscScore < 15
                                                    ? '#e67e22'
                                                    : findriscScore < 21
                                                      ? '#CC0001'
                                                      : '#990134',
                                    }"
                                >
                                    {{
                                        findriscScore < 7
                                            ? '(低風險)'
                                            : findriscScore < 12
                                              ? '(中風險)'
                                              : findriscScore < 15
                                                ? '(高風險)'
                                                : findriscScore < 21
                                                  ? '(極高風險)'
                                                  : '(非常高風險)'
                                    }}
                                </div>
                            </div>
                            <!-- FINDRISC color bar -->
                            <div class="flex gap-1 mb-3">
                                <div
                                    class="flex-1 text-center py-1 text-white text-xs font-bold border-round-sm"
                                    :style="{
                                        backgroundColor: findriscScore < 7 ? '#2d8a4e' : inactiveBg,
                                    }"
                                >
                                    &lt;7
                                </div>
                                <div
                                    class="flex-1 text-center py-1 text-white text-xs font-bold border-round-sm"
                                    :style="{
                                        backgroundColor:
                                            findriscScore >= 7 && findriscScore < 12
                                                ? '#b8860b'
                                                : inactiveBg,
                                    }"
                                >
                                    7-11
                                </div>
                                <div
                                    class="flex-1 text-center py-1 text-white text-xs font-bold border-round-sm"
                                    :style="{
                                        backgroundColor:
                                            findriscScore >= 12 && findriscScore < 15
                                                ? '#e67e22'
                                                : inactiveBg,
                                    }"
                                >
                                    12-14
                                </div>
                                <div
                                    class="flex-1 text-center py-1 text-white text-xs font-bold border-round-sm"
                                    :style="{
                                        backgroundColor:
                                            findriscScore >= 15 && findriscScore < 21
                                                ? '#CC0001'
                                                : inactiveBg,
                                    }"
                                >
                                    15-20
                                </div>
                                <div
                                    class="flex-1 text-center py-1 text-white text-xs font-bold border-round-sm"
                                    :style="{
                                        backgroundColor:
                                            findriscScore >= 21 ? '#990134' : inactiveBg,
                                    }"
                                >
                                    &ge;21
                                </div>
                            </div>

                            <div class="grid p-fluid mt-2 mb-2">
                                <div class="col-12 md:col-6 mb-2">
                                    <label class="text-xs font-bold text-600 block mb-1">{{
                                        t('family_diabetes_history')
                                    }}</label>
                                    <Select
                                        v-model="form.DM_RISK_FAMILY"
                                        :options="[
                                            { label: t('family_history_none'), value: '1' },
                                            { label: t('family_history_far'), value: '2' },
                                            { label: t('family_history_near'), value: '3' },
                                        ]"
                                        optionLabel="label"
                                        optionValue="value"
                                        class="bg-white border-round"
                                    />
                                </div>
                                <div class="col-12 md:col-6 mb-2">
                                    <label class="text-xs font-bold text-600 block mb-1">{{
                                        t('high_bp_meds_regularly')
                                    }}</label>
                                    <Select
                                        v-model="form.DM_RISK_MED"
                                        :options="[
                                            { label: t('no'), value: '0' },
                                            { label: t('yes'), value: '1' },
                                        ]"
                                        optionLabel="label"
                                        optionValue="value"
                                        class="bg-white border-round"
                                    />
                                </div>
                            </div>

                            <Message v-if="findriscScore >= 12" severity="warn" class="shadow-sm">
                                <span class="font-bold text-xs">{{
                                    t('findrisc_suggest_high')
                                }}</span>
                            </Message>
                            <Message v-else severity="success" class="shadow-sm">
                                <span class="font-bold text-xs">{{
                                    props.patientAge >= 40
                                        ? t('findrisc_suggest_low_1')
                                        : t('findrisc_suggest_low_3')
                                }}</span>
                            </Message>
                        </div>
                    </div>
                </div>
            </FormSectionCard>

            <!-- 第八區塊 轉介與追蹤 -->
            <FormSectionCard icon="pi pi-send" :title="t('referrals_title')" variant="green">
                <div class="grid">
                    <div class="col-12 md:col-4 mb-2 flex align-items-center">
                        <Checkbox v-model="form.REF_POLYCLINIC" :binary="true" inputId="ref_poly" />
                        <label for="ref_poly" class="ml-2 font-semibold text-700 cursor-pointer">{{
                            t('ref_polyclinic_label')
                        }}</label>
                    </div>
                    <div class="col-12 md:col-4 mb-2 flex align-items-center">
                        <Checkbox
                            v-model="form.REF_PHYSICAL_ACTIVITY"
                            :binary="true"
                            inputId="ref_pa"
                        />
                        <label for="ref_pa" class="ml-2 font-semibold text-700 cursor-pointer">{{
                            t('ref_pa_label')
                        }}</label>
                    </div>
                    <div class="col-12 md:col-4 mb-2 flex align-items-center">
                        <Checkbox v-model="form.REF_CDSMP" :binary="true" inputId="ref_cdsmp" />
                        <label for="ref_cdsmp" class="ml-2 font-semibold text-700 cursor-pointer">{{
                            t('ref_cdsmp_label')
                        }}</label>
                    </div>
                    <div class="col-12 md:col-4 mb-2 flex align-items-center">
                        <Checkbox v-model="form.REF_NURSE" :binary="true" inputId="ref_nurse" />
                        <label for="ref_nurse" class="ml-2 font-semibold text-700 cursor-pointer">{{
                            t('ref_nurse_label')
                        }}</label>
                    </div>
                    <div class="col-12 md:col-4 mb-2 flex align-items-center">
                        <Checkbox v-model="form.REF_FNP" :binary="true" inputId="ref_fnp" />
                        <label for="ref_fnp" class="ml-2 font-semibold text-700 cursor-pointer">{{
                            t('ref_fnp_label')
                        }}</label>
                    </div>
                    <div class="col-12 md:col-4 mb-2 flex align-items-center">
                        <Checkbox v-model="form.REF_PNP" :binary="true" inputId="ref_pnp" />
                        <label for="ref_pnp" class="ml-2 font-semibold text-700 cursor-pointer">{{
                            t('ref_pnp_label')
                        }}</label>
                    </div>
                    <div class="col-12 md:col-4 mb-2 flex align-items-center">
                        <Checkbox v-model="form.REF_DOCTOR" :binary="true" inputId="ref_dr" />
                        <label for="ref_dr" class="ml-2 font-semibold text-700 cursor-pointer">{{
                            t('ref_doctor_label')
                        }}</label>
                    </div>
                    <div class="col-12 md:col-4 mb-2 flex align-items-center">
                        <Checkbox
                            v-model="form.REF_NUTRITIONIST"
                            :binary="true"
                            inputId="ref_nutr"
                        />
                        <label for="ref_nutr" class="ml-2 font-semibold text-700 cursor-pointer">{{
                            t('ref_nutritionist_label')
                        }}</label>
                    </div>
                    <div class="col-12 md:col-4 mb-2 flex align-items-center">
                        <Checkbox v-model="form.REF_PHAREC" :binary="true" inputId="ref_pharec" />
                        <label
                            for="ref_pharec"
                            class="ml-2 font-semibold text-700 cursor-pointer"
                            >{{ t('ref_pharec_label') }}</label
                        >
                    </div>
                    <div class="col-12 md:col-4 mb-2 flex align-items-center">
                        <Checkbox
                            v-model="form.REF_SPECIALIST"
                            :binary="true"
                            inputId="ref_specialist"
                        />
                        <label
                            for="ref_specialist"
                            class="ml-2 font-semibold text-700 cursor-pointer"
                            >{{ t('ref_specialist_label') }}</label
                        >
                    </div>
                </div>

                <!-- Specialist Suboptions -->
                <div
                    v-if="form.REF_SPECIALIST"
                    class="bg-green-50 p-4 border-round-lg border-1 border-green-200 mt-3 transition-all flex flex-wrap gap-4"
                >
                    <div class="flex align-items-center">
                        <Checkbox
                            v-model="form.REF_INTERNIST"
                            :binary="true"
                            inputId="ref_internist"
                        />
                        <label for="ref_internist" class="ml-2 text-sm text-700 cursor-pointer">{{
                            t('ref_internist_label')
                        }}</label>
                    </div>
                    <div class="flex align-items-center">
                        <Checkbox
                            v-model="form.REF_NEPHROLOGIST"
                            :binary="true"
                            inputId="ref_nephrologist"
                        />
                        <label
                            for="ref_nephrologist"
                            class="ml-2 text-sm text-700 cursor-pointer"
                            >{{ t('ref_nephrologist_label') }}</label
                        >
                    </div>
                    <div class="flex align-items-center">
                        <Checkbox
                            v-model="form.REF_OPHTHALMOLOGIST"
                            :binary="true"
                            inputId="ref_ophthalmologist"
                        />
                        <label
                            for="ref_ophthalmologist"
                            class="ml-2 text-sm text-700 cursor-pointer"
                            >{{ t('ref_ophthalmologist_label') }}</label
                        >
                    </div>
                    <div class="flex align-items-center">
                        <Checkbox
                            v-model="form.REF_PODIATRY"
                            :binary="true"
                            inputId="ref_podiatry"
                        />
                        <label for="ref_podiatry" class="ml-2 text-sm text-700 cursor-pointer">{{
                            t('ref_podiatry_label')
                        }}</label>
                    </div>
                </div>

                <Divider />

                <!-- Follow Up -->
                <div class="grid mt-3">
                    <div class="col-12 md:col-4 flex flex-column gap-1">
                        <label class="text-sm font-bold text-700">{{ t('follow_up_month') }}</label>
                        <Select
                            v-model="form.FOLLOW_UP_MONTH"
                            :options="followUpOptions"
                            optionLabel="label"
                            optionValue="value"
                            :placeholder="t('choose')"
                            class="bg-white border-round shadow-sm"
                        />
                    </div>
                </div>
            </FormSectionCard>
        </Fluid>
    </div>
</template>

<style scoped>
:deep(.p-card-body) {
    padding: 1.5rem;
}
.bg-gradient-to-r {
    background-image: linear-gradient(to right, var(--tw-gradient-stops));
}
.bg-gradient-to-br {
    background-image: linear-gradient(to bottom right, var(--tw-gradient-stops));
}
.from-blue-50 {
    --tw-gradient-from: #eff6ff;
    --tw-gradient-to: rgb(239 246 255 / 0);
    --tw-gradient-stops: var(--tw-gradient-from), var(--tw-gradient-to);
}
.to-indigo-50 {
    --tw-gradient-to: #f5f3ff;
}
.from-red-50 {
    --tw-gradient-from: #fef2f2;
    --tw-gradient-to: rgb(254 242 242 / 0);
    --tw-gradient-stops: var(--tw-gradient-from), var(--tw-gradient-to);
}
.to-pink-50 {
    --tw-gradient-to: #fdf2f8;
}
.from-indigo-50 {
    --tw-gradient-from: #f5f3ff;
    --tw-gradient-to: rgb(245 243 255 / 0);
    --tw-gradient-stops: var(--tw-gradient-from), var(--tw-gradient-to);
}
.to-blue-50 {
    --tw-gradient-to: #eff6ff;
}

/* ── Dark Mode ── */
html.dark .from-blue-50,
html.dark .from-indigo-50 {
    --tw-gradient-from: #1e2a3a;
    --tw-gradient-to: rgb(30 42 58 / 0);
    --tw-gradient-stops: var(--tw-gradient-from), var(--tw-gradient-to);
}
html.dark .to-indigo-50,
html.dark .to-blue-50 {
    --tw-gradient-to: #1a1e30;
}
html.dark .from-red-50 {
    --tw-gradient-from: #2d1515;
    --tw-gradient-to: rgb(45 21 21 / 0);
    --tw-gradient-stops: var(--tw-gradient-from), var(--tw-gradient-to);
}
html.dark .to-pink-50 {
    --tw-gradient-to: #2d1525;
}
</style>
