package com.slc.incd.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.slc.incd.entity.line.LineUserMapping;
import com.slc.incd.repository.LineUserMappingRepository;
import com.slc.incd.repository.PatientBasicRepository;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LineWebhookServiceTest {

    @Mock
    private GeminiService geminiService;

    @Mock
    private HealthDataService healthDataService;

    @Mock
    private LineUserMappingRepository lineUserMappingRepository;

    @Mock
    private PatientBasicRepository patientBasicRepository;

    @InjectMocks
    private LineWebhookService lineWebhookService;

    private MockedStatic<HttpClient> mockedHttpClient;

    @BeforeEach
    @SuppressWarnings("rawtypes")
    void stubHttpClient() throws Exception {
        HttpClient mockClient = mock(HttpClient.class);
        HttpResponse mockResponse = mock(HttpResponse.class);

        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{\"displayName\":\"Test User\"}");

        doReturn(mockResponse).when(mockClient).send(any(), any());

        mockedHttpClient = mockStatic(HttpClient.class);
        mockedHttpClient.when(HttpClient::newHttpClient).thenReturn(mockClient);
    }

    @AfterEach
    void closeHttpClient() {
        mockedHttpClient.close();
    }

    // LINE webhook JSON body builder
    private String buildWebhookBody(String replyToken, String messageType, String text, String userId) {
        return """
                {"events":[{"replyToken":"%s","message":{"type":"%s","text":"%s"},"source":{"userId":"%s"}}]}
                """.formatted(replyToken, messageType, text, userId);
    }

    @Test
    void handleWebhook_emptyEvents_noInteractions() throws Exception {
        lineWebhookService.handleWebhook("{\"events\":[]}");
        verifyNoInteractions(lineUserMappingRepository, healthDataService, geminiService);
    }

    @Test
    void handleWebhook_nonTextMessage_noServiceInteractions() throws Exception {
        String body = """
                {"events":[{"replyToken":"tok","message":{"type":"image"},"source":{"userId":"U1"}}]}
                """;
        lineWebhookService.handleWebhook(body);
        verifyNoInteractions(lineUserMappingRepository, healthDataService, geminiService);
    }

    @Test
    void handleWebhook_bindingKeyword_promptsForCaseId() throws Exception {
        // "綁定帳號" just sends a reply prompt — no repo/service calls expected
        String body = buildWebhookBody("tok", "text", "綁定帳號", "U1");
        lineWebhookService.handleWebhook(body);
        verifyNoInteractions(lineUserMappingRepository, healthDataService, geminiService);
    }

    @Test
    void handleWebhook_bindCaseNewUser_savesMapping() throws Exception {
        when(lineUserMappingRepository.findMappingByLineUserId("U1")).thenReturn(null);
        when(patientBasicRepository.countByCaseId("CASE0001")).thenReturn(1);
        when(lineUserMappingRepository.save(any(LineUserMapping.class))).thenReturn(new LineUserMapping());

        String body = buildWebhookBody("tok", "text", "綁定 CASE0001", "U1");
        lineWebhookService.handleWebhook(body);

        verify(lineUserMappingRepository).findMappingByLineUserId("U1");
        verify(patientBasicRepository).countByCaseId("CASE0001");
        verify(lineUserMappingRepository).save(any(LineUserMapping.class));
    }

    @Test
    void handleWebhook_bindCaseAlreadyBound_doesNotSave() throws Exception {
        LineUserMapping existing = new LineUserMapping();
        existing.setCaseId("CASE0001");
        when(lineUserMappingRepository.findMappingByLineUserId("U1")).thenReturn(existing);

        String body = buildWebhookBody("tok", "text", "綁定 CASE0002", "U1");
        lineWebhookService.handleWebhook(body);

        verify(lineUserMappingRepository).findMappingByLineUserId("U1");
        verify(lineUserMappingRepository, never()).save(any());
    }

    @Test
    void handleWebhook_healthSummary_callsHealthDataService() throws Exception {
        when(healthDataService.buildHealthSummaryByLineUserId("U1")).thenReturn("健康摘要內容");

        String body = buildWebhookBody("tok", "text", "健康摘要", "U1");
        lineWebhookService.handleWebhook(body);

        verify(healthDataService).buildHealthSummaryByLineUserId("U1");
    }

    @Test
    void handleWebhook_healthQuestion_callsGeminiWithContext() throws Exception {
        when(healthDataService.buildHealthContextByLineUserId("U1")).thenReturn("健康資料");
        when(geminiService.askGeminiWithHealthContext(anyString(), eq("健康資料"))).thenReturn("AI回覆");

        String body = buildWebhookBody("tok", "text", "我的血壓正常嗎", "U1");
        lineWebhookService.handleWebhook(body);

        verify(healthDataService).buildHealthContextByLineUserId("U1");
        verify(geminiService).askGeminiWithHealthContext(anyString(), eq("健康資料"));
    }

    @Test
    void handleWebhook_healthQuestionNoMapping_doesNotCallGemini() throws Exception {
        when(healthDataService.buildHealthContextByLineUserId("U1")).thenReturn(null);

        String body = buildWebhookBody("tok", "text", "我的血壓正常嗎", "U1");
        lineWebhookService.handleWebhook(body);

        verify(healthDataService).buildHealthContextByLineUserId("U1");
        verifyNoInteractions(geminiService);
    }

    @Test
    void handleWebhook_nonHealthQuestion_doesNotCallAnyService() throws Exception {
        String body = buildWebhookBody("tok", "text", "今天天氣如何", "U1");
        lineWebhookService.handleWebhook(body);
        verifyNoInteractions(healthDataService, geminiService);
    }
}
