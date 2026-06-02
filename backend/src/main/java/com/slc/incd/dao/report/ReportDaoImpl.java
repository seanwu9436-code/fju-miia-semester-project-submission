package com.slc.incd.dao.report;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import com.slc.incd.common.TimeUtility;

@Component
public class ReportDaoImpl implements ReportDao {

    private static final Logger log = LoggerFactory.getLogger("reportlog");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public List doQueryReportBasicList() {
        List jdbc_result = new ArrayList();

        try {
            StringBuffer sql = new StringBuffer();
            sql.append("SELECT report_no,report_name,report_level,report_parent,seq,group_seq ");
            sql.append("FROM incd.incdbreportbasictbl ");
            sql.append("WHERE ISDC='N' ");
            sql.append("ORDER BY group_seq,report_level,seq ");

            jdbc_result = jdbcTemplate.queryForList(sql.toString());
        } catch (Exception e) {
            log.info("ReportDaoImpl-doQueryReportBasicList:" + e.toString());

        }

        return jdbc_result;
    }

    @Override
    public List doQueryDashboardBasicList() {
        List jdbc_result = new ArrayList();

        try {
            StringBuffer sql = new StringBuffer();
            sql.append("SELECT dashboard_no, dashboard_name, dashboard_level, dashboard_parent, seq, group_seq ");
            sql.append("FROM incd.incdbdashboardbasictbl ");
            sql.append("WHERE ISDC='N' AND create_username='cgh' ");
            sql.append("ORDER BY group_seq,dashboard_level,seq ");

            jdbc_result = jdbcTemplate.queryForList(sql.toString());
        } catch (Exception e) {
            log.info("ReportDaoImpl-doQueryDashboardBasicList:" + e.toString());

        }

        return jdbc_result;
    }

    @Override
    public String doQueryReportTitle(String dataReportClass) {
        String reportTitle = null;
        try {
            StringBuffer sql = new StringBuffer();
            sql.append("select report_name from incd.incdbreportbasictbl where report_no=? ");
            reportTitle = (String) jdbcTemplate.queryForObject(sql.toString(), String.class, dataReportClass);

        } catch (Exception e) {
            log.info("ReportDaoImpl-doQueryReportTitle:" + e.toString());

        }
        return reportTitle;
    }

    @Override
    public Map doQueryTitle(String dataReportClass) {
        Map dataMap = new LinkedHashMap<>();
        List result = new ArrayList();
        try {
            StringBuffer sql = new StringBuffer();

            sql.append("select * from incd.incdbrulbinformationtbl where id='report' ");
            result = jdbcTemplate.queryForList(sql.toString());
            if (result.size() > 0) {
                for (int i = 0; i < result.size(); i++) {
                    Map record = (Map) result.get(i);
                    dataMap.put(record.get("VALUE"), record.get("OPTION").toString());
                }
            }
        } catch (Exception e) {
            log.info("ReportDaoImpl-doQueryTitle:" + e.toString());

        }
        return dataMap;
    }

    public StringBuffer doGetSql(String dataReportClass, HashMap parameterMap) {
        StringBuffer sql = new StringBuffer();
        String health_region = null == parameterMap.get("health_region") ? ""
                : parameterMap.get("health_region").toString();
        String wellness_center = null == parameterMap.get("wellness_center") ? ""
                : parameterMap.get("wellness_center").toString();
        String date_type = parameterMap.get("date_type").toString();
        String date_sql = null;
        if ("1".equals(date_type)) {
            date_sql = "a.record_date between :start_date and :end_date ";
        } else {
            // date_sql = "(a.receive_date between :start_date and :end_date or
            // ((a.receive_date is null or a.receive_date='') and a.create_date between
            // :start_date and :end_date )) ";
            date_sql = "a.receive_date between :start_date and :end_date  ";
        }
        if ("1".equals(dataReportClass)) {
            sql.append("SELECT ");

            sql.append("a.report_no,a.case_id ");
            sql.append(",b.first_name,b.last_name ");
            sql.append(",(CASE b.sex WHEN '1' THEN 'M' WHEN '2' THEN 'F' ELSE b.sex END) ");
            sql.append(",b.phone,b.place_birth,b.birth ");
            sql.append(
                    ",(select country_name from incd.incdbcountriestbl where country_id=b.country_id) as pt_country_name ");
            sql.append(
                    ",(select district_name from incd.incdbdistricttbl where district_id=b.district_id) as pt_district_name ");
            sql.append(
                    ",(select community_name from incd.incdbcommunitytbl where community_id=b.community_id) as pt_community_name ");

            sql.append(
                    ",a.user_district_id,(select district_name from incd.incdbdistricttbl where district_id=a.user_district_id) as user_district_name  ");
            sql.append(
                    ",a.user_community_id,(select community_name from incd.incdbcommunitytbl where community_id=a.user_community_id) as user_community_name ");
            sql.append(",c.health_region_id,c.health_region,c.facility_id,c.wc_name,c.wc_code ");
            sql.append(",a.status ");
            sql.append(
                    ",a.create_date,a.create_time,a.create_username,a.modify_date,a.modify_time,a.modify_username,a.receive_date as upload_date,a.receive_time as upload_time ");

            sql.append(
                    ",a.record_date,a.record_time,a.age,a.pa_vi,a.pa_walk,a.pa_mi,a.rda_food_fv,a.rda_food_sd,a.drink,a.quit_drink,a.so_show_drink,a.frequency_drink,a.help_quit_drink,a.cage_drink ");
            sql.append(
                    ",a.cage_annoyed_drink,a.cage_guilty_drink,a.cage_morning_drink,a.cage_suggest,a.smoke,a.quit_smoke,a.cigar,a.frequency_cigar,a.cigarette,a.frequency_cigarette,a.mixed,a.frequency_mixed,a.vapes,a.frequency_vapes,a.tried_quit_smoke,a.help_quit_smoke,a.ip_do_things,a.feeling,a.phq_score,a.height ");
            sql.append(
                    ",a.weight,a.bmi,a.waist_circum,a.sbp,a.dbp,a.pulse,a.visceral_fat,a.body_fat,a.rbs,a.fbs,a.cholesterol ");
            sql.append(
                    ",a.hba1c,a.protein,a.remark,a.cv,a.kidney,a.diabetes,a.no_diseases,a.cv_risk_score,a.dm_risk_age,a.dm_risk_family,a.dm_risk_waist,a.dm_risk_pa,a.dm_risk_food,a.dm_risk_med ");
            sql.append(
                    ",a.dm_risk_bg,a.dm_risk_bmi,a.dm_risk_score,a.ref_polyclinic,a.ref_nurse,a.ref_fnp,a.ref_pnp,a.ref_doctor,a.ref_nutritionist ");
            sql.append(
                    ",a.ref_physical_activity,a.ref_cdsmp,a.ref_pharec,a.ref_specialist,a.ref_internist,a.ref_nephrologist,a.ref_ophthalmologist,a.ref_podiatry,a.follow_up_month ");

            sql.append(
                    "FROM incd.incdthealthscreeningtbl a left join incd.incdbmunicipalitiestbl c on a.user_district_id=c.t_d_id and a.user_community_id=c.municipality_id ");
            sql.append(",incd.incdbpatientbasictbl b ");
            sql.append("WHERE ");
            sql.append(date_sql);
            sql.append("and a.case_id=b.case_id ");
            if (!"ALL".equals(health_region) && !"".equals(health_region)) {
                sql.append("and c.health_region=:health_region ");
            }
            if (!"ALL".equals(wellness_center) && !"".equals(wellness_center)) {
                sql.append("and c.facility_id=:wellness_center ");
            }
            sql.append("and a.isdc='N' ");
        } else if ("2".equals(dataReportClass)) {
            sql.append(
                    "SELECT AA.record_month,AA.health_region_id,AA.health_region,AA.facility_id,AA.wc_name,AA.wc_code ");
            sql.append(",COUNT(AA.record_month) record_count FROM ( ");
            sql.append("SELECT  ");
            sql.append("left(record_date,6) as record_month ");
            sql.append(",c.health_region_id,c.health_region,c.facility_id,c.wc_name,c.wc_code ");
            sql.append(",( ");
            sql.append(
                    "(case when (a.height is not null and a.height!='' and a.weight is not null and a.weight!='') then 1 else 0 end)+ ");
            sql.append("(case when (a.waist_circum is not null and a.waist_circum!='') then 1 else 0 end)+ ");
            sql.append("(case when (a.pulse is not null and a.pulse!='') then 1 else 0 end)+ ");
            sql.append(
                    "(case when ((a.sbp is not null and a.sbp!='') or (a.dbp is not null and a.dbp!='')) then 1 else 0 end)+ ");
            sql.append(
                    "(case when ((a.rbs is not null and a.rbs!='') or (a.fbs is not null and a.fbs!='')) then 1 else 0 end) ");
            sql.append(") as conform_number ");
            sql.append(
                    "FROM incd.incdthealthscreeningtbl a left join incd.incdbmunicipalitiestbl c on a.user_district_id=c.t_d_id and a.user_community_id=c.municipality_id  ");
            sql.append(",incd.incdbpatientbasictbl b  ");
            sql.append("WHERE  ");
            sql.append(date_sql);
            sql.append("and a.case_id=b.case_id  ");
            if (!"ALL".equals(health_region) && !"".equals(health_region)) {
                sql.append("and c.health_region=:health_region ");
            }
            if (!"ALL".equals(wellness_center) && !"".equals(wellness_center)) {
                sql.append("and c.facility_id=:wellness_center ");
            }
            sql.append("and a.isdc='N'  ");
            sql.append(") AA ");
            sql.append("WHERE AA.conform_number>=3 ");
            sql.append(
                    "GROUP BY AA.record_month,AA.health_region_id,AA.health_region,AA.facility_id,AA.wc_name,AA.wc_code ");
        } else if ("3".equals(dataReportClass)) {
            sql.append("SELECT   ");
            sql.append("a.record_date ");
            sql.append(",c.health_region_id,c.health_region,c.facility_id,c.wc_name,c.wc_code  ");
            sql.append(",SUM(CASE a.ref_polyclinic WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_polyclinic ");
            sql.append(",SUM(CASE a.ref_nurse WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_nurse ");
            sql.append(",SUM(CASE a.ref_fnp WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_fnp ");
            sql.append(",SUM(CASE a.ref_pnp WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_pnp ");
            sql.append(",SUM(CASE a.ref_doctor WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_doctor ");
            sql.append(",SUM(CASE a.ref_nutritionist WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_nutritionist ");
            sql.append(
                    ",SUM(CASE a.ref_physical_activity WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_physical_activity ");
            sql.append(",SUM(CASE a.ref_cdsmp WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_cdsmp ");
            sql.append(",SUM(CASE a.ref_pharec WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_pharec ");
            sql.append(",SUM(CASE a.ref_specialist WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_specialist ");
            sql.append(",SUM(CASE a.ref_internist WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_internist ");
            sql.append(",SUM(CASE a.ref_nephrologist WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_nephrologist ");
            sql.append(",SUM(CASE a.ref_ophthalmologist WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_ophthalmologist ");
            sql.append(",SUM(CASE a.ref_podiatry WHEN '1' THEN 1 ELSE 0 END) as Number_of_ref_podiatry ");
            sql.append(
                    "FROM incd.incdthealthscreeningtbl a left join incd.incdbmunicipalitiestbl c on a.user_district_id=c.t_d_id and a.user_community_id=c.municipality_id   ");
            sql.append(",incd.incdbpatientbasictbl b   ");
            sql.append("WHERE   ");
            sql.append(date_sql);
            sql.append("and a.case_id=b.case_id   ");
            if (!"ALL".equals(health_region) && !"".equals(health_region)) {
                sql.append("and c.health_region=:health_region ");
            }
            if (!"ALL".equals(wellness_center) && !"".equals(wellness_center)) {
                sql.append("and c.facility_id=:wellness_center ");
            }
            sql.append("and a.isdc='N' ");
            sql.append("group by a.record_date,c.health_region_id,c.health_region,c.facility_id,c.wc_name,c.wc_code ");
        } else if ("4".equals(dataReportClass)) {
            sql.append("SELECT ");
            sql.append("  LEFT(a.record_date, 6) AS record_month, ");
            sql.append("  c.health_region, ");
            sql.append("  c.facility_id, ");
            sql.append("  c.wc_name, ");
            sql.append("  COUNT(*) AS record_count, ");
            sql.append(
                    "  SUM(CASE WHEN a.bmi IS NOT NULL AND a.bmi != '' AND a.bmi::float BETWEEN 25 AND 29.9 THEN 1 ELSE 0 END) AS bmi_25_29, ");
            sql.append(
                    "  SUM(CASE WHEN a.bmi IS NOT NULL AND a.bmi != '' AND a.bmi::float > 30 THEN 1 ELSE 0 END) AS bmi_30, ");

            sql.append(
                    "  SUM(CASE WHEN a.cv_risk_score IS NOT NULL AND a.cv_risk_score != '' AND a.cv_risk_score::integer >= 10 AND a.cv_risk_score::integer < 20 THEN 1 ELSE 0 END) AS cv_risk_score_high_10_19, ");
            sql.append(
                    "  SUM(CASE WHEN a.cv_risk_score IS NOT NULL AND a.cv_risk_score != '' AND a.cv_risk_score::integer >= 20 AND a.cv_risk_score::integer < 30 THEN 1 ELSE 0 END) AS cv_risk_score_very_high_20_29, ");
            sql.append(
                    "  SUM(CASE WHEN a.cv_risk_score IS NOT NULL AND a.cv_risk_score != '' AND a.cv_risk_score::integer >= 30 THEN 1 ELSE 0 END) AS cv_risk_score_critical_30_up, ");
            sql.append(
                    "  SUM(CASE WHEN a.dm_risk_score IS NOT NULL AND a.dm_risk_score != '' AND a.dm_risk_score::integer > 12 THEN 1 ELSE 0 END) AS findric_risk_score_13_up, ");
            sql.append(
                    "  SUM(CASE WHEN a.fbs IS NOT NULL AND a.fbs != '' AND a.fbs::float <= 126 THEN 1 ELSE 0 END) AS fbs_126, ");
            sql.append(
                    "  SUM(CASE WHEN a.rbs IS NOT NULL AND a.rbs != '' AND a.rbs::float <= 200 THEN 1 ELSE 0 END) AS rbs_200, ");
            sql.append("  SUM(CASE WHEN a.hba1c IS NOT NULL AND a.hba1c != '' THEN 1 ELSE 0 END) AS hba1c_done, ");
            sql.append(
                    "  SUM(CASE WHEN a.hba1c IS NOT NULL AND a.hba1c != '' AND a.hba1c::float < 7 THEN 1 ELSE 0 END) AS hba1c_7, ");
            sql.append(
                    "  SUM(CASE WHEN a.sbp IS NOT NULL AND a.sbp != '' AND a.dbp IS NOT NULL AND a.dbp != '' AND a.sbp::float > 130 AND a.dbp::float > 90 THEN 1 ELSE 0 END) AS sbp130_dbp90, ");
            sql.append(
                    "  SUM(CASE WHEN a.sbp IS NOT NULL AND a.sbp != '' AND a.sbp::float > 130 THEN 1 ELSE 0 END) AS sbp_130, ");
            sql.append(
                    "  SUM(CASE WHEN a.dbp IS NOT NULL AND a.dbp != '' AND a.dbp::float > 90 THEN 1 ELSE 0 END) AS dbp_90 ");
            sql.append("FROM incd.incdthealthscreeningtbl a ");
            sql.append("LEFT JOIN incd.incdbmunicipalitiestbl c ");
            sql.append("  ON a.user_district_id = c.t_d_id AND a.user_community_id = c.municipality_id ");
            sql.append("JOIN incd.incdbpatientbasictbl b ");
            sql.append("  ON a.case_id = b.case_id ");
            sql.append(" ");
            sql.append("WHERE ");
            sql.append(date_sql);
            if (!"ALL".equals(health_region) && !"".equals(health_region)) {
                sql.append("and c.health_region=:health_region ");
            }
            if (!"ALL".equals(wellness_center) && !"".equals(wellness_center)) {
                sql.append("and c.facility_id=:wellness_center ");
            }
            sql.append("  AND a.isdc = 'N' ");
            sql.append("GROUP BY ");
            sql.append("  LEFT(a.record_date, 6),  c.health_region,  c.facility_id,  c.wc_name ");
            sql.append("ORDER BY ");
            sql.append("  record_month DESC,  c.health_region,  c.facility_id,  c.wc_name ");
        } else if ("5".equals(dataReportClass)) {

            sql.append("SELECT ");
            sql.append("  a.record_date, ");
            sql.append("  c.health_region, ");
            sql.append("  c.facility_id, ");
            sql.append("  c.wc_name, ");
            sql.append("  COUNT(*) AS record_count, ");
            sql.append(
                    "  SUM(CASE WHEN a.bmi IS NOT NULL AND a.bmi != '' AND a.bmi::float BETWEEN 25 AND 29.9 THEN 1 ELSE 0 END) AS bmi_25_29, ");
            sql.append(
                    "  SUM(CASE WHEN a.bmi IS NOT NULL AND a.bmi != '' AND a.bmi::float > 30 THEN 1 ELSE 0 END) AS bmi_30, ");

            sql.append(
                    "  SUM(CASE WHEN a.cv_risk_score IS NOT NULL AND a.cv_risk_score != '' AND a.cv_risk_score::integer >= 10 AND a.cv_risk_score::integer < 20 THEN 1 ELSE 0 END) AS cv_risk_score_high_10_19, ");
            sql.append(
                    "  SUM(CASE WHEN a.cv_risk_score IS NOT NULL AND a.cv_risk_score != '' AND a.cv_risk_score::integer >= 20 AND a.cv_risk_score::integer < 30 THEN 1 ELSE 0 END) AS cv_risk_score_very_high_20_29, ");
            sql.append(
                    "  SUM(CASE WHEN a.cv_risk_score IS NOT NULL AND a.cv_risk_score != '' AND a.cv_risk_score::integer >= 30 THEN 1 ELSE 0 END) AS cv_risk_score_critical_30_up, ");

            sql.append(
                    "  SUM(CASE WHEN a.dm_risk_score IS NOT NULL AND a.dm_risk_score != '' AND a.dm_risk_score::integer > 12 THEN 1 ELSE 0 END) AS findric_risk_score_13_up, ");
            sql.append(
                    "  SUM(CASE WHEN a.fbs IS NOT NULL AND a.fbs != '' AND a.fbs::float <= 126 THEN 1 ELSE 0 END) AS fbs_126, ");
            sql.append(
                    "  SUM(CASE WHEN a.rbs IS NOT NULL AND a.rbs != '' AND a.rbs::float <= 200 THEN 1 ELSE 0 END) AS rbs_200, ");
            sql.append("  SUM(CASE WHEN a.hba1c IS NOT NULL AND a.hba1c != '' THEN 1 ELSE 0 END) AS hba1c_done, ");
            sql.append(
                    "  SUM(CASE WHEN a.hba1c IS NOT NULL AND a.hba1c != '' AND a.hba1c::float < 7 THEN 1 ELSE 0 END) AS hba1c_7, ");
            sql.append(
                    "  SUM(CASE WHEN a.sbp IS NOT NULL AND a.sbp != '' AND a.dbp IS NOT NULL AND a.dbp != '' AND a.sbp::float > 130 AND a.dbp::float > 90 THEN 1 ELSE 0 END) AS sbp130_dbp90, ");
            sql.append(
                    "  SUM(CASE WHEN a.sbp IS NOT NULL AND a.sbp != '' AND a.sbp::float > 130 THEN 1 ELSE 0 END) AS sbp_130, ");
            sql.append(
                    "  SUM(CASE WHEN a.dbp IS NOT NULL AND a.dbp != '' AND a.dbp::float > 90 THEN 1 ELSE 0 END) AS dbp_90 ");
            sql.append("FROM incd.incdthealthscreeningtbl a ");
            sql.append("LEFT JOIN incd.incdbmunicipalitiestbl c ");
            sql.append("  ON a.user_district_id = c.t_d_id AND a.user_community_id = c.municipality_id ");
            sql.append("JOIN incd.incdbpatientbasictbl b ");
            sql.append("  ON a.case_id = b.case_id ");
            sql.append("WHERE ");
            sql.append(date_sql);
            if (!"ALL".equals(health_region) && !"".equals(health_region)) {
                sql.append("and c.health_region=:health_region ");
            }
            if (!"ALL".equals(wellness_center) && !"".equals(wellness_center)) {
                sql.append("and c.facility_id=:wellness_center ");
            }
            sql.append("  AND a.isdc = 'N' ");
            sql.append("GROUP BY ");
            sql.append("  a.record_date,  c.health_region,  c.facility_id,  c.wc_name ");
            sql.append("ORDER BY ");
            sql.append("  a.record_date DESC,  c.health_region,  c.facility_id,  c.wc_name ");
        } else if ("6".equals(dataReportClass)) {
            sql.append("select ");
            sql.append("a.report_no,a.case_id,b.first_name,b.last_name ");
            sql.append(",(CASE b.sex WHEN '1' THEN 'M' WHEN '2' THEN 'F' ELSE b.sex END) ");
            sql.append(",b.phone,b.place_birth,b.birth ");
            sql.append(",(select country_name from incd.incdbcountriestbl where country_id=b.country_id) as pt_country_name ");
            sql.append(",(select district_name from incd.incdbdistricttbl where district_id=b.district_id) as pt_district_name ");
            sql.append(",(select community_name from incd.incdbcommunitytbl where community_id=b.community_id) as pt_community_name ");
            sql.append(",a.user_district_id,(select district_name from incd.incdbdistricttbl where district_id=a.user_district_id) as user_district_name ");
            sql.append(",a.user_community_id,(select community_name from incd.incdbcommunitytbl where community_id=a.user_community_id) as user_community_name ");
            sql.append(",c.health_region_id,c.health_region,c.facility_id,c.wc_name,c.wc_code ");
            sql.append(",a.status,a.create_date,a.create_time,a.create_username,a.modify_date,a.modify_time,a.modify_username,a.receive_date as upload_date,a.receive_time as upload_time ");
            sql.append(",a.record_date,a.record_time ");
            sql.append(",a.age,a.feeling,a.sbp,a.dbp,a.rbs,a.fbs,a.spo2,a.temperature,a.pulse,a.respiration ");
            sql.append(",a.medical_condition,a.medical_other_mental,a.medical_other_kidney,a.medical_other_heart,a.medical_other_copd,a.medication,a.medication_yes,a.medication_yes_freq ");
            sql.append(",a.exercise,a.exercise_freq,a.rda_food_fv,a.rda_food_sd,a.drink,a.drink_quit,a.drink_social,a.drink_freq,a.drink_help_quit,a.wound,a.dressing ");
            sql.append(",a.footcare_assessment,a.footcare_education,a.footcare_refer,a.education_medication,a.education_exercise,a.education_nutrition,a.education_demonstration");
            sql.append(",a.referral,a.referral_date,a.remark ");
            sql.append("from incd.incdthomevisittbl a ");
            sql.append("left join incd.incdbmunicipalitiestbl c on a.user_district_id=c.t_d_id and a.user_community_id=c.municipality_id ");
            sql.append(",incd.incdbpatientbasictbl b ");
            sql.append("where ");
            sql.append(date_sql);
            sql.append("and a.case_id=b.case_id ");
            if (!"ALL".equals(health_region) && !"".equals(health_region)) {
                sql.append("and c.health_region=:health_region ");
            }
            if (!"ALL".equals(wellness_center) && !"".equals(wellness_center)) {
                sql.append("and c.facility_id=:wellness_center ");
            }
            sql.append("and a.isdc='N' ");
        }

        return sql;
    }

    public StringBuffer doGetDashboardConditionSql(String[] category, StringBuffer sql) {
        if (category != null) {
            for (String i : category) {

                if ("1".equals(i)) {
                    sql.append("and (a.bmi is not null and a.bmi!='') ");
                    sql.append("and (a.bmi::float)>=25 and (a.bmi::float)<=29.9 ");
                } else if ("2".equals(i)) {
                    sql.append("and (a.bmi is not null and a.bmi!='') ");
                    sql.append("and (a.bmi::float)>30 ");
                } else if ("3".equals(i)) {
                    sql.append("and ((a.sbp is not null and a.sbp!='') or (a.dbp is not null and a.dbp!='') ) ");
                    sql.append("and (a.sbp::float)>130 and (a.dbp::float)>90  ");
                } else if ("4".equals(i)) {
                    sql.append("and (a.hba1c is not null and a.hba1c!='') ");
                } else if ("5".equals(i)) {
                    sql.append("and (a.sbp is not null and a.sbp!='') ");
                    sql.append("and (a.sbp::float)>130  ");
                } else if ("6".equals(i)) {
                    sql.append("and (a.dbp is not null and a.dbp!='') ");
                    sql.append("and (a.dbp::float)>90 ");
                } else if ("7".equals(i)) {
                    sql.append("and (a.dm_risk_score is not null and a.dm_risk_score!='') ");
                    sql.append("and (a.dm_risk_score::integer)>12 ");
                } else if ("8".equals(i)) {
                    sql.append("and (a.cv_risk_score is not null and a.cv_risk_score!='') ");
                    sql.append("and (a.cv_risk_score::integer)>=30 ");
                } else if ("9".equals(i)) {
                    sql.append("and (a.fbs is not null and a.fbs!='') ");
                    sql.append("and (a.fbs::float)<=126  ");
                } else if ("10".equals(i)) {
                    sql.append("and (a.rbs is not null and a.rbs!='') ");
                    sql.append("and (a.rbs::float)<=200 ");
                } else if ("11".equals(i)) {
                    sql.append("and (a.hba1c is not null and a.hba1c!='') ");
                    sql.append("and (a.hba1c::float)<7  ");
                }
            }

        }

        return sql;
    }

    public StringBuffer doGetDashboardSql(String[] category, HashMap parameterMap) {
        StringBuffer sql = new StringBuffer();
        String health_region = null == parameterMap.get("health_region") ? ""
                : parameterMap.get("health_region").toString();
        String wellness_center = null == parameterMap.get("wellness_center") ? ""
                : parameterMap.get("wellness_center").toString();

        String date_type = null == parameterMap.get("date_type") ? "" : parameterMap.get("date_type").toString();

        String date_sql = null;
        if ("1".equals(date_type)) {
            date_sql = "a.record_date between :start_date and :end_date ";
        } else {
            // date_sql = "(a.receive_date between :start_date and :end_date or
            // ((a.receive_date is null or a.receive_date='') and a.create_date between
            // :start_date and :end_date )) ";
            date_sql = "a.receive_date between :start_date and :end_date  ";
        }

        if ("ALL".equals(health_region)) {

            sql.append("SELECT ");
            sql.append("BB.record_count,D.value as health_region ");
            sql.append("FROM ");
            sql.append("incd.incdbrulbinformationtbl D LEFT JOIN ( ");
            sql.append("SELECT ");
            sql.append("COUNT(AA.health_region) record_count ");
            sql.append(",AA.health_region ");
            sql.append("FROM ");
            sql.append("( ");
            sql.append("SELECT ");
            if ("1".equals(date_type)) {
                sql.append("left(a.record_date,6) as record_month ");
            } else {
                sql.append("left(a.receive_date,6) as record_month ");
                // sql.append("LEFT(COALESCE(NULLIF(a.receive_date, ''), a.create_date), 6) AS
                // record_month ");
            }
            sql.append(",c.health_region ");
            sql.append(
                    "FROM incd.incdthealthscreeningtbl a left join incd.incdbmunicipalitiestbl c on a.user_district_id=c.t_d_id and a.user_community_id=c.municipality_id ");
            sql.append(",incd.incdbpatientbasictbl b ");
            sql.append("WHERE ");
            sql.append(date_sql);

            sql.append("and a.case_id=b.case_id ");
            sql.append("and a.isdc='N' ");

            if (category != null) {
                sql = doGetDashboardConditionSql(category, sql);
            }
            sql.append(")  AS AA ");
            sql.append("group by AA.health_region ");

            sql.append(" ");
            sql.append(") BB ON D.value=BB.health_region ");
            sql.append("WHERE D.id='health_region' ");
            sql.append("ORDER BY D.serialno ");

        } else if ("ALL".equals(wellness_center)) { // wellness_center

            sql.append("SELECT ");
            sql.append("BB.record_count,D.facility_id,D.facility_name,D.health_region ");
            sql.append("FROM ");
            sql.append("incd.incdbfacilitiestbl D LEFT JOIN ( ");
            sql.append("SELECT ");
            sql.append("COUNT(AA.facility_id) record_count ");
            sql.append(",AA.health_region ");
            sql.append(",AA.facility_id ");
            sql.append("FROM ");
            sql.append("( ");
            sql.append("SELECT ");

            if ("1".equals(date_type)) {
                sql.append("left(a.record_date,6) as record_month ");
            } else {
                sql.append("left(a.receive_date,6) as record_month ");
                // sql.append("LEFT(COALESCE(NULLIF(a.receive_date, ''), a.create_date), 6) AS
                // record_month ");
            }
            sql.append(",c.health_region ");
            sql.append(",c.facility_id ");
            sql.append(
                    "FROM incd.incdthealthscreeningtbl a left join incd.incdbmunicipalitiestbl c on a.user_district_id=c.t_d_id and a.user_community_id=c.municipality_id ");
            sql.append(",incd.incdbpatientbasictbl b ");
            sql.append("WHERE ");

            sql.append(date_sql);
            sql.append("and a.case_id=b.case_id ");
            sql.append("and c.health_region=:health_region ");
            sql.append("and a.isdc='N' ");

            sql = doGetDashboardConditionSql(category, sql);

            sql.append(")  AS AA ");
            sql.append("group by ");
            sql.append("AA.health_region ");
            sql.append(",AA.facility_id ");
            sql.append(") BB ON D.facility_id=BB.facility_id ");
            sql.append("WHERE D.health_region=:health_region ");
            sql.append("ORDER BY D.seq ");

        } else { // choise wellness_center

            sql.append("SELECT ");
            sql.append("AA.record_month ");
            sql.append(",COUNT(AA.record_month) record_count ");
            sql.append("FROM ");
            sql.append("( ");
            sql.append("SELECT ");
            if ("1".equals(date_type)) {
                sql.append("a.record_date as record_month ");
            } else {
                sql.append("a.receive_date as record_month ");
                // sql.append("COALESCE(NULLIF(a.receive_date, ''), a.create_date) AS
                // record_month ");
            }

            sql.append(
                    "FROM incd.incdthealthscreeningtbl a left join incd.incdbmunicipalitiestbl c on a.user_district_id=c.t_d_id and a.user_community_id=c.municipality_id ");
            sql.append(",incd.incdbpatientbasictbl b ");
            sql.append("WHERE ");
            sql.append(date_sql);
            sql.append("and a.case_id=b.case_id ");

            sql.append("and c.health_region=:health_region ");
            sql.append("and c.facility_id=:wellness_center ");
            sql.append("and a.isdc='N' ");

            sql = doGetDashboardConditionSql(category, sql);

            sql.append(")  AS AA ");
            sql.append("group by AA.record_month ");

        }

        return sql;
    }

    @Override
    public List doQuerReportList(String dataReportClass, HashMap parameterMap) {
        List jdbc_result = new ArrayList();
        String sql = doGetSql(dataReportClass, parameterMap).toString();

        try {

            jdbc_result = namedParameterJdbcTemplate.queryForList(sql, parameterMap);

        } catch (Exception e) {
            log.info("ReportDaoImpl-doQuerReportList:" + e.toString());

        }
        return jdbc_result;
    }

    @Override
    public List doQueryDashboardData(String[] category, HashMap parameterMap) {
        List jdbc_result = new ArrayList();
        /*
         * String health_region = null == parameterMap.get("health_region") ? ""
         * : parameterMap.get("health_region").toString();
         * String wellness_center = null == parameterMap.get("wellness_center") ? ""
         * : parameterMap.get("wellness_center").toString();
         * String start_date = parameterMap.get("start_date").toString();
         * String end_date = parameterMap.get("end_date").toString();
         *
         * String date_type = null == parameterMap.get("date_type") ? ""
         * : parameterMap.get("date_type").toString();
         *
         * parameterMap.put("start_date", start_date);
         * parameterMap.put("end_date", end_date);
         */
        String sql = doGetDashboardSql(category, parameterMap).toString();

        try {
            jdbc_result = namedParameterJdbcTemplate.queryForList(sql, parameterMap);

        } catch (Exception e) {
            log.info("ReportDaoImpl-doQueryDashboardData:" + e.toString());

        }

        return jdbc_result;
    }

    @Override
    public int saveUseLog(String use_class, String report_no, String username, String ip) {
        int dataCount = 0;
        StringBuffer sql = new StringBuffer();

        try {
            sql.append(
                    "insert into incd.incdtreportuselogtbl (timestamp,user_class,report_no,IP,use_date,use_time,use_username) VALUES (?,?,?,?,?,?,?) ");
            dataCount = jdbcTemplate.update(sql.toString(), new Object[] { System.currentTimeMillis(), use_class,
                    report_no, ip, TimeUtility.createDate(), TimeUtility.createTime6(), username });
        } catch (Exception e) {
            log.info("ReportDaoImpl-saveUseLog:" + e.toString() + " (data:" + TimeUtility.createDate() + " ,time:"
                    + TimeUtility.createTime6() + ", username:" + username + " ,ip: " + ip + " )");
        }
        return dataCount;
    }

}
