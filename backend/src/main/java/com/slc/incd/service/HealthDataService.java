package com.slc.incd.service;

import com.slc.incd.entity.line.LineUserMapping;
import com.slc.incd.repository.LineUserMappingRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class HealthDataService {

    @Autowired
    private LineUserMappingRepository lineUserMappingRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public String buildHealthContextByLineUserId(String lineUserId) {

        LineUserMapping mapping = lineUserMappingRepository.findMappingByLineUserId(lineUserId);

        System.out.println("===== BUILD HEALTH CONTEXT: MAPPING =====");
        System.out.println("lineUserId = " + lineUserId);
        System.out.println(mapping == null ? "mapping is null" : "caseId = " + mapping.getCaseId());

        if (mapping == null) {
            return null;
        }

        String caseId = mapping.getCaseId();

        Map<String, Object> record = findLatestHealthRecordByCaseId(caseId);

        System.out.println("===== BUILD HEALTH CONTEXT: RECORD =====");
        System.out.println(record == null ? "record is null" : "record found = " + record);

        if (record == null) {
            return "此使用者已綁定代碼：" + caseId + "，但目前查無健康篩檢資料。";
        }

        String healthContext = """
                使用者健康資料：
                個案代碼：%s
                報告編號：%s
                年齡：%s
                身高：%s cm
                體重：%s kg
                BMI：%s
                腰圍：%s cm
                收縮壓：%s mmHg
                舒張壓：%s mmHg
                脈搏：%s
                隨機血糖：%s
                空腹血糖：%s
                總膽固醇：%s
                HbA1c：%s
                尿蛋白：%s
                心血管風險分數：%s
                糖尿病風險分數：%s
                """.formatted(
                value(record, "case_id"),
                value(record, "report_no"),
                value(record, "age"),
                value(record, "height"),
                value(record, "weight"),
                value(record, "bmi"),
                value(record, "waist_circum"),
                value(record, "sbp"),
                value(record, "dbp"),
                value(record, "pulse"),
                value(record, "rbs"),
                value(record, "fbs"),
                value(record, "cholesterol"),
                value(record, "hba1c"),
                value(record, "protein"),
                value(record, "cv_risk_score"),
                value(record, "dm_risk_score"));

        System.out.println("===== BUILD HEALTH CONTEXT =====");
        System.out.println("lineUserId = " + lineUserId);
        System.out.println("caseId = " + caseId);
        System.out.println("healthContext = " + healthContext);

        return healthContext;
    }

    public String buildHealthSummaryByLineUserId(String lineUserId) {

        LineUserMapping mapping = lineUserMappingRepository.findMappingByLineUserId(lineUserId);

        System.out.println("===== BUILD HEALTH SUMMARY: MAPPING =====");
        System.out.println("lineUserId = " + lineUserId);
        System.out.println(mapping == null ? "mapping is null" : "caseId = " + mapping.getCaseId());

        if (mapping == null) {
            return "您尚未綁定健康資料，請先輸入：綁定 CASE0001";
        }

        String caseId = mapping.getCaseId();

        Map<String, Object> record = findLatestHealthRecordByCaseId(caseId);

        System.out.println("===== BUILD HEALTH SUMMARY: RECORD =====");
        System.out.println(record == null ? "record is null" : "record found = " + record);

        if (record == null) {
            return "您已綁定代碼：" + caseId + "，但目前查無健康篩檢資料。";
        }

        String summary = """
                您的健康摘要如下：

                BMI：%s
                血壓：%s / %s mmHg
                空腹血糖：%s
                HbA1c：%s
                總膽固醇：%s
                心血管風險分數：%s
                糖尿病風險分數：%s

                若想了解改善方式，請點選「AI健康諮詢」。
                """.formatted(
                value(record, "bmi"),
                value(record, "sbp"),
                value(record, "dbp"),
                value(record, "fbs"),
                value(record, "hba1c"),
                value(record, "cholesterol"),
                value(record, "cv_risk_score"),
                value(record, "dm_risk_score"));

        System.out.println("===== BUILD HEALTH SUMMARY =====");
        System.out.println("lineUserId = " + lineUserId);
        System.out.println("caseId = " + caseId);
        System.out.println("summary = " + summary);

        return summary;
    }

    private Map<String, Object> findLatestHealthRecordByCaseId(String caseId) {
        String sql = """
                SELECT
                    case_id,
                    receive_case_id,
                    report_no,
                    age,
                    height,
                    weight,
                    bmi,
                    waist_circum,
                    sbp,
                    dbp,
                    pulse,
                    rbs,
                    fbs,
                    cholesterol,
                    hba1c,
                    protein,
                    cv_risk_score,
                    dm_risk_score,
                    isdc,
                    status
                FROM incd.incdthealthscreeningtbl
                WHERE (case_id = ? OR receive_case_id = ?)
                  AND isdc = false
                  AND status IN (10, 11)
                ORDER BY create_date DESC, create_time DESC, report_no DESC
                LIMIT 1
                """;

        var rows = jdbcTemplate.queryForList(sql, caseId, caseId);

        if (rows.isEmpty()) {
            return null;
        }

        return rows.get(0);
    }

    private String value(Map<String, Object> record, String key) {
        Object v = record.get(key);
        return v == null ? "未提供" : v.toString();
    }
}
