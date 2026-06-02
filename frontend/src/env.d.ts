declare module '*.vue' {
    import type { DefineComponent } from 'vue';
    const component: DefineComponent<Record<string, unknown>, Record<string, unknown>, unknown>;
    export default component;
}

// 驗證與登入
interface LanguageOption {
    label: string;
    value: string;
}

interface LoginResponse {
    status: string;
    token: string;
    username: string;
    role_id?: string;
    first_name?: string;
    last_name?: string;
    case_id?: string;
    message?: string;
}

// 病患資料
interface PatientListItem {
    CASE_ID: string;
    FIRST_NAME: string;
    LAST_NAME: string;
    SEX: string;
    BIRTH: string;
    NIC: string;
    CITY: string;
    DISTRICT: string;
    COMMUNITY_NAME: string;
    REPORT_NO: string;
}

interface SearchCriteriaState {
    S_REGISTERED_DATE: Date | null;
    S_CASE_ID: string;
    S_NIC: string;
    S_FIRST_NAME: string;
    S_LAST_NAME: string;
    S_CITY: string;
    S_DISTRICT: string;
}

interface RawPatientItem {
    case_id?: string;
    first_name?: string;
    last_name?: string;
    sex?: string;
    birth?: string;
    nic?: string;
    city?: string;
    district?: string;
    community_name?: string;
    report_no?: string;
}

interface PatientRegistrationForm {
    CASE_ID: string;
    PATIENT_ID: string;
    FIRST_NAME: string;
    LAST_NAME: string;
    BIRTH: Date | null;
    ESTIMATED_AGE: string;
    SEX: string;
    EDUCATION_LEVEL: string;
    USERNAME?: string;
    PASSWORD?: string;
    CITY?: string;
    DISTRICT?: string;
}

interface GenderOption {
    l: string;
    v: string;
}

interface LocalPatientItem {
    CASE_ID: string;
    FIRST_NAME: string;
    LAST_NAME: string;
    SEX: string;
    BIRTH: string;
    DISTRICT: string;
    NIC: string;
    PATIENT_ID: string;
    USER_CLASS: string;
}

interface SluhisPatientRecord {
    PATIENT_ID: string;
    BIRTH_DATE: string;
    VOTERS_NUMBER: string;
    SSI_NUMBER: string;
    DRIVER_LICENSE_NUMBER: string;
    PASSPORT_NUMBER: string;
    FIRST_NAME: string;
    LAST_NAME: string;
    SEX_NAME: string;
    PHONE1: string;
}

// 健康篩檢與居家探視共用病患基本資料
interface PatientProfile {
    case_id: string;
    patient_id: string;
    sex: 'M' | 'F' | '';
    first_name: string;
    last_name: string;
    birth: string;
    age: number;
    phone: string;
    report_no: string;
}

interface PatientDataProfile {
    CASE_ID: string;
    PATIENT_ID: string;
    SEX: 'M' | 'F' | '';
    FIRST_NAME: string;
    LAST_NAME: string;
    BIRTH: string;
    PHONE: string;
    AGE: number;
    REPORT_NO: string;
}

// 居家探視
interface HomeVisitFormState {
    RECORD_DATE: string;
    RECORD_TIME: string;
    FEELING: string;
    SBP: number | null;
    DBP: number | null;
    FBS: number | null;
    PULSE: number | null;
    SPO2: number | null;
    RBS: number | null;
    TEMPERATURE: number | null;
    RESPIRATION: number | null;
    REMARK: string;
}

/** 居家訪視表單傷口輸入項（含 File 預覽） */
interface WoundFormEntry {
    id: number;
    l: number | null;
    w: number | null;
    d: number | null;
    name: string;
    preview: string | null;
    rawFile: File | null;
}

/** 居家訪視歷史傷口記錄（API 回傳展示用） */
interface WoundRecord {
    SORT: number;
    IMG: string;
    L: number;
    W: number;
    D: number;
}

interface WoundHistoryRecord {
    RECORD_AT: string;
    WOUNDS: WoundRecord[];
}

// 統計報表
interface ReportCategoryItem {
    NO: string;
    NAME: string;
}

interface ReportCriteriaFilter {
    REPORT_CLASS: string;
    HEALTH_REGION: string;
    START_DATE: Date | null;
    END_DATE: Date | null;
}

interface ReportRecordData {
    CASE_ID: string;
    PATIENT_NAME: string;
    rawRecord: Record<string, unknown>;
}

interface StatDataPoint {
    TITLE_ZH: string;
    TITLE_EN: string;
    CONFORM: number | null;
    TOTAL: number | null;
}

interface DashboardCategoryItem {
    NO: string;
    NAME_EN: string;
    NAME_ZH: string;
}

interface FilterCriteriaState {
    CITY: string;
    DISTRICT: string;
    START_DATE: Date | null;
    END_DATE: Date | null;
    CATEGORIES: string[];
}

// 系統與使用者管理
interface UserListItem {
    USERNAME: string;
    FIRST_NAME: string;
    MIDDLE_NAME: string;
    SURNAME: string;
    JOB_NAME: string;
    FACILITY_NAME: string;
}

interface UserEditForm {
    USERNAME: string;
    PASSWORD_RAW: string;
    FIRST_NAME: string;
    MIDDLE_NAME: string;
    SURNAME: string;
    JOB_ID: string;
    FACILITY_ID: string;
    ROLE: string;
    INACTIVATE: 'N' | 'Y';
    CHANGE_PWD: boolean;
    SQL_ACTION: 'I' | 'U';
}
