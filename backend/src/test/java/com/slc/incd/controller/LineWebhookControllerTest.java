package com.slc.incd.controller;

import com.slc.incd.controller.line.LineWebhookController;
import com.slc.incd.security.JwtTokenProvider;
import com.slc.incd.service.LineWebhookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LineWebhookController.class)
@ActiveProfiles("test")
class LineWebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private LineWebhookService lineWebhookService;

    // channel-secret in application-test.properties
    private static final String TEST_CHANNEL_SECRET = "test-secret";

    private String computeSignature(String body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(TEST_CHANNEL_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return Base64.getEncoder().encodeToString(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void callback_validBody_returns200AndOk() throws Exception {
        String body = "{\"events\":[]}";
        doNothing().when(lineWebhookService).handleWebhook(anyString());

        mockMvc.perform(post("/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Line-Signature", computeSignature(body))
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));

        verify(lineWebhookService).handleWebhook(body);
    }

    @Test
    void callback_serviceThrows_stillReturns200AndOk() throws Exception {
        String body = "{\"events\":[]}";
        doThrow(new RuntimeException("service error"))
                .when(lineWebhookService).handleWebhook(anyString());

        mockMvc.perform(post("/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Line-Signature", computeSignature(body))
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }

    @Test
    void callback_missingSignature_returns401() throws Exception {
        mockMvc.perform(post("/callback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }
}
