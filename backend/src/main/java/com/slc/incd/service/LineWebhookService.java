package com.slc.incd.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.slc.incd.entity.line.LineUserMapping;
import com.slc.incd.repository.LineUserMappingRepository;
import com.slc.incd.repository.PatientBasicRepository;

@Service
public class LineWebhookService {

    @Value("${line.bot.channel-token}")
    private String channelToken;

    private final GeminiService geminiService;
    private final HealthDataService healthDataService;
    private final LineUserMappingRepository lineUserMappingRepository;
    private final PatientBasicRepository patientBasicRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public LineWebhookService(
            GeminiService geminiService,
            HealthDataService healthDataService,
            LineUserMappingRepository lineUserMappingRepository,
            PatientBasicRepository patientBasicRepository) {
        this.geminiService = geminiService;
        this.healthDataService = healthDataService;
        this.lineUserMappingRepository = lineUserMappingRepository;
        this.patientBasicRepository = patientBasicRepository;
    }

    public void handleWebhook(String body) throws Exception {
        System.out.println("LINE CALLBACK BODY:");
        System.out.println(body);

        JsonNode root = objectMapper.readTree(body);
        JsonNode events = root.get("events");

        if (events == null || !events.isArray() || events.size() == 0) {
            return;
        }

        JsonNode event = events.get(0);
        String replyToken = event.get("replyToken").asText();

        JsonNode message = event.get("message");
        if (message == null || !"text".equals(message.get("type").asText())) {
            return;
        }

        String userText = message.get("text").asText().trim();
        String lineUserId = event.get("source").get("userId").asText();

        System.out.println("===== LINE USER ID =====");
        System.out.println(lineUserId);
        System.out.println("===== USER TEXT =====");
        System.out.println(userText);

        dispatchMessage(lineUserId, replyToken, userText);
    }

    private void dispatchMessage(String lineUserId, String replyToken, String userText) {
        // 1. 綁定帳號：Rich Menu 點選後送出
        if (userText.equals("綁定帳號")) {
            replyToLine(replyToken, "請輸入您的綁定碼，例如：綁定 CASE0001");
            return;
        }

        // 2. 綁定 CASE：支援「綁定 CASE0001」與「綁定CASE0001」
        if (userText.startsWith("綁定")) {
            handleCaseBinding(lineUserId, replyToken, userText);
            return;
        }

        // 3. 健康摘要：一定要放在 Gemini 前面
        if (userText.equals("健康摘要")) {
            handleHealthSummary(lineUserId, replyToken);
            return;
        }

        if (userText.replaceAll("\\s+", "").equals("AI健康諮詢")) {
            replyToLine(replyToken,
                    "請直接輸入您想詢問的健康問題。\n\n" +
                            "例如：\n" +
                            "・我的血壓正常嗎？\n" +
                            "・BMI 需要注意嗎？\n" +
                            "・血糖偏高怎麼辦？");
            return;
        }

        // 個人化衛教提供：直接抓使用者近期健康資料，交給 Gemini 分析慢性病風險
        if (userText.equals("個人化衛教提供")) {
            handlePersonalizedEducation(lineUserId, replyToken);
            return;
        }

        // 4. 非健康問題：不進 Gemini
        if (!isHealthRelatedQuestion(userText)) {
            String aiReply = "這個問題目前不在我的服務範圍內。\n\n" +
                    "我主要協助慢性病與健康篩檢相關問題，例如血壓、血糖、BMI、飲食與運動建議。";
            replyToLine(replyToken, aiReply);
            return;
        }

        // 5. 健康問題：不分一般/個人化，皆送 Gemini 進行分析與回覆
        handleHealthConsultation(lineUserId, replyToken, userText);
    }

    private void handleCaseBinding(String lineUserId, String replyToken, String userText) {
        String caseId = userText.replaceFirst("^綁定", "").trim();

        if (caseId.isEmpty()) {
            replyToLine(replyToken, "請輸入正確的綁定格式，例如：綁定 CASE0001");
            return;
        }

        LineUserMapping mapping = lineUserMappingRepository.findMappingByLineUserId(lineUserId);

        System.out.println("===== CHECK EXISTING MAPPING =====");
        System.out.println(mapping == null ? "mapping is null" : "mapping exists: " + mapping.getCaseId());

        if (mapping != null) {
            replyToLine(replyToken,
                    "此 LINE 帳號已經綁定過，無法重新綁定。\n目前綁定代碼：" + mapping.getCaseId());
            return;
        }

        int caseCount = patientBasicRepository.countByCaseId(caseId);

        System.out.println("===== CHECK CASE ID EXISTS =====");
        System.out.println("caseId = " + caseId);
        System.out.println("caseCount = " + caseCount);

        if (caseCount == 0) {
            replyToLine(replyToken, "查無此個案代碼，請確認 case_id 是否正確。");
            return;
        }

        String displayName = getLineDisplayName(lineUserId);

        System.out.println("===== LINE DISPLAY NAME =====");
        System.out.println(displayName);

        LineUserMapping newMapping = new LineUserMapping();
        newMapping.setLineUserId(lineUserId);
        newMapping.setCaseId(caseId);
        newMapping.setDisplayName(displayName);

        lineUserMappingRepository.save(newMapping);

        replyToLine(replyToken, "綁定成功！之後我會根據您的健康資料提供個人化衛教建議。");
    }

    private void handleHealthSummary(String lineUserId, String replyToken) {
        String summary = healthDataService.buildHealthSummaryByLineUserId(lineUserId);
        replyToLine(replyToken, summary);
    }

    private void handleHealthConsultation(String lineUserId, String replyToken, String userText) {
        String aiReply;
        try {
            LineUserMapping mapping = lineUserMappingRepository.findMappingByLineUserId(lineUserId);
            String caseId = mapping == null ? null : mapping.getCaseId();

            String healthContext = healthDataService.buildHealthContextByLineUserId(lineUserId);

            System.out.println("===== BUILD HEALTH CONTEXT FOR GEMINI =====");
            System.out.println("lineUserId = " + lineUserId);
            System.out.println("caseId = " + caseId);
            System.out.println("userText = " + userText);

            System.out.println("===== HEALTH CONTEXT =====");
            System.out.println(healthContext);

            if (healthContext == null) {
                aiReply = "您尚未綁定健康資料，請先輸入：綁定 CASE0001";
            } else {
                aiReply = geminiService.askGeminiWithHealthContext(userText, healthContext);
            }

            System.out.println("===== GEMINI REPLY =====");
            System.out.println(aiReply);

        } catch (Exception e) {
            System.out.println("===== GEMINI ERROR =====");
            e.printStackTrace();
            aiReply = "目前 AI 健康助理暫時無法回覆，請稍後再試。";
        }

        replyToLine(replyToken, aiReply);
    }

    private void handlePersonalizedEducation(String lineUserId, String replyToken) {
        String aiReply;
        try {
            LineUserMapping mapping = lineUserMappingRepository.findMappingByLineUserId(lineUserId);
            String caseId = mapping == null ? null : mapping.getCaseId();

            String healthContext = healthDataService.buildHealthContextByLineUserId(lineUserId);

            System.out.println("===== PERSONALIZED EDUCATION CASE INFO =====");
            System.out.println("lineUserId = " + lineUserId);
            System.out.println("caseId = " + caseId);

            System.out.println("===== PERSONALIZED EDUCATION: HEALTH CONTEXT =====");
            System.out.println(healthContext);

            if (healthContext == null) {
                aiReply = "您尚未綁定健康資料，請先輸入：綁定 CASE0001";
            } else {
                String prompt = "請根據以下使用者最近的健康數據，分析他/她較可能罹患的慢性病風險（例如糖尿病、高血壓、心血管疾病、慢性腎臟病等），" +
                        "並對每項可能的風險說明可能原因、建議檢查項目與可行的生活型態或飲食建議。回覆要點式、具體且易於理解。\n\n";

                aiReply = geminiService.askGeminiWithHealthContext(prompt, healthContext);
            }

            System.out.println("===== GEMINI PERSONALIZED EDUCATION REPLY =====");
            System.out.println(aiReply);

        } catch (Exception e) {
            System.out.println("===== GEMINI PERSONALIZED EDUCATION ERROR =====");
            e.printStackTrace();
            aiReply = "目前無法提供個人化衛教，請稍後再試。";
        }

        replyToLine(replyToken, aiReply);
    }

    private boolean isHealthRelatedQuestion(String userText) {
        return userText.contains("血壓")
                || userText.contains("血糖")
                || userText.contains("BMI")
                || userText.contains("體重")
                || userText.contains("膽固醇")
                || userText.contains("健康")
                || userText.contains("糖尿病")
                || userText.contains("心血管")
                || userText.contains("慢性病")
                || userText.contains("高血壓")
                || userText.contains("風險")
                || userText.contains("疾病")
                || userText.contains("飲食")
                || userText.contains("運動")
                || userText.contains("正常")
                || userText.contains("偏高")
                || userText.contains("偏低");
    }

    private String getLineDisplayName(String lineUserId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.line.me/v2/bot/profile/" + lineUserId))
                    .header("Authorization", "Bearer " + channelToken)
                    .GET()
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient().send(
                    request,
                    HttpResponse.BodyHandlers.ofString());

            System.out.println("===== LINE PROFILE STATUS =====");
            System.out.println(response.statusCode());

            System.out.println("===== LINE PROFILE BODY =====");
            System.out.println(response.body());

            if (response.statusCode() != 200) {
                return null;
            }

            JsonNode profileJson = objectMapper.readTree(response.body());

            if (profileJson.has("displayName")) {
                return profileJson.get("displayName").asText();
            }

        } catch (Exception e) {
            System.out.println("===== GET LINE DISPLAY NAME ERROR =====");
            e.printStackTrace();
        }

        return null;
    }

    private void replyToLine(String replyToken, String text) {
        try {
            String json = objectMapper.writeValueAsString(
                    objectMapper.createObjectNode()
                            .put("replyToken", replyToken)
                            .set("messages", objectMapper.createArrayNode()
                                    .add(objectMapper.createObjectNode()
                                            .put("type", "text")
                                            .put("text", text))));

            System.out.println("===== LINE REPLY JSON =====");
            System.out.println(json);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.line.me/v2/bot/message/reply"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + channelToken)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient().send(request,
                    HttpResponse.BodyHandlers.ofString());

            System.out.println("===== LINE RESPONSE STATUS =====");
            System.out.println(response.statusCode());

            System.out.println("===== LINE RESPONSE BODY =====");
            System.out.println(response.body());

        } catch (Exception e) {
            System.out.println("===== LINE REPLY ERROR =====");
            e.printStackTrace();
        }
    }
}
