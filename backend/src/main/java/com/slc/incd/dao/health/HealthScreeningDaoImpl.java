package com.slc.incd.dao.health;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Component;

import com.slc.incd.entity.health.HealthScreeningForm;

@Component
public class HealthScreeningDaoImpl implements HealthScreeningDao {

    private static final Logger log = LoggerFactory.getLogger("ptlog");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public List getAllData(String case_id, String order_by) {
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append(
                    " select * from incd.incdthealthscreeningtbl where case_id=? and isdc=false and status in (10,11) ");
            if ("1".equals(order_by)) {
                sql.append("order by record_date desc ");
            } else {
                sql.append("order by record_date ");
            }
            jdbc_result = jdbcTemplate.queryForList(sql.toString(), case_id);
        } catch (Exception e) {
            log.info("HealthScreeningDaoImpl-getAllData:" + e.toString());
        }
        return jdbc_result;
    }

    @Override
    public List pidGetAllData(String patient_id) {
        List jdbc_result = new ArrayList();
        StringBuffer sql = new StringBuffer();
        try {
            sql.append("select ");
            sql.append("A.patient_id,A.first_name,A.last_name,A.sex,A.birth ");
            sql.append(",B.case_id,B.report_no,B.record_date,B.record_time,B.age ");
            sql.append(",B.pa_vi,B.pa_walk,B.pa_mi,B.rda_food_fv,B.rda_food_sd,B.drink,B.quit_drink ");
            sql.append(",B.so_show_drink,B.frequency_drink,B.help_quit_drink,B.cage_drink,B.cage_annoyed_drink ");
            sql.append(",B.cage_guilty_drink,B.cage_morning_drink,B.cage_suggest,B.smoke,B.quit_smoke,B.cigar ");
            sql.append(",B.frequency_cigar,B.cigarette,B.frequency_cigarette ");
            sql.append(",B.mixed,B.frequency_mixed,B.vapes,B.frequency_vapes,B.tried_quit_smoke,B.help_quit_smoke ");
            sql.append(",B.ip_do_things,B.feeling,B.phq_score,B.height,B.weight,B.bmi ");
            sql.append(",B.waist_circum,B.sbp,B.dbp,B.pulse,B.visceral_fat,B.body_fat,B.rbs ");
            sql.append(",B.fbs,B.cholesterol,B.hba1c,B.protein,B.remark,B.cv,B.kidney ");
            sql.append(",B.diabetes,B.no_diseases,B.cv_risk_score,B.dm_risk_age,B.dm_risk_family,B.dm_risk_waist ");
            sql.append(",B.dm_risk_pa,B.dm_risk_food,B.dm_risk_med,B.dm_risk_bg,B.dm_risk_bmi,B.dm_risk_score ");
            sql.append(",B.ref_polyclinic,B.ref_nurse,B.ref_fnp,B.ref_pnp,B.ref_doctor,B.ref_nutritionist ");
            sql.append(",B.ref_physical_activity,B.ref_cdsmp,B.ref_pharec,B.ref_specialist,B.ref_internist ");
            sql.append(",B.ref_nephrologist,B.ref_ophthalmologist,B.ref_podiatry,B.follow_up_month ");
            sql.append(",B.user_district_id,B.user_community_id,B.center_out,B.cholesterol_hl,B.spo2 ");
            sql.append("from incd.incdbpatientbasictbl a,incd.incdthealthscreeningtbl b ");
            sql.append("where a.patient_id=? and a.isdc=false and a.case_id = b.case_id ");
            sql.append("and b.status in (10,11) and b.isdc=false  ");
            sql.append("order by record_date desc,record_date desc ");

            jdbc_result = jdbcTemplate.queryForList(sql.toString(), patient_id);
        } catch (Exception e) {
            log.info("HealthScreeningDaoImpl-pidGetAllData:" + e.toString());
        }
        return jdbc_result;
    }

    @Override
    public String getReportNoSerial() {
        String report_no_serial = null;
        StringBuffer sql = new StringBuffer();

        sql.append("SELECT nextval('incd.report_no_serial')");
        try {
            report_no_serial = jdbcTemplate.queryForObject(sql.toString(), String.class);
        } catch (Exception e) {
            log.info("HealthScreeningDaoImpl-getReportNoSerial:" + e.toString());
        }
        return null == report_no_serial ? "" : report_no_serial;
    }

    @Override
    public boolean insertReport(HealthScreeningForm healthScreeningForm) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("INSERT INTO incd.incdthealthscreeningtbl (");
            sql.append(
                    "case_id,report_no,create_date,create_time,create_username,modify_date,modify_time,modify_username,isdc,dc_date,dc_time,dc_username, ");
            sql.append(
                    "record_date,record_time,age,pa_vi,pa_walk,pa_mi,rda_food_fv,rda_food_sd,drink,quit_drink,so_show_drink,frequency_drink,help_quit_drink, ");
            sql.append(
                    "cage_drink,cage_annoyed_drink,cage_guilty_drink,cage_morning_drink,cage_suggest,smoke,quit_smoke,cigar,frequency_cigar, ");
            sql.append(
                    "cigarette,frequency_cigarette,mixed,frequency_mixed,vapes,frequency_vapes,tried_quit_smoke,help_quit_smoke,ip_do_things,feeling,phq_score,height, ");
            sql.append(
                    "weight,bmi,waist_circum,sbp,dbp,pulse,visceral_fat,body_fat,rbs,fbs,cholesterol, ");
            sql.append(
                    "hba1c,protein,remark,cv,kidney,diabetes,no_diseases,cv_risk_score,dm_risk_age,dm_risk_family,dm_risk_waist,dm_risk_pa,dm_risk_food,dm_risk_med, ");
            sql.append(
                    "dm_risk_bg,dm_risk_bmi,dm_risk_score,ref_polyclinic,ref_nurse,ref_fnp,ref_pnp,ref_doctor,ref_nutritionist, ");
            sql.append(
                    "ref_physical_activity,ref_cdsmp,ref_pharec,ref_specialist,ref_internist,ref_nephrologist,ref_ophthalmologist,ref_podiatry,follow_up_month,receive_date,receive_time,receive_case_id,receive_report_no,status,user_district_id,user_community_id ");
            sql.append(",center_out,cholesterol_hl,spo2,device_name,receive_modify_date,receive_modify_time ");
            sql.append(")");
            sql.append(" VALUES (");
            sql.append(
                    ":case_id,:report_no,:create_date,:create_time,:create_username,:modify_date,:modify_time,:modify_username,:isdc,:dc_date,:dc_time,:dc_username, ");
            sql.append(
                    ":record_date,:record_time,:age,:pa_vi,:pa_walk,:pa_mi,:rda_food_fv,:rda_food_sd,:drink,:quit_drink,:so_show_drink,:frequency_drink,:help_quit_drink, ");
            sql.append(
                    ":cage_drink,:cage_annoyed_drink,:cage_guilty_drink,:cage_morning_drink,:cage_suggest,:smoke,:quit_smoke,:cigar,:frequency_cigar, ");
            sql.append(
                    ":cigarette,:frequency_cigarette,:mixed,:frequency_mixed,:vapes,:frequency_vapes,:tried_quit_smoke,:help_quit_smoke,:ip_do_things,:feeling,:phq_score,:height, ");
            sql.append(
                    ":weight,:bmi,:waist_circum,:sbp,:dbp,:pulse,:visceral_fat,:body_fat,:rbs,:fbs,:cholesterol, ");
            sql.append(
                    ":hba1c,:protein,:remark,:cv,:kidney,:diabetes,:no_diseases,:cv_risk_score,:dm_risk_age,:dm_risk_family,:dm_risk_waist,:dm_risk_pa,:dm_risk_food,:dm_risk_med, ");
            sql.append(
                    ":dm_risk_bg,:dm_risk_bmi,:dm_risk_score,:ref_polyclinic,:ref_nurse,:ref_fnp,:ref_pnp,:ref_doctor,:ref_nutritionist, ");
            sql.append(
                    ":ref_physical_activity,:ref_cdsmp,:ref_pharec,:ref_specialist,:ref_internist,:ref_nephrologist,:ref_ophthalmologist,:ref_podiatry,:follow_up_month,:receive_date,:receive_time,:receive_case_id,:receive_report_no,:status,:user_district_id,:user_community_id ");
            sql.append(",:center_out,:cholesterol_hl,:spo2,:device_name,:receive_modify_date,:receive_modify_time ");
            sql.append(")");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("case_id", healthScreeningForm.getCASE_ID())
                    .addValue("report_no", healthScreeningForm.getREPORT_NO())
                    .addValue("create_date", healthScreeningForm.getCREATE_DATE())
                    .addValue("create_time", healthScreeningForm.getCREATE_TIME())
                    .addValue("create_username", healthScreeningForm.getCREATE_USERNAME())
                    .addValue("modify_date", healthScreeningForm.getMODIFY_DATE())
                    .addValue("modify_time", healthScreeningForm.getMODIFY_TIME())
                    .addValue("modify_username", healthScreeningForm.getMODIFY_USERNAME())
                    .addValue("isdc", healthScreeningForm.isISDC())
                    .addValue("dc_date", healthScreeningForm.getDC_DATE())
                    .addValue("dc_time", healthScreeningForm.getDC_TIME())
                    .addValue("dc_username", healthScreeningForm.getDC_USERNAME())
                    .addValue("record_date", healthScreeningForm.getRECORD_DATE())
                    .addValue("record_time", healthScreeningForm.getRECORD_TIME())
                    .addValue("age", healthScreeningForm.getAGE())
                    .addValue("pa_vi", healthScreeningForm.getPA_VI())
                    .addValue("pa_walk", healthScreeningForm.getPA_WALK())
                    .addValue("pa_mi", healthScreeningForm.getPA_MI())
                    .addValue("rda_food_fv", healthScreeningForm.getRDA_FOOD_FV())
                    .addValue("rda_food_sd", healthScreeningForm.getRDA_FOOD_SD())
                    .addValue("drink", healthScreeningForm.getDRINK())
                    .addValue("quit_drink", healthScreeningForm.isQUIT_DRINK())
                    .addValue("so_show_drink", healthScreeningForm.isSO_SHOW_DRINK())
                    .addValue("frequency_drink", healthScreeningForm.getFREQUENCY_DRINK())
                    .addValue("help_quit_drink", healthScreeningForm.isHELP_QUIT_DRINK())
                    .addValue("cage_drink", healthScreeningForm.isCAGE_DRINK())
                    .addValue("cage_annoyed_drink", healthScreeningForm.isCAGE_ANNOYED_DRINK())
                    .addValue("cage_guilty_drink", healthScreeningForm.isCAGE_GUILTY_DRINK())
                    .addValue("cage_morning_drink", healthScreeningForm.isCAGE_MORNING_DRINK())
                    .addValue("cage_suggest", healthScreeningForm.isCAGE_SUGGEST())
                    .addValue("smoke", healthScreeningForm.isSMOKE())
                    .addValue("quit_smoke", healthScreeningForm.isQUIT_SMOKE())
                    .addValue("cigar", healthScreeningForm.isCIGAR())
                    .addValue("frequency_cigar", healthScreeningForm.getFREQUENCY_CIGAR())
                    .addValue("cigarette", healthScreeningForm.isCIGARETTE())
                    .addValue("frequency_cigarette", healthScreeningForm.getFREQUENCY_CIGARETTE())
                    .addValue("mixed", healthScreeningForm.isMIXED())
                    .addValue("frequency_mixed", healthScreeningForm.getFREQUENCY_MIXED())
                    .addValue("vapes", healthScreeningForm.isVAPES())
                    .addValue("frequency_vapes", healthScreeningForm.getFREQUENCY_VAPES())
                    .addValue("tried_quit_smoke", healthScreeningForm.isTRIED_QUIT_SMOKE())
                    .addValue("help_quit_smoke", healthScreeningForm.isHELP_QUIT_SMOKE())
                    .addValue("ip_do_things", healthScreeningForm.getIP_DO_THINGS())
                    .addValue("feeling", healthScreeningForm.getFEELING())
                    .addValue("phq_score", healthScreeningForm.getPHQ_SCORE())
                    .addValue("height", healthScreeningForm.getHEIGHT())
                    .addValue("weight", healthScreeningForm.getWEIGHT())
                    .addValue("bmi", healthScreeningForm.getBMI())
                    .addValue("waist_circum", healthScreeningForm.getWAIST_CIRCUM())
                    .addValue("sbp", healthScreeningForm.getSBP())
                    .addValue("dbp", healthScreeningForm.getDBP())
                    .addValue("pulse", healthScreeningForm.getPULSE())
                    .addValue("visceral_fat", healthScreeningForm.getVISCERAL_FAT())
                    .addValue("body_fat", healthScreeningForm.getBODY_FAT())
                    .addValue("rbs", healthScreeningForm.getRBS())
                    .addValue("fbs", healthScreeningForm.getFBS())
                    .addValue("cholesterol", healthScreeningForm.getCHOLESTEROL())
                    .addValue("hba1c", healthScreeningForm.getHBA1C())
                    .addValue("protein", healthScreeningForm.getPROTEIN())
                    .addValue("remark", healthScreeningForm.getREMARK())
                    .addValue("cv", healthScreeningForm.isCV())
                    .addValue("kidney", healthScreeningForm.isKIDNEY())
                    .addValue("diabetes", healthScreeningForm.isDIABETES())
                    .addValue("no_diseases", healthScreeningForm.isNO_DISEASES())
                    .addValue("cv_risk_score", healthScreeningForm.getCV_RISK_SCORE())
                    .addValue("dm_risk_age", healthScreeningForm.getDM_RISK_AGE())
                    .addValue("dm_risk_family", healthScreeningForm.getDM_RISK_FAMILY())
                    .addValue("dm_risk_waist", healthScreeningForm.getDM_RISK_WAIST())
                    .addValue("dm_risk_pa", healthScreeningForm.getDM_RISK_PA())
                    .addValue("dm_risk_food", healthScreeningForm.getDM_RISK_FOOD())
                    .addValue("dm_risk_med", healthScreeningForm.getDM_RISK_MED())
                    .addValue("dm_risk_bg", healthScreeningForm.getDM_RISK_BG())
                    .addValue("dm_risk_bmi", healthScreeningForm.getDM_RISK_BMI())
                    .addValue("dm_risk_score", healthScreeningForm.getDM_RISK_SCORE())
                    .addValue("ref_polyclinic", healthScreeningForm.isREF_POLYCLINIC())
                    .addValue("ref_nurse", healthScreeningForm.isREF_NURSE())
                    .addValue("ref_fnp", healthScreeningForm.isREF_FNP())
                    .addValue("ref_pnp", healthScreeningForm.isREF_PNP())
                    .addValue("ref_doctor", healthScreeningForm.isREF_DOCTOR())
                    .addValue("ref_nutritionist", healthScreeningForm.isREF_NUTRITIONIST())
                    .addValue("ref_physical_activity", healthScreeningForm.isREF_PHYSICAL_ACTIVITY())
                    .addValue("ref_cdsmp", healthScreeningForm.isREF_CDSMP())
                    .addValue("ref_pharec", healthScreeningForm.isREF_PHAREC())
                    .addValue("ref_specialist", healthScreeningForm.isREF_SPECIALIST())
                    .addValue("ref_internist", healthScreeningForm.isREF_INTERNIST())
                    .addValue("ref_nephrologist", healthScreeningForm.isREF_NEPHROLOGIST())
                    .addValue("ref_ophthalmologist", healthScreeningForm.isREF_OPHTHALMOLOGIST())
                    .addValue("ref_podiatry", healthScreeningForm.isREF_PODIATRY())
                    .addValue("follow_up_month", healthScreeningForm.getFOLLOW_UP_MONTH())
                    .addValue("receive_date", healthScreeningForm.getRECEIVE_DATE())
                    .addValue("receive_time", healthScreeningForm.getRECEIVE_TIME())
                    .addValue("receive_case_id", healthScreeningForm.getRECEIVE_CASE_ID())
                    .addValue("receive_report_no", healthScreeningForm.getRECEIVE_REPORT_NO())
                    .addValue("status", healthScreeningForm.getSTATUS())
                    .addValue("user_district_id", healthScreeningForm.getUSER_DISTRICT_ID())
                    .addValue("user_community_id", healthScreeningForm.getUSER_COMMUNITY_ID())
                    .addValue("center_out", healthScreeningForm.isCENTER_OUT())
                    .addValue("cholesterol_hl", healthScreeningForm.getCHOLESTEROL_HL())
                    .addValue("spo2", healthScreeningForm.getSPO2())
                    .addValue("device_name", healthScreeningForm.getDEVICE_NAME())
                    .addValue("receive_modify_date", healthScreeningForm.getRECEIVE_MODIFY_DATE())
                    .addValue("receive_modify_time", healthScreeningForm.getRECEIVE_MODIFY_TIME());

            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

            // 若成功插入主表，寫入 log 表以保留變更紀錄
            if (updateCount > 0) {
                try {
                    // 取得剛插入的報告資料，並寫入 log
                    java.util.Map<String, Object> reportData = this.getReportData(healthScreeningForm.getREPORT_NO());
                    if (reportData != null && !reportData.isEmpty()) {
                        reportData.put("timestamp", System.currentTimeMillis());
                        this.insertLogReport(reportData);
                    }
                } catch (Exception logEx) {
                    log.info("HealthScreeningDaoImpl-insertReport-logFailed:" + logEx.toString());
                }
            }

        } catch (Exception e) {
            log.info("HealthScreeningDaoImpl-insertReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public Map getReportData(String report_no) {
        Map dataMap = new HashMap();
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("select * from incd.incdthealthscreeningtbl where report_no=? ");
            dataMap = jdbcTemplate.queryForMap(sql.toString(), report_no);
        } catch (Exception e) {
            log.info("HealthScreeningDaoImpl-getReportData:" + e.toString());
        }
        return dataMap;
    }

    @Override
    public boolean insertLogReport(Map reportData) {
        int updateCount = 0;
        try {
            if (reportData == null || reportData.get("report_no") == null) {
                return false;
            }
            String report_no = reportData.get("report_no").toString();
            List<Map<String, Object>> cols = jdbcTemplate.queryForList(
                    "SELECT l.attname AS column_name, "
                            + "pg_catalog.format_type(l.atttypid, l.atttypmod) AS full_type "
                            + "FROM pg_catalog.pg_attribute l "
                            + "JOIN pg_catalog.pg_class lc ON lc.oid = l.attrelid "
                            + "JOIN pg_catalog.pg_namespace ln ON ln.oid = lc.relnamespace "
                            + "JOIN pg_catalog.pg_attribute m ON m.attname = l.attname "
                            + "JOIN pg_catalog.pg_class mc ON mc.oid = m.attrelid "
                            + "JOIN pg_catalog.pg_namespace mn ON mn.oid = mc.relnamespace "
                            + "WHERE ln.nspname = 'incd' AND lc.relname = 'incdthealthscreeninglogtbl' "
                            + "  AND mn.nspname = 'incd' AND mc.relname = 'incdthealthscreeningtbl' "
                            + "  AND l.attnum > 0 AND NOT l.attisdropped "
                            + "  AND m.attnum > 0 AND NOT m.attisdropped "
                            + "  AND l.attname <> 'timestamp' "
                            + "ORDER BY l.attnum");
            if (cols.isEmpty()) {
                return false;
            }

            StringBuilder columnList = new StringBuilder("\"timestamp\"");
            StringBuilder selectList = new StringBuilder("CURRENT_TIMESTAMP");
            for (Map<String, Object> col : cols) {
                String name = col.get("column_name").toString();
                String type = col.get("full_type").toString();
                columnList.append(",").append(name);
                selectList.append(",CAST(NULLIF(BTRIM(s.").append(name).append("::text), '') AS ").append(type)
                        .append(")");
            }

            String sql = "INSERT INTO incd.incdthealthscreeninglogtbl (" + columnList
                    + ") SELECT " + selectList
                    + " FROM incd.incdthealthscreeningtbl s WHERE s.report_no = ?";

            updateCount = jdbcTemplate.update(sql, report_no);
        } catch (Exception e) {
            log.info("HealthScreeningDaoImpl-insertLogReport:"
                    + org.springframework.core.NestedExceptionUtils.getMostSpecificCause(e).getMessage());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public boolean updateReport(HealthScreeningForm healthScreeningForm) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("UPDATE incd.incdthealthscreeningtbl SET ");
            sql.append("modify_date=:modify_date,modify_time=:modify_time,modify_username=:modify_username, ");
            sql.append(
                    "record_date=:record_date,record_time=:record_time,age=:age,pa_vi=:pa_vi,pa_walk=:pa_walk,pa_mi=:pa_mi,rda_food_fv=:rda_food_fv, ");
            sql.append(
                    "rda_food_sd=:rda_food_sd,drink=:drink,quit_drink=:quit_drink,so_show_drink=:so_show_drink,frequency_drink=:frequency_drink,help_quit_drink=:help_quit_drink,cage_drink=:cage_drink,cage_annoyed_drink=:cage_annoyed_drink, ");
            sql.append(
                    "cage_guilty_drink=:cage_guilty_drink,cage_morning_drink=:cage_morning_drink,cage_suggest=:cage_suggest,smoke=:smoke,quit_smoke=:quit_smoke,cigar=:cigar,frequency_cigar=:frequency_cigar, ");
            sql.append(
                    "cigarette=:cigarette,frequency_cigarette=:frequency_cigarette,mixed=:mixed,frequency_mixed=:frequency_mixed,vapes=:vapes,frequency_vapes=:frequency_vapes, ");
            sql.append(
                    "tried_quit_smoke=:tried_quit_smoke,help_quit_smoke=:help_quit_smoke,ip_do_things=:ip_do_things,feeling=:feeling,phq_score=:phq_score,height=:height,weight=:weight, ");
            sql.append(
                    "bmi=:bmi,waist_circum=:waist_circum,sbp=:sbp,dbp=:dbp,pulse=:pulse,visceral_fat=:visceral_fat,body_fat=:body_fat,rbs=:rbs,fbs=:fbs,cholesterol=:cholesterol, ");
            sql.append(
                    "hba1c=:hba1c,protein=:protein,remark=:remark,cv=:cv,kidney=:kidney,diabetes=:diabetes,no_diseases=:no_diseases,cv_risk_score=:cv_risk_score,dm_risk_age=:dm_risk_age, ");
            sql.append(
                    "dm_risk_family=:dm_risk_family,dm_risk_waist=:dm_risk_waist,dm_risk_pa=:dm_risk_pa,dm_risk_food=:dm_risk_food,dm_risk_med=:dm_risk_med,dm_risk_bg=:dm_risk_bg,dm_risk_bmi=:dm_risk_bmi,dm_risk_score=:dm_risk_score, ");
            sql.append(
                    "ref_polyclinic=:ref_polyclinic,ref_nurse=:ref_nurse,ref_fnp=:ref_fnp,ref_pnp=:ref_pnp,ref_doctor=:ref_doctor,ref_nutritionist=:ref_nutritionist, ");
            sql.append(
                    "ref_physical_activity=:ref_physical_activity,ref_cdsmp=:ref_cdsmp,ref_pharec=:ref_pharec,ref_specialist=:ref_specialist,ref_internist=:ref_internist,ref_nephrologist=:ref_nephrologist,ref_ophthalmologist=:ref_ophthalmologist,ref_podiatry=:ref_podiatry, ");
            sql.append(
                    "follow_up_month=:follow_up_month,receive_modify_date=:receive_modify_date,receive_modify_time=:receive_modify_time,receive_case_id=:receive_case_id, ");
            sql.append("receive_report_no=:receive_report_no,status=:status ");
            sql.append(",center_out=:center_out,cholesterol_hl=:cholesterol_hl,spo2=:spo2 ");
            sql.append("WHERE report_no=:report_no ");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("report_no", healthScreeningForm.getREPORT_NO())
                    .addValue("modify_date", healthScreeningForm.getMODIFY_DATE())
                    .addValue("modify_time", healthScreeningForm.getMODIFY_TIME())
                    .addValue("modify_username", healthScreeningForm.getMODIFY_USERNAME())
                    .addValue("record_date", healthScreeningForm.getRECORD_DATE())
                    .addValue("record_time", healthScreeningForm.getRECORD_TIME())
                    .addValue("age", healthScreeningForm.getAGE())
                    .addValue("pa_vi", healthScreeningForm.getPA_VI())
                    .addValue("pa_walk", healthScreeningForm.getPA_WALK())
                    .addValue("pa_mi", healthScreeningForm.getPA_MI())
                    .addValue("rda_food_fv", healthScreeningForm.getRDA_FOOD_FV())
                    .addValue("rda_food_sd", healthScreeningForm.getRDA_FOOD_SD())
                    .addValue("drink", healthScreeningForm.getDRINK())
                    .addValue("quit_drink", healthScreeningForm.isQUIT_DRINK())
                    .addValue("so_show_drink", healthScreeningForm.isSO_SHOW_DRINK())
                    .addValue("frequency_drink", healthScreeningForm.getFREQUENCY_DRINK())
                    .addValue("help_quit_drink", healthScreeningForm.isHELP_QUIT_DRINK())
                    .addValue("cage_drink", healthScreeningForm.isCAGE_DRINK())
                    .addValue("cage_annoyed_drink", healthScreeningForm.isCAGE_ANNOYED_DRINK())
                    .addValue("cage_guilty_drink", healthScreeningForm.isCAGE_GUILTY_DRINK())
                    .addValue("cage_morning_drink", healthScreeningForm.isCAGE_MORNING_DRINK())
                    .addValue("cage_suggest", healthScreeningForm.isCAGE_SUGGEST())
                    .addValue("smoke", healthScreeningForm.isSMOKE())
                    .addValue("quit_smoke", healthScreeningForm.isQUIT_SMOKE())
                    .addValue("cigar", healthScreeningForm.isCIGAR())
                    .addValue("frequency_cigar", healthScreeningForm.getFREQUENCY_CIGAR())
                    .addValue("cigarette", healthScreeningForm.isCIGARETTE())
                    .addValue("frequency_cigarette", healthScreeningForm.getFREQUENCY_CIGARETTE())
                    .addValue("mixed", healthScreeningForm.isMIXED())
                    .addValue("frequency_mixed", healthScreeningForm.getFREQUENCY_MIXED())
                    .addValue("vapes", healthScreeningForm.isVAPES())
                    .addValue("frequency_vapes", healthScreeningForm.getFREQUENCY_VAPES())
                    .addValue("tried_quit_smoke", healthScreeningForm.isTRIED_QUIT_SMOKE())
                    .addValue("help_quit_smoke", healthScreeningForm.isHELP_QUIT_SMOKE())
                    .addValue("ip_do_things", healthScreeningForm.getIP_DO_THINGS())
                    .addValue("feeling", healthScreeningForm.getFEELING())
                    .addValue("phq_score", healthScreeningForm.getPHQ_SCORE())
                    .addValue("height", healthScreeningForm.getHEIGHT())
                    .addValue("weight", healthScreeningForm.getWEIGHT())
                    .addValue("bmi", healthScreeningForm.getBMI())
                    .addValue("waist_circum", healthScreeningForm.getWAIST_CIRCUM())
                    .addValue("sbp", healthScreeningForm.getSBP())
                    .addValue("dbp", healthScreeningForm.getDBP())
                    .addValue("pulse", healthScreeningForm.getPULSE())
                    .addValue("visceral_fat", healthScreeningForm.getVISCERAL_FAT())
                    .addValue("body_fat", healthScreeningForm.getBODY_FAT())
                    .addValue("rbs", healthScreeningForm.getRBS())
                    .addValue("fbs", healthScreeningForm.getFBS())
                    .addValue("cholesterol", healthScreeningForm.getCHOLESTEROL())
                    .addValue("hba1c", healthScreeningForm.getHBA1C())
                    .addValue("protein", healthScreeningForm.getPROTEIN())
                    .addValue("remark", healthScreeningForm.getREMARK())
                    .addValue("cv", healthScreeningForm.isCV())
                    .addValue("kidney", healthScreeningForm.isKIDNEY())
                    .addValue("diabetes", healthScreeningForm.isDIABETES())
                    .addValue("no_diseases", healthScreeningForm.isNO_DISEASES())
                    .addValue("cv_risk_score", healthScreeningForm.getCV_RISK_SCORE())
                    .addValue("dm_risk_age", healthScreeningForm.getDM_RISK_AGE())
                    .addValue("dm_risk_family", healthScreeningForm.getDM_RISK_FAMILY())
                    .addValue("dm_risk_waist", healthScreeningForm.getDM_RISK_WAIST())
                    .addValue("dm_risk_pa", healthScreeningForm.getDM_RISK_PA())
                    .addValue("dm_risk_food", healthScreeningForm.getDM_RISK_FOOD())
                    .addValue("dm_risk_med", healthScreeningForm.getDM_RISK_MED())
                    .addValue("dm_risk_bg", healthScreeningForm.getDM_RISK_BG())
                    .addValue("dm_risk_bmi", healthScreeningForm.getDM_RISK_BMI())
                    .addValue("dm_risk_score", healthScreeningForm.getDM_RISK_SCORE())
                    .addValue("ref_polyclinic", healthScreeningForm.isREF_POLYCLINIC())
                    .addValue("ref_nurse", healthScreeningForm.isREF_NURSE())
                    .addValue("ref_fnp", healthScreeningForm.isREF_FNP())
                    .addValue("ref_pnp", healthScreeningForm.isREF_PNP())
                    .addValue("ref_doctor", healthScreeningForm.isREF_DOCTOR())
                    .addValue("ref_nutritionist", healthScreeningForm.isREF_NUTRITIONIST())
                    .addValue("ref_physical_activity", healthScreeningForm.isREF_PHYSICAL_ACTIVITY())
                    .addValue("ref_cdsmp", healthScreeningForm.isREF_CDSMP())
                    .addValue("ref_pharec", healthScreeningForm.isREF_PHAREC())
                    .addValue("ref_specialist", healthScreeningForm.isREF_SPECIALIST())
                    .addValue("ref_internist", healthScreeningForm.isREF_INTERNIST())
                    .addValue("ref_nephrologist", healthScreeningForm.isREF_NEPHROLOGIST())
                    .addValue("ref_ophthalmologist", healthScreeningForm.isREF_OPHTHALMOLOGIST())
                    .addValue("ref_podiatry", healthScreeningForm.isREF_PODIATRY())
                    .addValue("follow_up_month", healthScreeningForm.getFOLLOW_UP_MONTH())
                    .addValue("receive_modify_date", healthScreeningForm.getRECEIVE_MODIFY_DATE())
                    .addValue("receive_modify_time", healthScreeningForm.getRECEIVE_MODIFY_TIME())
                    .addValue("receive_case_id", healthScreeningForm.getRECEIVE_CASE_ID())
                    .addValue("receive_report_no", healthScreeningForm.getRECEIVE_REPORT_NO())
                    .addValue("status", healthScreeningForm.getSTATUS())
                    .addValue("center_out", healthScreeningForm.isCENTER_OUT())
                    .addValue("cholesterol_hl", healthScreeningForm.getCHOLESTEROL_HL())
                    .addValue("spo2", healthScreeningForm.getSPO2());

            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("HealthScreeningDaoImpl-updateReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public boolean upLastRecordDate(String case_id, java.time.LocalDate last_record_date, String modify_username) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("UPDATE incd.incdbpatientbasictbl SET ");
            sql.append(
                    "modify_date=CURRENT_DATE,modify_time=CURRENT_TIME,modify_username=:modify_username,last_record_date=:last_record_date ");
            sql.append("WHERE case_id=:case_id ");

            org.springframework.jdbc.core.namedparam.SqlParameterSource parameters = new org.springframework.jdbc.core.namedparam.MapSqlParameterSource()
                    .addValue("case_id", case_id)
                    .addValue("modify_username", modify_username)
                    .addValue("last_record_date", last_record_date);

            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("HealthScreeningDaoImpl-upLastRecordDate:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public boolean deleteData(String username, String report_no) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("UPDATE incd.incdthealthscreeningtbl SET ");
            sql.append(
                    "isdc=:isdc,modify_date=:modify_date,modify_time=:modify_time,modify_username=:modify_username ");
            sql.append(",dc_date=:modify_date,dc_time=:modify_time,dc_username=:modify_username ");
            sql.append("WHERE report_no=:report_no ");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("isdc", true)
                    .addValue("modify_date", LocalDate.now())
                    .addValue("modify_time", LocalTime.now())
                    .addValue("modify_username", username)
                    .addValue("report_no", report_no);

            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("HealthScreeningDaoImpl-deleteData:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public boolean deleteAllData(String username, String case_id) {
        int updateCount = 0;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("UPDATE incd.incdthealthscreeningtbl SET ");
            sql.append(
                    "isdc=:isdc,modify_date=:modify_date,modify_time=:modify_time,modify_username=:modify_username ");
            sql.append(",dc_date=:modify_date,dc_time=:modify_time,dc_username=:modify_username ");
            sql.append("WHERE case_id=:case_id and isdc=false ");

            SqlParameterSource parameters = new MapSqlParameterSource()
                    .addValue("isdc", true)
                    .addValue("modify_date", LocalDate.now())
                    .addValue("modify_time", LocalTime.now())
                    .addValue("modify_username", username)
                    .addValue("case_id", case_id);

            updateCount = namedParameterJdbcTemplate.update(sql.toString(), parameters);

        } catch (Exception e) {
            log.info("HealthScreeningDaoImpl-deleteAllData:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

}
