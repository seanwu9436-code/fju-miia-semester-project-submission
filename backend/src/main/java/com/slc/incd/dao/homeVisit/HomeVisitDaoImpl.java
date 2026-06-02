package com.slc.incd.dao.homeVisit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import com.slc.incd.entity.homeVisit.HomeVisitForm;
import com.slc.incd.entity.homeVisit.HomeVisitWound;

@Component
public class HomeVisitDaoImpl implements HomeVisitDao {
    private static final Logger log = LoggerFactory.getLogger("ptlog");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public List<Map<String, Object>> getAllData(String case_id) {
        List<Map<String, Object>> list = new ArrayList();
        String sql = "select * from incd.incdthomevisittbl where case_id=? and isdc=false and status in (10,11) order by record_date DESC, record_time DESC;";
        try {
            list = jdbcTemplate.queryForList(sql.toString(), case_id);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-getAllData:" + e.toString());
        }
        return list;
    }

    @Override
    public List<Map<String, Object>> getWoundListByCaseID(String case_id, boolean limit, int fetch) {
        List<Map<String, Object>> woundList = new ArrayList<>();
        String sql = "SELECT c.record_date, c.record_time, c.wound, d.* FROM\n" +
                "(SELECT a.* FROM incd.incdthomevisittbl a\n" +
                "INNER JOIN incd.incdthomevisitwoundtbl b ON a.report_no=b.report_no AND b.wound_sort=1\n" +
                "WHERE a.case_id=? AND a.wound=true AND a.isdc=false\n" +
                "ORDER BY record_date DESC, record_time DESC " + (limit ? "LIMIT 5 OFFSET ?" : "") + ") c\n" +
                "LEFT JOIN incd.incdthomevisitwoundtbl d ON c.report_no=d.report_no\n" +
                "ORDER BY record_date DESC, record_time DESC, wound_sort;";
        try {
            woundList = limit ? jdbcTemplate.queryForList(sql.toString(), case_id, fetch)
                    : jdbcTemplate.queryForList(sql.toString(), case_id);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-getWoundListByCaseID:" + e.toString());
        }
        return woundList;
    }

    @Override
    public int getWoundCountByCaseID(String case_id) {
        String sql = "SELECT count(1) AS cnt FROM incd.incdthomevisittbl a\n" +
                "INNER JOIN incd.incdthomevisitwoundtbl b ON a.report_no=b.report_no AND b.wound_sort=1\n" +
                "WHERE a.case_id=? AND a.wound=true;";
        try {
            List<Map<String, Object>> woundList = jdbcTemplate.queryForList(sql.toString(), case_id);
            if (!woundList.isEmpty()) {
                return ((Number) woundList.get(0).get("cnt")).intValue();
            }
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-getWoundCountByCaseID:" + e.toString());
        }
        return 0;
    }

    @Override
    public Map<String, Object> getReportData(String report_no) {
        Map<String, Object> dataMap = new LinkedHashMap();
        String sql = "select * from incd.incdthomevisittbl where report_no=?;";
        try {
            dataMap = jdbcTemplate.queryForMap(sql.toString(), report_no);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-getReportData:" + e.toString());
        }
        return dataMap;
    }

    @Override
    public List<HomeVisitWound> getWoundListByReportNo(String report_no) {
        List<HomeVisitWound> woundList = new ArrayList<>();
        String sql = "select case_id as \"CASE_ID\", report_no as \"REPORT_NO\", wound_sort as \"WOUND_SORT\", wound_length as \"WOUND_LENGTH\", wound_width as \"WOUND_WIDTH\", wound_depth as \"WOUND_DEPTH\", coalesce(image_name,'') as \"IMAGE_NAME\" from incd.incdthomevisitwoundtbl where report_no=? order by wound_sort;";
        try {
            List<Map<String, Object>> dataList = jdbcTemplate.queryForList(sql.toString(), report_no);
            for (Map<String, Object> data : dataList) {
                HomeVisitWound wound = new HomeVisitWound();
                wound.setREPORT_NO(data.get("REPORT_NO") != null ? data.get("REPORT_NO").toString() : null);
                wound.setWOUND_SORT(getIntegerFromMap(data, "WOUND_SORT"));
                wound.setWOUND_LENGTH(getDoubleFromMap(data, "WOUND_LENGTH"));
                wound.setWOUND_WIDTH(getDoubleFromMap(data, "WOUND_WIDTH"));
                wound.setWOUND_DEPTH(getDoubleFromMap(data, "WOUND_DEPTH"));
                wound.setIMAGE_NAME(data.get("IMAGE_NAME") != null ? data.get("IMAGE_NAME").toString() : null);
                woundList.add(wound);
            }
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-getWoundListByReportNo:" + e.toString());
        }
        return woundList;
    }

    @Override
    public String getReportNoSerial() {
        String report_no_serial = null;
        String sql = "select nextval('incd.report_no_home_visit_serial');";
        try {
            report_no_serial = jdbcTemplate.queryForObject(sql, String.class);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-getReportNoSerial:" + e.toString());
        }
        return null == report_no_serial ? "" : report_no_serial;
    }

    @Override
    public boolean insertReport(HomeVisitForm homeVisitForm) {
        int updateCount = 0;
        try {
            Map<String, Object> fieldMap = new LinkedHashMap<>();
            fieldMap.put("case_id", homeVisitForm.getCASE_ID());
            fieldMap.put("report_no", homeVisitForm.getREPORT_NO());
            fieldMap.put("record_date", homeVisitForm.getRECORD_DATE());
            fieldMap.put("record_time", homeVisitForm.getRECORD_TIME());
            fieldMap.put("age", homeVisitForm.getAGE());
            fieldMap.put("feeling", homeVisitForm.getFEELING());
            fieldMap.put("sbp", homeVisitForm.getSBP());
            fieldMap.put("dbp", homeVisitForm.getDBP());
            fieldMap.put("rbs", homeVisitForm.getRBS());
            fieldMap.put("fbs", homeVisitForm.getFBS());
            fieldMap.put("spo2", homeVisitForm.getSPO2());
            fieldMap.put("temperature", homeVisitForm.getTEMPERATURE());
            fieldMap.put("pulse", homeVisitForm.getPULSE());
            fieldMap.put("respiration", homeVisitForm.getRESPIRATION());
            fieldMap.put("medical_condition", homeVisitForm.isMEDICAL_CONDITION());
            fieldMap.put("medical_other_mental", homeVisitForm.isMEDICAL_OTHER_MENTAL());
            fieldMap.put("medical_other_kidney", homeVisitForm.isMEDICAL_OTHER_KIDNEY());
            fieldMap.put("medical_other_heart", homeVisitForm.isMEDICAL_OTHER_HEART());
            fieldMap.put("medical_other_copd", homeVisitForm.isMEDICAL_OTHER_COPD());
            fieldMap.put("medication", homeVisitForm.isMEDICATION());
            fieldMap.put("medication_yes", homeVisitForm.isMEDICATION_YES());
            fieldMap.put("medication_yes_freq", homeVisitForm.getMEDICATION_YES_FREQ());
            fieldMap.put("exercise", homeVisitForm.isEXERCISE());
            fieldMap.put("exercise_freq", homeVisitForm.getEXERCISE_FREQ());
            fieldMap.put("rda_food_fv", homeVisitForm.getRDA_FOOD_FV());
            fieldMap.put("rda_food_sd", homeVisitForm.getRDA_FOOD_SD());
            fieldMap.put("drink", homeVisitForm.isDRINK());
            fieldMap.put("drink_quit", homeVisitForm.isDRINK_QUIT());
            fieldMap.put("drink_social", homeVisitForm.isDRINK_SOCIAL());
            fieldMap.put("drink_freq", homeVisitForm.getDRINK_FREQ());
            fieldMap.put("drink_help_quit", homeVisitForm.isDRINK_HELP_QUIT());
            fieldMap.put("wound", homeVisitForm.isWOUND());
            fieldMap.put("dressing", homeVisitForm.isDRESSING());
            fieldMap.put("footcare_assessment", homeVisitForm.isFOOTCARE_ASSESSMENT());
            fieldMap.put("footcare_education", homeVisitForm.isFOOTCARE_EDUCATION());
            fieldMap.put("footcare_refer", homeVisitForm.isFOOTCARE_REFER());
            fieldMap.put("education_medication", homeVisitForm.isEDUCATION_MEDICATION());
            fieldMap.put("education_exercise", homeVisitForm.isEDUCATION_EXERCISE());
            fieldMap.put("education_nutrition", homeVisitForm.isEDUCATION_NUTRITION());
            fieldMap.put("education_demonstration", homeVisitForm.isEDUCATION_DEMONSTRATION());
            fieldMap.put("referral", homeVisitForm.isREFERRAL());
            fieldMap.put("referral_date", homeVisitForm.getREFERRAL_DATE());
            fieldMap.put("remark", homeVisitForm.getREMARK());
            fieldMap.put("user_district_id", homeVisitForm.getUSER_DISTRICT_ID());
            fieldMap.put("user_community_id", homeVisitForm.getUSER_COMMUNITY_ID());
            fieldMap.put("device_name", homeVisitForm.getDEVICE_NAME());
            fieldMap.put("status", homeVisitForm.getSTATUS());
            fieldMap.put("create_date", homeVisitForm.getCREATE_DATE());
            fieldMap.put("create_time", homeVisitForm.getCREATE_TIME());
            fieldMap.put("create_username", homeVisitForm.getCREATE_USERNAME());
            fieldMap.put("modify_date", homeVisitForm.getMODIFY_DATE());
            fieldMap.put("modify_time", homeVisitForm.getMODIFY_TIME());
            fieldMap.put("modify_username", homeVisitForm.getMODIFY_USERNAME());
            fieldMap.put("isdc", homeVisitForm.isISDC());
            fieldMap.put("dc_date", homeVisitForm.getDC_DATE());
            fieldMap.put("dc_time", homeVisitForm.getDC_TIME());
            fieldMap.put("dc_username", homeVisitForm.getDC_USERNAME());

            List<String> columns = new ArrayList<>();
            List<String> values = new ArrayList<>();
            MapSqlParameterSource parameters = new MapSqlParameterSource();

            fieldMap.forEach((key, value) -> {
                columns.add(key);
                values.add(":" + key);
                parameters.addValue(key, value);
            });

            String sql = String.format(
                    "INSERT INTO incd.incdthomevisittbl (%s) VALUES (%s);",
                    String.join(", ", columns),
                    String.join(", ", values));

            updateCount = namedParameterJdbcTemplate.update(sql, parameters);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-insertReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public boolean insertLogReport(Map<String, Object> recordMap) {
        int updateCount = 0;
        try {
            List<String> columns = new ArrayList<>();
            List<String> values = new ArrayList<>();
            MapSqlParameterSource parameters = new MapSqlParameterSource();

            recordMap.forEach((key, value) -> {
                columns.add(key);
                values.add(":" + key);
                parameters.addValue(key, value);
            });

            String sql = String.format(
                    "INSERT INTO incd.incdthomevisitlogtbl (%s) VALUES (%s);",
                    String.join(", ", columns),
                    String.join(", ", values));

            updateCount = namedParameterJdbcTemplate.update(sql, parameters);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-insertLogReport:" + e.toString());
            updateCount = 0;
        }

        return updateCount > 0;
    }

    @Override
    public boolean insertLogReport(String report_no) {
        int updateCount = 0;
        try {
            String sql = "INSERT INTO incd.incdthomevisitlogtbl SELECT CURRENT_TIMESTAMP,* FROM incd.incdthomevisittbl where report_no=?;";
            updateCount = jdbcTemplate.update(sql, report_no);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-insertLogReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public boolean updateReport(HomeVisitForm homeVisitForm) {
        int updateCount = 0;
        try {
            Map<String, Object> fieldMap = new LinkedHashMap<>();
            fieldMap.put("record_date", homeVisitForm.getRECORD_DATE());
            fieldMap.put("record_time", homeVisitForm.getRECORD_TIME());
            fieldMap.put("age", homeVisitForm.getAGE());
            fieldMap.put("feeling", homeVisitForm.getFEELING());
            fieldMap.put("sbp", homeVisitForm.getSBP());
            fieldMap.put("dbp", homeVisitForm.getDBP());
            fieldMap.put("rbs", homeVisitForm.getRBS());
            fieldMap.put("fbs", homeVisitForm.getFBS());
            fieldMap.put("spo2", homeVisitForm.getSPO2());
            fieldMap.put("temperature", homeVisitForm.getTEMPERATURE());
            fieldMap.put("pulse", homeVisitForm.getPULSE());
            fieldMap.put("respiration", homeVisitForm.getRESPIRATION());
            fieldMap.put("medical_condition", homeVisitForm.isMEDICAL_CONDITION());
            fieldMap.put("medical_other_mental", homeVisitForm.isMEDICAL_OTHER_MENTAL());
            fieldMap.put("medical_other_kidney", homeVisitForm.isMEDICAL_OTHER_KIDNEY());
            fieldMap.put("medical_other_heart", homeVisitForm.isMEDICAL_OTHER_HEART());
            fieldMap.put("medical_other_copd", homeVisitForm.isMEDICAL_OTHER_COPD());
            fieldMap.put("medication", homeVisitForm.isMEDICATION());
            fieldMap.put("medication_yes", homeVisitForm.isMEDICATION_YES());
            fieldMap.put("medication_yes_freq", homeVisitForm.getMEDICATION_YES_FREQ());
            fieldMap.put("exercise", homeVisitForm.isEXERCISE());
            fieldMap.put("exercise_freq", homeVisitForm.getEXERCISE_FREQ());
            fieldMap.put("rda_food_fv", homeVisitForm.getRDA_FOOD_FV());
            fieldMap.put("rda_food_sd", homeVisitForm.getRDA_FOOD_SD());
            fieldMap.put("drink", homeVisitForm.isDRINK());
            fieldMap.put("drink_quit", homeVisitForm.isDRINK_QUIT());
            fieldMap.put("drink_social", homeVisitForm.isDRINK_SOCIAL());
            fieldMap.put("drink_freq", homeVisitForm.getDRINK_FREQ());
            fieldMap.put("drink_help_quit", homeVisitForm.isDRINK_HELP_QUIT());
            fieldMap.put("wound", homeVisitForm.isWOUND());
            fieldMap.put("dressing", homeVisitForm.isDRESSING());
            fieldMap.put("footcare_assessment", homeVisitForm.isFOOTCARE_ASSESSMENT());
            fieldMap.put("footcare_education", homeVisitForm.isFOOTCARE_EDUCATION());
            fieldMap.put("footcare_refer", homeVisitForm.isFOOTCARE_REFER());
            fieldMap.put("education_medication", homeVisitForm.isEDUCATION_MEDICATION());
            fieldMap.put("education_exercise", homeVisitForm.isEDUCATION_EXERCISE());
            fieldMap.put("education_nutrition", homeVisitForm.isEDUCATION_NUTRITION());
            fieldMap.put("education_demonstration", homeVisitForm.isEDUCATION_DEMONSTRATION());
            fieldMap.put("referral", homeVisitForm.isREFERRAL());
            fieldMap.put("referral_date", homeVisitForm.getREFERRAL_DATE());
            fieldMap.put("remark", homeVisitForm.getREMARK());
            fieldMap.put("device_name", homeVisitForm.getDEVICE_NAME());
            fieldMap.put("status", homeVisitForm.getSTATUS());
            fieldMap.put("modify_date", homeVisitForm.getMODIFY_DATE());
            fieldMap.put("modify_time", homeVisitForm.getMODIFY_TIME());
            fieldMap.put("modify_username", homeVisitForm.getMODIFY_USERNAME());
            fieldMap.put("isdc", homeVisitForm.isISDC());
            fieldMap.put("dc_date", homeVisitForm.getDC_DATE());
            fieldMap.put("dc_time", homeVisitForm.getDC_TIME());
            fieldMap.put("dc_username", homeVisitForm.getDC_USERNAME());

            List<String> setClauses = new ArrayList<>();
            MapSqlParameterSource parameters = new MapSqlParameterSource();
            parameters.addValue("report_no", homeVisitForm.getREPORT_NO());
            for (Map.Entry<String, Object> entry : fieldMap.entrySet()) {
                setClauses.add(entry.getKey() + " = :" + entry.getKey());
                parameters.addValue(entry.getKey(), entry.getValue());
            }

            StringBuilder sqlBuilder = new StringBuilder("UPDATE incd.incdthomevisittbl SET ");
            sqlBuilder.append(String.join(", ", setClauses));
            sqlBuilder.append(" WHERE report_no = :report_no");

            updateCount = namedParameterJdbcTemplate.update(sqlBuilder.toString(), parameters);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-updateReport:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public boolean insertUpdateWound(HomeVisitWound homeVisitWound) {
        int updateCount = 0;
        try {
            Map<String, Object> fieldMap = new LinkedHashMap<>();
            fieldMap.put("case_id", homeVisitWound.getCASE_ID());
            fieldMap.put("report_no", homeVisitWound.getREPORT_NO());
            fieldMap.put("wound_sort", homeVisitWound.getWOUND_SORT());
            fieldMap.put("wound_length", homeVisitWound.getWOUND_LENGTH());
            fieldMap.put("wound_width", homeVisitWound.getWOUND_WIDTH());
            fieldMap.put("wound_depth", homeVisitWound.getWOUND_DEPTH());
            fieldMap.put("image_name", homeVisitWound.getIMAGE_NAME());

            List<String> conflictKeys = Arrays.asList("case_id", "report_no", "wound_sort");
            List<String> columns = new ArrayList<>();
            List<String> valuePlaceholders = new ArrayList<>();
            List<String> updates = new ArrayList<>();
            MapSqlParameterSource parameters = new MapSqlParameterSource();

            for (Map.Entry<String, Object> entry : fieldMap.entrySet()) {
                String key = entry.getKey();
                columns.add(key);
                valuePlaceholders.add(":" + key);
                parameters.addValue(key, entry.getValue());
                if (!conflictKeys.contains(key)) {
                    updates.add(String.format("%s = EXCLUDED.%s", key, key));
                }
            }

            String sql = String.format(
                    "INSERT INTO incd.incdthomevisitwoundtbl (%s) VALUES (%s) ON CONFLICT (%s) DO UPDATE SET %s;",
                    String.join(", ", columns),
                    String.join(", ", valuePlaceholders),
                    String.join(", ", conflictKeys),
                    String.join(", ", updates));

            updateCount = namedParameterJdbcTemplate.update(sql, parameters);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-renewWound:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public boolean insertLogWound(String report_no) {
        // ignore image_name
        try {
            String sql = "INSERT INTO incd.incdthomevisitwoundlogtbl \n" +
                    "SELECT CURRENT_TIMESTAMP,case_id,report_no,wound_sort,wound_length,wound_width,wound_depth FROM incd.incdthomevisitwoundtbl WHERE report_no=?";
            jdbcTemplate.update(sql, report_no);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-insertLogWound:" + e.toString());
            return false;
        }
        return true;
    }

    @Override
    public boolean deleteData(String username, String report_no) {
        int updateCount = 0;
        try {
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("UPDATE incd.incdthomevisittbl SET isdc=?,dc_username=?");
            sqlBuilder.append(",dc_date=CURRENT_DATE");
            sqlBuilder.append(",dc_time=CURRENT_TIME");
            sqlBuilder.append(" WHERE report_no=?");

            updateCount = jdbcTemplate.update(sqlBuilder.toString(), true, username, report_no);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-deleteData:" + e.toString());
            updateCount = 0;
        }
        return updateCount > 0;
    }

    @Override
    public void deleteWound(String report_no, int max_wound_sort) {
        try {
            String sql = "delete from incd.incdthomevisitwoundtbl where report_no=? and wound_sort>?";
            jdbcTemplate.update(sql, report_no, max_wound_sort);
        } catch (Exception e) {
            log.error("HomeVisitDaoImpl-deleteWound:" + e.toString());
        }
    }

    private Integer getIntegerFromMap(Map<String, Object> data, String key) {
        Object value = data.get(key);
        if (value != null && !value.toString().isEmpty()) {
            return Integer.valueOf(value.toString());
        }
        return null;
    }

    private Double getDoubleFromMap(Map<String, Object> data, String key) {
        Object value = data.get(key);
        if (value != null && !value.toString().isEmpty()) {
            return Double.valueOf(value.toString());
        }
        return null;
    }
}
