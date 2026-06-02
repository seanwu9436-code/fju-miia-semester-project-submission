package com.slc.incd.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    public String askGemini(String userMessage) {

        Client client = Client.builder()
                .apiKey(apiKey)
                .build();

        String prompt = """
                你是慢性病衛教助理。請用繁體中文，50字內回答。
                不可診斷疾病，只能提供一般衛教與就醫提醒。

                使用者問題：
                """ + userMessage;

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-2.5-flash",
                        prompt,
                        null
                );

        return response.text();
    }

    public String askGeminiWithHealthContext(String userMessage, String healthContext) {

        Client client = Client.builder()
                .apiKey(apiKey)
                .build();

        String prompt = """
                你是一位慢性病健康衛教助理。

                請根據「使用者健康資料」與「使用者問題」回答。
                規則：
                1. 使用繁體中文。
                2. 回答要簡短、清楚，適合 LINE 閱讀。
                3. 不可以直接診斷疾病。
                4. 不可以說使用者一定罹患某種疾病。
                5. 可以根據數值提醒偏高、偏低或需要注意。
                6. 如果血壓、血糖或其他數值明顯異常，請提醒使用者回診或諮詢醫師。
                7. 請優先根據使用者健康資料回答。

                使用者健康資料：
                %s

                使用者問題：
                %s
                """.formatted(healthContext, userMessage);

        GenerateContentResponse response =
                client.models.generateContent(
                        "gemini-2.5-flash",
                        prompt,
                        null
                );

        return response.text();
    }
}
