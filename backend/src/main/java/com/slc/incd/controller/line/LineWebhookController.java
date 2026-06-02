package com.slc.incd.controller.line;

import com.slc.incd.service.LineWebhookService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@RestController
public class LineWebhookController {

    private final LineWebhookService lineWebhookService;

    @Value("${line.bot.channel-secret}")
    private String channelSecret;

    public LineWebhookController(LineWebhookService lineWebhookService) {
        this.lineWebhookService = lineWebhookService;
    }

    @PostMapping("/callback")
    public ResponseEntity<String> callback(
            @RequestHeader(value = "X-Line-Signature", required = false) String signature,
            @RequestBody String body) {

        if (signature == null || !validateSignature(body, signature)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid signature");
        }

        try {
            lineWebhookService.handleWebhook(body);
        } catch (Exception e) {
            System.out.println("Error processing LINE webhook callback:");
            e.printStackTrace();
        }
        return ResponseEntity.ok("OK");
    }

    private boolean validateSignature(String body, String signature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec key = new SecretKeySpec(
                    channelSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(key);
            byte[] hash = mac.doFinal(body.getBytes(StandardCharsets.UTF_8));
            String expected = Base64.getEncoder().encodeToString(hash);
            return expected.equals(signature);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
