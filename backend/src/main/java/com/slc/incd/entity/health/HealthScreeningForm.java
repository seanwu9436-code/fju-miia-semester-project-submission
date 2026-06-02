package com.slc.incd.entity.health;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class HealthScreeningForm {
    private String DEVICE_NAME;
    private String CASE_ID;
    private String REPORT_NO;
    private LocalDate CREATE_DATE;
    private LocalTime CREATE_TIME;
    private String CREATE_USERNAME;
    private LocalDate MODIFY_DATE;
    private LocalTime MODIFY_TIME;
    private String MODIFY_USERNAME;
    private boolean ISDC;
    private LocalDate DC_DATE;
    private LocalTime DC_TIME;
    private String DC_USERNAME;
    private LocalDate RECORD_DATE;
    private LocalTime RECORD_TIME;
    private Integer AGE;
    private String PA_VI;
    private String PA_WALK;
    private String PA_MI;
    private String RDA_FOOD_FV;
    private String RDA_FOOD_SD;
    private String DRINK;
    private boolean QUIT_DRINK;
    private boolean SO_SHOW_DRINK;
    private Integer FREQUENCY_DRINK;
    private boolean HELP_QUIT_DRINK;
    private boolean CAGE_DRINK;
    private boolean CAGE_ANNOYED_DRINK;
    private boolean CAGE_GUILTY_DRINK;
    private boolean CAGE_MORNING_DRINK;
    private boolean CAGE_SUGGEST;
    private boolean SMOKE;
    private boolean QUIT_SMOKE;
    private boolean CIGAR;
    private Integer FREQUENCY_CIGAR;
    private boolean CIGARETTE;
    private Integer FREQUENCY_CIGARETTE;
    private boolean MIXED;
    private Integer FREQUENCY_MIXED;
    private boolean VAPES;
    private Integer FREQUENCY_VAPES;
    private boolean TRIED_QUIT_SMOKE;
    private boolean HELP_QUIT_SMOKE;
    private String IP_DO_THINGS;
    private String FEELING;
    private Integer PHQ_SCORE;
    private Double HEIGHT;         // 身高 (公分 cm)
    private Double WEIGHT;         // 體重 (公斤 kg)
    private Double BMI;
    private Double WAIST_CIRCUM;   // 腰圍 (公分 cm)
    private Integer SBP;
    private Integer DBP;
    private Integer PULSE;
    private Double VISCERAL_FAT;
    private Double BODY_FAT;
    private Double RBS;            // 飯後/隨機血糖 (mg/dL)
    private Double FBS;            // 空腹血糖 (mg/dL)
    private Double CHOLESTEROL;    // 總膽固醇 (mg/dL)
    private Double HBA1C;
    private Double PROTEIN;
    private String REMARK;
    private boolean CV;
    private boolean KIDNEY;
    private boolean DIABETES;
    private boolean NO_DISEASES;
    private Integer CV_RISK_SCORE;
    private Integer DM_RISK_AGE;
    private String DM_RISK_FAMILY;
    private String DM_RISK_WAIST;
    private String DM_RISK_PA;
    private String DM_RISK_FOOD;
    private String DM_RISK_MED;
    private String DM_RISK_BG;
    private String DM_RISK_BMI;
    private Integer DM_RISK_SCORE;
    private boolean REF_POLYCLINIC;
    private boolean REF_NURSE;
    private boolean REF_FNP;
    private boolean REF_PNP;
    private boolean REF_DOCTOR;
    private boolean REF_NUTRITIONIST;
    private boolean REF_PHYSICAL_ACTIVITY;
    private boolean REF_CDSMP;
    private boolean REF_PHAREC;
    private boolean REF_SPECIALIST;
    private boolean REF_INTERNIST;
    private boolean REF_NEPHROLOGIST;
    private boolean REF_OPHTHALMOLOGIST;
    private boolean REF_PODIATRY;
    private Integer FOLLOW_UP_MONTH;
    private LocalDate RECEIVE_DATE;
    private LocalTime RECEIVE_TIME;
    private String RECEIVE_CASE_ID;
    private String RECEIVE_REPORT_NO;
    private Integer STATUS;
    private Integer USER_DISTRICT_ID;
    private Integer USER_COMMUNITY_ID;
    private boolean CENTER_OUT;
    private String CHOLESTEROL_HL;
    private Double SPO2;
    private LocalDate RECEIVE_MODIFY_DATE;
    private LocalTime RECEIVE_MODIFY_TIME;

}
