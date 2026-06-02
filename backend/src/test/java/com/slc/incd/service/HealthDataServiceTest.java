package com.slc.incd.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import com.slc.incd.entity.line.LineUserMapping;
import com.slc.incd.repository.LineUserMappingRepository;

@ExtendWith(MockitoExtension.class)
class HealthDataServiceTest {

    @Mock
    private LineUserMappingRepository lineUserMappingRepository;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private HealthDataService healthDataService;

    @Test
    void buildHealthContext_mappingNotFound_returnsNull() {
        when(lineUserMappingRepository.findMappingByLineUserId("U001")).thenReturn(null);

        assertThat(healthDataService.buildHealthContextByLineUserId("U001")).isNull();
    }

    @Test
    void buildHealthContext_recordNotFound_returnsNoDataMessage() {
        LineUserMapping mapping = new LineUserMapping();
        mapping.setCaseId("CASE001");

        when(lineUserMappingRepository.findMappingByLineUserId("U001")).thenReturn(mapping);
        when(jdbcTemplate.queryForList(anyString(), eq("CASE001"), eq("CASE001")))
                .thenReturn(List.of());

        String result = healthDataService.buildHealthContextByLineUserId("U001");

        assertThat(result).contains("CASE001").contains("查無健康篩檢資料");
    }

    @Test
    void buildHealthContext_bothFound_returnsFormattedContext() {
        LineUserMapping mapping = new LineUserMapping();
        mapping.setCaseId("CASE001");

        Map<String, Object> row = new HashMap<>();
        row.put("case_id", "CASE001");
        row.put("report_no", "R001");
        row.put("age", "45");
        row.put("height", "170");
        row.put("weight", "70");
        row.put("bmi", "24.2");
        row.put("waist_circum", "80");
        row.put("sbp", "120");
        row.put("dbp", "80");
        row.put("pulse", "72");
        row.put("rbs", "100");
        row.put("fbs", "90");
        row.put("cholesterol", "200");
        row.put("hba1c", "5.5");
        row.put("protein", "0");
        row.put("cv_risk_score", "LOW");
        row.put("dm_risk_score", "LOW");

        when(lineUserMappingRepository.findMappingByLineUserId("U001")).thenReturn(mapping);
        when(jdbcTemplate.queryForList(anyString(), eq("CASE001"), eq("CASE001")))
                .thenReturn(List.of(row));

        String result = healthDataService.buildHealthContextByLineUserId("U001");

        assertThat(result)
                .contains("45")
                .contains("170")
                .contains("24.2")
                .contains("BMI")
                .contains("年齡")
                .contains("CASE001");
    }

    @Test
    void buildHealthSummary_mappingNotFound_returnsUnboundMessage() {
        when(lineUserMappingRepository.findMappingByLineUserId("U002")).thenReturn(null);

        assertThat(healthDataService.buildHealthSummaryByLineUserId("U002")).contains("尚未綁定");
    }

    @Test
    void buildHealthSummary_recordNotFound_returnsNoDataMessage() {
        LineUserMapping mapping = new LineUserMapping();
        mapping.setCaseId("CASE002");

        when(lineUserMappingRepository.findMappingByLineUserId("U002")).thenReturn(mapping);
        when(jdbcTemplate.queryForList(anyString(), eq("CASE002"), eq("CASE002")))
                .thenReturn(List.of());

        String result = healthDataService.buildHealthSummaryByLineUserId("U002");

        assertThat(result).contains("CASE002").contains("查無");
    }

    @Test
    void buildHealthSummary_bothFound_returnsSummaryWithBmi() {
        LineUserMapping mapping = new LineUserMapping();
        mapping.setCaseId("CASE002");

        Map<String, Object> row = new HashMap<>();
        row.put("case_id", "CASE002");
        row.put("report_no", "R002");
        row.put("bmi", "22.5");
        row.put("sbp", "120");
        row.put("dbp", "80");
        row.put("fbs", "95");
        row.put("hba1c", "5.3");
        row.put("cholesterol", "180");
        row.put("cv_risk_score", "LOW");
        row.put("dm_risk_score", "LOW");

        when(lineUserMappingRepository.findMappingByLineUserId("U002")).thenReturn(mapping);
        when(jdbcTemplate.queryForList(anyString(), eq("CASE002"), eq("CASE002")))
                .thenReturn(List.of(row));

        String result = healthDataService.buildHealthSummaryByLineUserId("U002");

        assertThat(result)
                .contains("BMI")
                .contains("22.5")
                .contains("120")
                .contains("80");
    }
}
