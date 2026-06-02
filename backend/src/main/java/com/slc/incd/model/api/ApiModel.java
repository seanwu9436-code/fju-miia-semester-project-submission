package com.slc.incd.model.api;

import java.util.HashMap;
import java.util.Map;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.slc.incd.common.TimeUtility;
import com.slc.incd.entity.health.HealthScreeningForm;
import com.slc.incd.entity.homeVisit.HomeVisitForm;
import com.slc.incd.entity.homeVisit.HomeVisitWound;
import com.slc.incd.entity.patientBasic.PatientBasicForm;
import com.slc.incd.model.health.HealthScreeningModel;
import com.slc.incd.model.homeVisit.HomeVisitModel;
import com.slc.incd.model.patientBasic.PatientBasicModel;

@Component
public class ApiModel {

    private static final Logger log = LoggerFactory.getLogger("apilog");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HHmmss");

    @Autowired
    PatientBasicModel patientBasicModel;

    @Autowired
    HealthScreeningModel healthScreening;

    @Autowired
    HomeVisitModel homeVisitModel;

    public PatientBasicForm transFormPatientBasicData(Map dataMap, String sqlAction) {
        PatientBasicForm patientBasicForm = new PatientBasicForm();
        try {
            String nowDate = TimeUtility.createDate();
            String nowTime = TimeUtility.createTime6();
            String web_case_id = getString(dataMap, "case_id");
            Map old_dataMap = new HashMap();

            if ("I".equals(sqlAction)) {
                web_case_id = patientBasicModel.getCaseSerial();
            } else {
                old_dataMap = patientBasicModel.getPatientData(web_case_id);
                if (old_dataMap == null) old_dataMap = new HashMap();
            }

            patientBasicForm.setCASE_ID(web_case_id);

            if ("I".equals(sqlAction)) {
                patientBasicForm.setCREATE_DATE(getLocalDate(dataMap, "create_date"));
                patientBasicForm.setCREATE_TIME(getLocalTime(dataMap, "create_time"));
                patientBasicForm.setCREATE_USERNAME(getUsernameString(dataMap, "create_username"));
            }
            patientBasicForm.setMODIFY_DATE(getLocalDate(dataMap, "modify_date"));
            patientBasicForm.setMODIFY_TIME(getLocalTime(dataMap, "modify_time"));
            patientBasicForm.setMODIFY_USERNAME(getUsernameString(dataMap, "modify_username"));

            String isdc = getString(dataMap, "isdc");
            patientBasicForm.setISDC("Y".equals(isdc));

            patientBasicForm.setRECEIVE_DATE(LocalDate.parse(nowDate, DATE_FORMATTER));
            patientBasicForm.setRECEIVE_TIME(LocalTime.parse(nowTime, TIME_FORMATTER));
            patientBasicForm.setRECEIVE_MODIFY_DATE(LocalDate.parse(nowDate, DATE_FORMATTER));
            patientBasicForm.setRECEIVE_MODIFY_TIME(LocalTime.parse(nowTime, TIME_FORMATTER));

            String r_case_id = getString(dataMap, "receive_case_id");
            if (r_case_id == null && old_dataMap.get("receive_case_id") != null && !old_dataMap.get("receive_case_id").toString().isEmpty()) {
                r_case_id = web_case_id;
            }
            patientBasicForm.setRECEIVE_CASE_ID(r_case_id);

            patientBasicForm.setDC_DATE(getLocalDateFallback(dataMap, old_dataMap, "dc_date"));
            patientBasicForm.setDC_TIME(getLocalTimeFallback(dataMap, old_dataMap, "dc_time"));
            patientBasicForm.setDC_USERNAME(getUsernameStringFallback(dataMap, old_dataMap, "dc_username"));
            patientBasicForm.setNIC(getStringFallback(dataMap, old_dataMap, "nic"));
            patientBasicForm.setMPI_ID(getStringFallback(dataMap, old_dataMap, "mpi_id"));
            patientBasicForm.setPATIENT_ID(getString(dataMap, "patient_id"));
            patientBasicForm.setFIRST_NAME(getStringFallback(dataMap, old_dataMap, "first_name"));
            patientBasicForm.setLAST_NAME(getStringFallback(dataMap, old_dataMap, "last_name"));
            patientBasicForm.setALIAS(getStringFallback(dataMap, old_dataMap, "alias"));
            patientBasicForm.setSEX(getStringFallback(dataMap, old_dataMap, "sex"));
            patientBasicForm.setPHONE(getString(dataMap, "phone"));
            patientBasicForm.setPLACE_BIRTH(getStringFallback(dataMap, old_dataMap, "place_birth"));
            patientBasicForm.setBIRTH(getStringFallback(dataMap, old_dataMap, "birth"));
            patientBasicForm.setESTIMATED_AGE(getIntegerFallback(dataMap, old_dataMap, "estimated_age"));
            patientBasicForm.setPASSPORT(getStringFallback(dataMap, old_dataMap, "passport"));
            patientBasicForm.setDRIVER_LICENSE(getStringFallback(dataMap, old_dataMap, "driver_license"));
            patientBasicForm.setDOCKET(getStringFallback(dataMap, old_dataMap, "docket"));
            patientBasicForm.setEDUCATION_LEVEL(getStringFallback(dataMap, old_dataMap, "education_level"));
            patientBasicForm.setED_LEVEL_OT(getStringFallback(dataMap, old_dataMap, "ed_level_ot"));
            patientBasicForm.setCOUNTRY_ID(getIntegerFallback(dataMap, old_dataMap, "country_id"));
            patientBasicForm.setLAST_RECORD_DATE(getLocalDateFallback(dataMap, old_dataMap, "last_record_date"));
            patientBasicForm.setDISTRICT_ID(getIntegerFallback(dataMap, old_dataMap, "district_id"));
            patientBasicForm.setCOMMUNITY_ID(getIntegerFallback(dataMap, old_dataMap, "community_id"));
            patientBasicForm.setPHONE2(getString(dataMap, "phone2"));

            // Use direct values for new records (I) and fallback for updates (U)
            patientBasicForm.setUSERNAME(getString(dataMap, "username"));

            String rawPassword = getString(dataMap, "password");
            if (rawPassword != null && !rawPassword.isEmpty()) {
                patientBasicForm.setPASSWORD(com.slc.incd.common.Argon2Utility.hash(rawPassword));
            } else {
                patientBasicForm.setPASSWORD(getStringFallback(dataMap, old_dataMap, "password"));
            }

            patientBasicForm.setCITY(getString(dataMap, "city"));
            patientBasicForm.setDISTRICT(getString(dataMap, "district"));
        } catch (Exception dbe) {
            log.info("ApiModel-transFormPatientBasicData: dbe:" + dbe);
            dbe.printStackTrace();
        }
        return patientBasicForm;
    }

    public HealthScreeningForm transFormHealthScreeningData(Map dataMap, String deviceName, String sqlAction) {
        HealthScreeningForm healthScreeningForm = new HealthScreeningForm();
        try {
            String web_case_id = getString(dataMap, "case_id");
            String web_report_no = getString(dataMap, "report_no");

            if ("I".equals(sqlAction)) {
                web_report_no = healthScreening.getReportNoSerial();
            }
            healthScreeningForm.setCASE_ID(web_case_id);
            healthScreeningForm.setREPORT_NO(web_report_no);

            if ("I".equals(sqlAction)) {
                healthScreeningForm.setCREATE_DATE(getLocalDate(dataMap, "create_date"));
                healthScreeningForm.setCREATE_TIME(getLocalTime(dataMap, "create_time"));
                healthScreeningForm.setCREATE_USERNAME(getUsernameString(dataMap, "create_username"));
            }
            healthScreeningForm.setMODIFY_DATE(getLocalDate(dataMap, "modify_date"));
            healthScreeningForm.setMODIFY_TIME(getLocalTime(dataMap, "modify_time"));
            healthScreeningForm.setMODIFY_USERNAME(getUsernameString(dataMap, "modify_username"));

            healthScreeningForm.setDEVICE_NAME(getString(dataMap, "device_name"));
            healthScreeningForm.setISDC(getBoolean(dataMap, "isdc"));
            healthScreeningForm.setDC_DATE(getLocalDate(dataMap, "dc_date"));
            healthScreeningForm.setDC_TIME(getLocalTime(dataMap, "dc_time"));
            healthScreeningForm.setDC_USERNAME(getUsernameString(dataMap, "dc_username"));
            healthScreeningForm.setRECORD_DATE(getLocalDate(dataMap, "record_date"));
            healthScreeningForm.setRECORD_TIME(getLocalTime(dataMap, "record_time"));
            healthScreeningForm.setAGE(getInteger(dataMap, "age"));
            healthScreeningForm.setPA_VI(getString(dataMap, "pa_vi"));
            healthScreeningForm.setPA_WALK(getString(dataMap, "pa_walk"));
            healthScreeningForm.setPA_MI(getString(dataMap, "pa_mi"));
            healthScreeningForm.setRDA_FOOD_FV(getString(dataMap, "rda_food_fv"));
            healthScreeningForm.setRDA_FOOD_SD(getString(dataMap, "rda_food_sd"));
            healthScreeningForm.setDRINK(getString(dataMap, "drink"));
            healthScreeningForm.setQUIT_DRINK(getBoolean(dataMap, "quit_drink"));
            healthScreeningForm.setSO_SHOW_DRINK(getBoolean(dataMap, "so_show_drink"));
            healthScreeningForm.setFREQUENCY_DRINK(getInteger(dataMap, "frequency_drink"));
            healthScreeningForm.setHELP_QUIT_DRINK(getBoolean(dataMap, "help_quit_drink"));
            healthScreeningForm.setCAGE_DRINK(getBoolean(dataMap, "cage_drink"));
            healthScreeningForm.setCAGE_ANNOYED_DRINK(getBoolean(dataMap, "cage_annoyed_drink"));
            healthScreeningForm.setCAGE_GUILTY_DRINK(getBoolean(dataMap, "cage_guilty_drink"));
            healthScreeningForm.setCAGE_MORNING_DRINK(getBoolean(dataMap, "cage_morning_drink"));
            healthScreeningForm.setCAGE_SUGGEST(getBoolean(dataMap, "cage_suggest"));
            healthScreeningForm.setSMOKE(getBoolean(dataMap, "smoke"));
            healthScreeningForm.setQUIT_SMOKE(getBoolean(dataMap, "quit_smoke"));
            healthScreeningForm.setCIGAR(getBoolean(dataMap, "cigar"));
            healthScreeningForm.setFREQUENCY_CIGAR(getInteger(dataMap, "frequency_cigar"));
            healthScreeningForm.setCIGARETTE(getBoolean(dataMap, "cigarette"));
            healthScreeningForm.setFREQUENCY_CIGARETTE(getInteger(dataMap, "frequency_cigarette"));
            healthScreeningForm.setMIXED(getBoolean(dataMap, "mixed"));
            healthScreeningForm.setFREQUENCY_MIXED(getInteger(dataMap, "frequency_mixed"));
            healthScreeningForm.setVAPES(getBoolean(dataMap, "vapes"));
            healthScreeningForm.setFREQUENCY_VAPES(getInteger(dataMap, "frequency_vapes"));
            healthScreeningForm.setTRIED_QUIT_SMOKE(getBoolean(dataMap, "tried_quit_smoke"));
            healthScreeningForm.setHELP_QUIT_SMOKE(getBoolean(dataMap, "help_quit_smoke"));
            healthScreeningForm.setIP_DO_THINGS(getString(dataMap, "ip_do_things"));
            healthScreeningForm.setFEELING(getString(dataMap, "feeling"));
            healthScreeningForm.setPHQ_SCORE(getInteger(dataMap, "phq_score"));
            healthScreeningForm.setHEIGHT(getDouble(dataMap, "height"));
            healthScreeningForm.setWEIGHT(getDouble(dataMap, "weight"));
            healthScreeningForm.setBMI(getDouble(dataMap, "bmi"));
            healthScreeningForm.setWAIST_CIRCUM(getDouble(dataMap, "waist_circum"));
            healthScreeningForm.setSBP(getInteger(dataMap, "sbp"));
            healthScreeningForm.setDBP(getInteger(dataMap, "dbp"));
            healthScreeningForm.setPULSE(getInteger(dataMap, "pulse"));
            healthScreeningForm.setVISCERAL_FAT(getDouble(dataMap, "visceral_fat"));
            healthScreeningForm.setBODY_FAT(getDouble(dataMap, "body_fat"));
            healthScreeningForm.setRBS(getDouble(dataMap, "rbs"));
            healthScreeningForm.setFBS(getDouble(dataMap, "fbs"));
            healthScreeningForm.setCHOLESTEROL(getDouble(dataMap, "cholesterol"));
            healthScreeningForm.setHBA1C(getDouble(dataMap, "hba1c"));
            healthScreeningForm.setPROTEIN(getDouble(dataMap, "protein"));
            healthScreeningForm.setREMARK(getString(dataMap, "remark"));
            healthScreeningForm.setCV(getBoolean(dataMap, "cv"));
            healthScreeningForm.setKIDNEY(getBoolean(dataMap, "kidney"));
            healthScreeningForm.setDIABETES(getBoolean(dataMap, "diabetes"));
            healthScreeningForm.setNO_DISEASES(getBoolean(dataMap, "no_diseases"));
            healthScreeningForm.setCV_RISK_SCORE(getInteger(dataMap, "cv_risk_score"));
            healthScreeningForm.setDM_RISK_AGE(getInteger(dataMap, "dm_risk_age"));
            healthScreeningForm.setDM_RISK_FAMILY(getString(dataMap, "dm_risk_family"));
            healthScreeningForm.setDM_RISK_WAIST(getString(dataMap, "dm_risk_waist"));
            healthScreeningForm.setDM_RISK_PA(getString(dataMap, "dm_risk_pa"));
            healthScreeningForm.setDM_RISK_FOOD(getString(dataMap, "dm_risk_food"));
            healthScreeningForm.setDM_RISK_MED(getString(dataMap, "dm_risk_med"));
            healthScreeningForm.setDM_RISK_BG(getString(dataMap, "dm_risk_bg"));
            healthScreeningForm.setDM_RISK_BMI(getString(dataMap, "dm_risk_bmi"));
            healthScreeningForm.setDM_RISK_SCORE(getInteger(dataMap, "dm_risk_score"));
            healthScreeningForm.setREF_POLYCLINIC(getBoolean(dataMap, "ref_polyclinic"));
            healthScreeningForm.setREF_NURSE(getBoolean(dataMap, "ref_nurse"));
            healthScreeningForm.setREF_FNP(getBoolean(dataMap, "ref_fnp"));
            healthScreeningForm.setREF_PNP(getBoolean(dataMap, "ref_pnp"));
            healthScreeningForm.setREF_DOCTOR(getBoolean(dataMap, "ref_doctor"));
            healthScreeningForm.setREF_NUTRITIONIST(getBoolean(dataMap, "ref_nutritionist"));
            healthScreeningForm.setREF_PHYSICAL_ACTIVITY(getBoolean(dataMap, "ref_physical_activity"));
            healthScreeningForm.setREF_CDSMP(getBoolean(dataMap, "ref_cdsmp"));
            healthScreeningForm.setREF_PHAREC(getBoolean(dataMap, "ref_pharec"));
            healthScreeningForm.setREF_SPECIALIST(getBoolean(dataMap, "ref_specialist"));
            healthScreeningForm.setREF_INTERNIST(getBoolean(dataMap, "ref_internist"));
            healthScreeningForm.setREF_NEPHROLOGIST(getBoolean(dataMap, "ref_nephrologist"));
            healthScreeningForm.setREF_OPHTHALMOLOGIST(getBoolean(dataMap, "ref_ophthalmologist"));
            healthScreeningForm.setREF_PODIATRY(getBoolean(dataMap, "ref_podiatry"));
            healthScreeningForm.setFOLLOW_UP_MONTH(getInteger(dataMap, "follow_up_month"));
            healthScreeningForm.setRECEIVE_DATE(getLocalDate(dataMap, "receive_date"));
            healthScreeningForm.setRECEIVE_TIME(getLocalTime(dataMap, "receive_time"));
            healthScreeningForm.setRECEIVE_CASE_ID(getString(dataMap, "receive_case_id"));
            healthScreeningForm.setRECEIVE_REPORT_NO(getString(dataMap, "receive_report_no"));
            healthScreeningForm.setSTATUS(getInteger(dataMap, "status"));
            healthScreeningForm.setUSER_DISTRICT_ID(getInteger(dataMap, "user_district_id"));
            healthScreeningForm.setUSER_COMMUNITY_ID(getInteger(dataMap, "user_community_id"));
            healthScreeningForm.setCENTER_OUT(getBoolean(dataMap, "center_out"));
            healthScreeningForm.setCHOLESTEROL_HL(getString(dataMap, "cholesterol_hl"));
            healthScreeningForm.setSPO2(getDouble(dataMap, "spo2"));
            healthScreeningForm.setRECEIVE_MODIFY_DATE(getLocalDate(dataMap, "receive_modify_date"));
            healthScreeningForm.setRECEIVE_MODIFY_TIME(getLocalTime(dataMap, "receive_modify_time"));


        } catch (Exception dbe) {
            log.error("ApiModel-transFormHealthScreeningData: dbe:" + dbe);
            dbe.printStackTrace();
        }
        return healthScreeningForm;
    }

    public HomeVisitForm transFormHomeVisitData(Map dataMap, String sqlAction) {
        HomeVisitForm homeVisitForm = new HomeVisitForm();
        try {
            String web_case_id = getString(dataMap, "case_id");
            String web_report_no = getString(dataMap, "report_no");

            if ("I".equals(sqlAction)) {
                web_report_no = homeVisitModel.getReportNoSerial();
            }
            homeVisitForm.setCASE_ID(web_case_id);
            homeVisitForm.setREPORT_NO(web_report_no);

            if ("I".equals(sqlAction)) {
                homeVisitForm.setCREATE_DATE(getLocalDate(dataMap, "create_date"));
                homeVisitForm.setCREATE_TIME(getLocalTime(dataMap, "create_time"));
                homeVisitForm.setCREATE_USERNAME(getUsernameString(dataMap, "create_username"));
            }
            homeVisitForm.setMODIFY_DATE(getLocalDate(dataMap, "modify_date"));
            homeVisitForm.setMODIFY_TIME(getLocalTime(dataMap, "modify_time"));
            homeVisitForm.setMODIFY_USERNAME(getUsernameString(dataMap, "modify_username"));

            homeVisitForm.setISDC(getBoolean(dataMap, "isdc"));
            homeVisitForm.setDC_DATE(getLocalDate(dataMap, "dc_date"));
            homeVisitForm.setDC_TIME(getLocalTime(dataMap, "dc_time"));
            homeVisitForm.setDC_USERNAME(getUsernameString(dataMap, "dc_username"));
            homeVisitForm.setRECORD_DATE(getLocalDate(dataMap, "record_date"));
            homeVisitForm.setRECORD_TIME(getLocalTime(dataMap, "record_time"));
            homeVisitForm.setAGE(getInteger(dataMap, "age"));
            homeVisitForm.setFEELING(getString(dataMap, "feeling"));
            homeVisitForm.setSBP(getInteger(dataMap, "sbp"));
            homeVisitForm.setDBP(getInteger(dataMap, "dbp"));
            homeVisitForm.setRBS(getDouble(dataMap, "rbs"));
            homeVisitForm.setFBS(getDouble(dataMap, "fbs"));
            homeVisitForm.setSPO2(getDouble(dataMap, "spo2"));
            homeVisitForm.setTEMPERATURE(getDouble(dataMap, "temperature"));
            homeVisitForm.setPULSE(getInteger(dataMap, "pulse"));
            homeVisitForm.setRESPIRATION(getInteger(dataMap, "respiration"));
            homeVisitForm.setMEDICAL_CONDITION(getBoolean(dataMap, "medical_condition"));
            homeVisitForm.setMEDICAL_OTHER_MENTAL(getBoolean(dataMap, "medical_other_mental"));
            homeVisitForm.setMEDICAL_OTHER_KIDNEY(getBoolean(dataMap, "medical_other_kidney"));
            homeVisitForm.setMEDICAL_OTHER_HEART(getBoolean(dataMap, "medical_other_heart"));
            homeVisitForm.setMEDICAL_OTHER_COPD(getBoolean(dataMap, "medical_other_copd"));
            homeVisitForm.setMEDICATION(getBoolean(dataMap, "medication"));
            homeVisitForm.setMEDICATION_YES(getBoolean(dataMap, "medication_yes"));
            homeVisitForm.setMEDICATION_YES_FREQ(getInteger(dataMap, "medication_yes_freq"));
            homeVisitForm.setEXERCISE(getBoolean(dataMap, "exercise"));
            homeVisitForm.setEXERCISE_FREQ(getInteger(dataMap, "exercise_freq"));
            homeVisitForm.setRDA_FOOD_FV(getString(dataMap, "rda_food_fv"));
            homeVisitForm.setRDA_FOOD_SD(getString(dataMap, "rda_food_sd"));
            homeVisitForm.setDRINK(getBoolean(dataMap, "drink"));
            homeVisitForm.setDRINK_QUIT(getBoolean(dataMap, "drink_quit"));
            homeVisitForm.setDRINK_SOCIAL(getBoolean(dataMap, "drink_social"));
            homeVisitForm.setDRINK_FREQ(getInteger(dataMap, "drink_freq"));
            homeVisitForm.setDRINK_HELP_QUIT(getBoolean(dataMap, "drink_help_quit"));
            homeVisitForm.setWOUND(getBoolean(dataMap, "wound"));
            homeVisitForm.setDRESSING(getBoolean(dataMap, "dressing"));
            homeVisitForm.setFOOTCARE_ASSESSMENT(getBoolean(dataMap, "footcare_assessment"));
            homeVisitForm.setFOOTCARE_EDUCATION(getBoolean(dataMap, "footcare_education"));
            homeVisitForm.setFOOTCARE_REFER(getBoolean(dataMap, "footcare_refer"));
            homeVisitForm.setEDUCATION_MEDICATION(getBoolean(dataMap, "education_medication"));
            homeVisitForm.setEDUCATION_EXERCISE(getBoolean(dataMap, "education_exercise"));
            homeVisitForm.setEDUCATION_NUTRITION(getBoolean(dataMap, "education_nutrition"));
            homeVisitForm.setEDUCATION_DEMONSTRATION(getBoolean(dataMap, "education_demonstration"));
            homeVisitForm.setREFERRAL(getBoolean(dataMap, "referral"));
            homeVisitForm.setREFERRAL_DATE(getLocalDate(dataMap, "referral_date"));
            homeVisitForm.setREMARK(getString(dataMap, "remark"));
            homeVisitForm.setRECEIVE_DATE(getLocalDate(dataMap, "receive_date"));
            homeVisitForm.setRECEIVE_TIME(getLocalTime(dataMap, "receive_time"));
            homeVisitForm.setRECEIVE_MODIFY_DATE(getLocalDate(dataMap, "receive_modify_date"));
            homeVisitForm.setRECEIVE_MODIFY_TIME(getLocalTime(dataMap, "receive_modify_time"));
            homeVisitForm.setRECEIVE_CASE_ID(getString(dataMap, "receive_case_id"));
            homeVisitForm.setRECEIVE_REPORT_NO(getString(dataMap, "receive_report_no"));
            homeVisitForm.setSTATUS(getInteger(dataMap, "status"));
            homeVisitForm.setUSER_DISTRICT_ID(getInteger(dataMap, "user_district_id"));
            homeVisitForm.setUSER_COMMUNITY_ID(getInteger(dataMap, "user_community_id"));
            homeVisitForm.setDEVICE_NAME(getString(dataMap, "device_name"));


        } catch (Exception dbe) {
            log.error("ApiModel-transFormHomeVisitData: dbe:" + dbe);
        }
        return homeVisitForm;
    }

    public HomeVisitWound transFormHomeVisitWound(Map<String, Object> woundMap, Map<String, Object> returnMap) {
        HomeVisitWound homeVisitWound = new HomeVisitWound();
        try {
            homeVisitWound.setCASE_ID(getString(returnMap, "case_id"));
            homeVisitWound.setREPORT_NO(getString(returnMap, "report_no"));
            homeVisitWound.setSQL_ACTION(getString(woundMap, "SQL_ACTION"));
            homeVisitWound.setWOUND_SORT(getInteger(woundMap, "WOUND_SORT"));
            homeVisitWound.setWOUND_LENGTH(getDouble(woundMap, "WOUND_LENGTH"));
            homeVisitWound.setWOUND_WIDTH(getDouble(woundMap, "WOUND_WIDTH"));
            homeVisitWound.setWOUND_DEPTH(getDouble(woundMap, "WOUND_DEPTH"));
            if ("Y".equals(getString(woundMap, "UPLOAD"))) {
                homeVisitWound.setIMAGE_NAME(getString(woundMap, "IMAGE_NAME"));
            }
        } catch (Exception dbe) {
            log.error("ApiModel-transFormHomeVisitWound: dbe:" + dbe);
        }
        return homeVisitWound;
    }

    // --- Helper Methods for Strong Types ---

    private String getString(Map dataMap, String key) {
        Object val = dataMap.get(key);
        if (val == null) val = dataMap.get(key.toUpperCase());
        if (val == null || val.toString().trim().isEmpty()) return null;
        return val.toString().trim();
    }

    private Integer getInteger(Map dataMap, String key) {
        String str = getString(dataMap, key);
        if (str == null) return null;
        try {
            return Integer.valueOf(str);
        } catch (Exception e) {
            try {
                return (int) Math.round(Double.parseDouble(str));
            } catch (Exception ex) {
                return null;
            }
        }
    }

    private Double getDouble(Map dataMap, String key) {
        String str = getString(dataMap, key);
        if (str == null) return null;
        try { return Double.valueOf(str); } catch (Exception e) { return null; }
    }

    private boolean getBoolean(Map dataMap, String key) {
        String str = getString(dataMap, key);
        return "Y".equalsIgnoreCase(str) || "true".equalsIgnoreCase(str);
    }

    private LocalDate getLocalDate(Map dataMap, String key) {
        String str = getString(dataMap, key);
        if (str == null || str.length() != 8) return null;
        try { return LocalDate.parse(str, DATE_FORMATTER); } catch (Exception e) { return null; }
    }

    private LocalTime getLocalTime(Map dataMap, String key) {
        String str = getString(dataMap, key);
        if (str == null || str.length() != 6) return null;
        try { return LocalTime.parse(str, TIME_FORMATTER); } catch (Exception e) { return null; }
    }

    // --- Fallback Helpers for PatientBasic ---
    private String getStringFallback(Map dataMap, Map oldMap, String key) {
        Object oldVal = oldMap.get(key);
        if (oldVal == null) oldVal = oldMap.get(key.toUpperCase());
        if (oldVal != null && !oldVal.toString().trim().isEmpty()) return oldVal.toString().trim();
        return getString(dataMap, key);
    }

    private Integer getIntegerFallback(Map dataMap, Map oldMap, String key) {
        String oldVal = getStringFallback(oldMap, oldMap, key); // Check if oldMap has it
        if (oldVal != null && oldMap.get(key) != null) {
            try { return Integer.valueOf(oldVal); } catch (Exception e) {}
        }
        return getInteger(dataMap, key);
    }

    private LocalDate getLocalDateFallback(Map dataMap, Map oldMap, String key) {
        String oldVal = getStringFallback(oldMap, oldMap, key);
        if (oldVal != null && oldMap.get(key) != null && oldVal.length() == 8) {
            try { return LocalDate.parse(oldVal, DATE_FORMATTER); } catch (Exception e) {}
        }
        return getLocalDate(dataMap, key);
    }

    private LocalTime getLocalTimeFallback(Map dataMap, Map oldMap, String key) {
        String oldVal = getStringFallback(oldMap, oldMap, key);
        if (oldVal != null && oldMap.get(key) != null && oldVal.length() == 6) {
            try { return LocalTime.parse(oldVal, TIME_FORMATTER); } catch (Exception e) {}
        }
        return getLocalTime(dataMap, key);
    }
    private String getUsernameString(Map dataMap, String key) {
        return getString(dataMap, key);
    }

    private String getUsernameStringFallback(Map dataMap, Map oldMap, String key) {
        return getStringFallback(dataMap, oldMap, key);
    }
}
