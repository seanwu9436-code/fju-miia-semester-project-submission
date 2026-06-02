import { z } from 'zod';

export const HealthScreeningFormSchema = z.object({
    // 1. 基礎識別與審計欄位 (共用)
    DEVICE_NAME: z.string().nullable().optional(),
    CASE_ID: z.string(),
    REPORT_NO: z.string(),
    CREATE_DATE: z.string().nullable().optional(),
    CREATE_TIME: z.string().nullable().optional(),
    CREATE_USERNAME: z.string().nullable().optional(),
    MODIFY_DATE: z.string().nullable().optional(),
    MODIFY_TIME: z.string().nullable().optional(),
    MODIFY_USERNAME: z.string().nullable().optional(),

    // 2. 狀態控管
    ISDC: z.boolean().nullable().optional(),
    DC_DATE: z.string().nullable().optional(),
    DC_TIME: z.string().nullable().optional(),
    DC_USERNAME: z.string().nullable().optional(),

    // 3. 基本歷史量測識別
    RECORD_DATE: z.string().nullable().optional(),
    RECORD_TIME: z.string().nullable().optional(),
    AGE: z.number().int().nullable().optional(),

    // 4. 生活習慣/問卷評估 (PA_*)
    PA_VI: z.string().nullable().optional(),
    PA_WALK: z.string().nullable().optional(),
    PA_MI: z.string().nullable().optional(),
    RDA_FOOD_FV: z.string().nullable().optional(),
    RDA_FOOD_SD: z.string().nullable().optional(),

    // 5. 飲酒與 CAGE 評估區塊
    DRINK: z.string().nullable().optional(),
    QUIT_DRINK: z.boolean().nullable().optional(),
    SO_SHOW_DRINK: z.boolean().nullable().optional(),
    FREQUENCY_DRINK: z.number().nullable().optional(),
    HELP_QUIT_DRINK: z.boolean().nullable().optional(),
    CAGE_DRINK: z.boolean().nullable().optional(),
    CAGE_ANNOYED_DRINK: z.boolean().nullable().optional(),
    CAGE_GUILTY_DRINK: z.boolean().nullable().optional(),
    CAGE_MORNING_DRINK: z.boolean().nullable().optional(),
    CAGE_SUGGEST: z.boolean().nullable().optional(),

    // 6. 吸菸評估區塊
    SMOKE: z.boolean().nullable().optional(),
    QUIT_SMOKE: z.boolean().nullable().optional(),
    CIGAR: z.boolean().nullable().optional(),
    FREQUENCY_CIGAR: z.number().nullable().optional(),
    CIGARETTE: z.boolean().nullable().optional(),
    FREQUENCY_CIGARETTE: z.number().nullable().optional(),
    MIXED: z.boolean().nullable().optional(),
    FREQUENCY_MIXED: z.number().nullable().optional(),
    VAPES: z.boolean().nullable().optional(),
    FREQUENCY_VAPES: z.number().nullable().optional(),
    TRIED_QUIT_SMOKE: z.boolean().nullable().optional(),
    HELP_QUIT_SMOKE: z.boolean().nullable().optional(),

    // 7. 生理狀態與量測
    IP_DO_THINGS: z.string().nullable().optional(),
    FEELING: z.string().nullable().optional(),
    PHQ_SCORE: z.number().nullable().optional(),
    HEIGHT: z.number().nullable().optional(),
    WEIGHT: z.number().nullable().optional(),
    BMI: z.number().nullable().optional(),
    WAIST_CIRCUM: z.number().nullable().optional(),
    SBP: z.number().int().nullable().optional(),
    DBP: z.number().int().nullable().optional(),
    PULSE: z.number().int().nullable().optional(),
    SPO2: z.number().nullable().optional(),
    VISCERAL_FAT: z.number().nullable().optional(),
    BODY_FAT: z.number().nullable().optional(),

    // 8. 實驗室生化檢查
    RBS: z.number().nullable().optional(),
    FBS: z.number().nullable().optional(),
    CHOLESTEROL: z.number().nullable().optional(),
    CHOLESTEROL_HL: z.string().nullable().optional(),
    HBA1C: z.number().nullable().optional(),
    PROTEIN: z.number().nullable().optional(),
    REMARK: z.string().nullable().optional(),

    // 9. 慢性病史
    CV: z.boolean().nullable().optional(),
    KIDNEY: z.boolean().nullable().optional(),
    DIABETES: z.boolean().nullable().optional(),
    NO_DISEASES: z.boolean().nullable().optional(),

    // 10. 風險計算與 FINDRISC 區塊 (DM_RISK_*)
    CV_RISK_SCORE: z.number().nullable().optional(),
    DM_RISK_AGE: z.number().nullable().optional(),
    DM_RISK_FAMILY: z.string().nullable().optional(),
    DM_RISK_WAIST: z.string().nullable().optional(),
    DM_RISK_PA: z.string().nullable().optional(),
    DM_RISK_FOOD: z.string().nullable().optional(),
    DM_RISK_MED: z.string().nullable().optional(),
    DM_RISK_BG: z.string().nullable().optional(),
    DM_RISK_BMI: z.string().nullable().optional(),
    DM_RISK_SCORE: z.number().nullable().optional(),

    // 11. 轉介與追蹤區塊 (REF_*)
    REF_POLYCLINIC: z.boolean().nullable().optional(),
    REF_NURSE: z.boolean().nullable().optional(),
    REF_FNP: z.boolean().nullable().optional(),
    REF_PNP: z.boolean().nullable().optional(),
    REF_DOCTOR: z.boolean().nullable().optional(),
    REF_NUTRITIONIST: z.boolean().nullable().optional(),
    REF_PHYSICAL_ACTIVITY: z.boolean().nullable().optional(),
    REF_CDSMP: z.boolean().nullable().optional(),
    REF_PHAREC: z.boolean().nullable().optional(),
    REF_SPECIALIST: z.boolean().nullable().optional(),
    REF_INTERNIST: z.boolean().nullable().optional(),
    REF_NEPHROLOGIST: z.boolean().nullable().optional(),
    REF_OPHTHALMOLOGIST: z.boolean().nullable().optional(),
    REF_PODIATRY: z.boolean().nullable().optional(),
    FOLLOW_UP_MONTH: z.number().nullable().optional(),

    // 12. 接收與系統參數
    RECEIVE_DATE: z.string().nullable().optional(),
    RECEIVE_TIME: z.string().nullable().optional(),
    RECEIVE_CASE_ID: z.string().nullable().optional(),
    RECEIVE_REPORT_NO: z.string().nullable().optional(),
    STATUS: z.number().int().nullable().optional(),
    USER_DISTRICT_ID: z.number().int().nullable().optional(),
    USER_COMMUNITY_ID: z.number().int().nullable().optional(),
    CENTER_OUT: z.boolean().nullable().optional(),
    RECEIVE_MODIFY_DATE: z.string().nullable().optional(),
    RECEIVE_MODIFY_TIME: z.string().nullable().optional(),
});

// 導出 TypeScript 型別供前端元件使用
export type HealthScreeningForm = z.infer<typeof HealthScreeningFormSchema>;
