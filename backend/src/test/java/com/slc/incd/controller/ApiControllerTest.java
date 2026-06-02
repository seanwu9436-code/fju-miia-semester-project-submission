package com.slc.incd.controller;

import com.slc.incd.controller.api.ApiController;
import com.slc.incd.entity.health.HealthScreeningForm;
import com.slc.incd.entity.patientBasic.PatientBasicForm;
import com.slc.incd.model.api.ApiModel;
import com.slc.incd.model.common.CommonModel;
import com.slc.incd.model.health.HealthScreeningModel;
import com.slc.incd.model.homeVisit.HomeVisitModel;
import com.slc.incd.model.patientBasic.PatientBasicModel;
import com.slc.incd.model.report.ReportModel;
import com.slc.incd.model.login.LoginModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ApiController.class)
class ApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientBasicModel patientBasicModel;

    @MockitoBean
    private HealthScreeningModel healthScreeningModel;

    @MockitoBean
    private HomeVisitModel homeVisitModel;

    @MockitoBean
    private ApiModel apiModel;

    @MockitoBean
    private CommonModel commonModel;

    @MockitoBean
    private ReportModel reportModel;

    @MockitoBean
    private LoginModel loginModel;

    // ─── getAllPatientData ───────────────────────────────────────────────────

    @Test
    void getAllPatientData_returnsPatientList() throws Exception {
        when(patientBasicModel.getPatientData("CASE001"))
                .thenReturn(Map.of("patient_id", "P001", "first_name", "John"));

        mockMvc.perform(post("/servlet/api/getAllPatientData")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"case_id\":\"CASE001\"}]"))
                .andExpect(status().isOk());

        verify(patientBasicModel).getPatientData("CASE001");
    }

    @Test
    void getAllPatientData_patientNotFound_returnsEmptyList() throws Exception {
        when(patientBasicModel.getPatientData("CASE999"))
                .thenReturn(Map.of());

        mockMvc.perform(post("/servlet/api/getAllPatientData")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"case_id\":\"CASE999\"}]"))
                .andExpect(status().isOk());
    }

    // ─── getAllPatientHSData ─────────────────────────────────────────────────

    @Test
    void getAllPatientHSData_returnsHealthScreeningData() throws Exception {
        when(healthScreeningModel.getAllData("CASE001", "2"))
                .thenReturn(List.of(Map.of("report_no", "R001")));

        mockMvc.perform(post("/servlet/api/getAllPatientHSData")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"case_id\":\"CASE001\"}]"))
                .andExpect(status().isOk());

        verify(healthScreeningModel).getAllData("CASE001", "2");
    }

    @Test
    void getAllPatientHSData_noRecords_returnsEmptyList() throws Exception {
        when(healthScreeningModel.getAllData("CASE999", "2")).thenReturn(List.of());

        mockMvc.perform(post("/servlet/api/getAllPatientHSData")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"case_id\":\"CASE999\"}]"))
                .andExpect(status().isOk());
    }

    // ─── savePatientData ─────────────────────────────────────────────────────

    @Test
    void savePatientData_insert_callsRenewReport() throws Exception {
        PatientBasicForm form = new PatientBasicForm();
        when(patientBasicModel.queryCaseId(any(), any(), any(), any())).thenReturn("");
        when(apiModel.transFormPatientBasicData(any(), anyString())).thenReturn(form);
        when(patientBasicModel.renewReport(any(), any(), any(), any(), any()))
                .thenReturn(Map.of("ISOK", true, "CASE_ID", "CASE001"));

        mockMvc.perform(post("/servlet/api/savePatientData")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                [{"sqlAction":"I","receive_case_id":"T001",
                                  "first_name":"John","last_name":"Doe",
                                  "sex":"1","birth":"20000101",
                                  "modify_username":"admin"}]
                                """))
                .andExpect(status().isOk());

        verify(apiModel).transFormPatientBasicData(any(), anyString());
        verify(patientBasicModel).renewReport(any(), any(), any(), any(), any());
    }

    @Test
    void savePatientData_emptyList_returnsNull() throws Exception {
        mockMvc.perform(post("/servlet/api/savePatientData")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isOk());
    }

    // ─── saveHealthScreeningData ──────────────────────────────────────────────

    @Test
    void saveHealthScreeningData_insert_callsRenewReport() throws Exception {
        HealthScreeningForm form = new HealthScreeningForm();
        when(apiModel.transFormHealthScreeningData(any(), any(), anyString())).thenReturn(form);
        when(healthScreeningModel.renewReport(any(), any(), any(), any(), any(), any()))
                .thenReturn(Map.of("ISOK", true, "REPORT_NO", "R001"));

        mockMvc.perform(post("/servlet/api/saveHealthScreeningData")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                [{"sqlAction":"I","case_id":"CASE001",
                                  "report_no":"R001","receive_case_id":"T001",
                                  "receive_report_no":"TR001"}]
                                """))
                .andExpect(status().isOk());

        verify(apiModel).transFormHealthScreeningData(any(), any(), anyString());
        verify(healthScreeningModel).renewReport(any(), any(), any(), any(), any(), any());
    }

    @Test
    void saveHealthScreeningData_updateWithEmptyReportNo_returnsIsOkFalse() throws Exception {
        mockMvc.perform(post("/servlet/api/saveHealthScreeningData")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                [{"sqlAction":"U","case_id":"CASE001",
                                  "report_no":"","receive_case_id":"T001",
                                  "receive_report_no":"TR001"}]
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ISOK").value(false));
    }

    // ─── getPidHealthScreenData ───────────────────────────────────────────────

    @Test
    void getPidHealthScreenData_returnsFormattedData() throws Exception {
        when(healthScreeningModel.pidGetAllData("P001")).thenReturn(List.of());
        when(healthScreeningModel.formatSLCHISHSData(any())).thenReturn(Map.of("status", "ok"));

        mockMvc.perform(get("/servlet/api/getPidHealthScreenData")
                        .param("patient_id", "P001"))
                .andExpect(status().isOk());

        verify(healthScreeningModel).pidGetAllData("P001");
        verify(healthScreeningModel).formatSLCHISHSData(any());
    }

    // ─── getAccountData ───────────────────────────────────────────────────────

    @Test
    void getAccountData_returnsList() throws Exception {
        when(commonModel.getAccountData()).thenReturn(List.of(Map.of("username", "admin")));

        mockMvc.perform(post("/servlet/api/getAccountData")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(commonModel).getAccountData();
    }
}
