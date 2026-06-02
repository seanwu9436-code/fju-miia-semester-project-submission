package com.slc.incd.controller.api;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.slc.incd.service.GoogleAuthService;

@RestController
public class GoogleAuthController {

    private static final Logger log = LoggerFactory.getLogger(GoogleAuthController.class);

    private final GoogleAuthService googleAuthService;

    public GoogleAuthController(GoogleAuthService googleAuthService) {
        this.googleAuthService = googleAuthService;
    }

    @GetMapping("/servlet/api/auth/google/init")
    public ResponseEntity<Map<String, String>> init(@RequestParam("redirect_uri") String redirectUri) {
        String url = googleAuthService.buildAuthorizationUrl(redirectUri);
        return ResponseEntity.ok(Map.of("url", url));
    }

    @PostMapping("/servlet/api/auth/google/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> payload) {
        String pendingToken = payload.get("pending_token");
        String firstName = payload.get("first_name");
        String lastName = payload.get("last_name");
        String sex = payload.get("sex");
        String birth = payload.get("birth");

        if (pendingToken == null || pendingToken.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("status", "fail", "message", "Missing pending_token"));
        }

        try {
            Map<String, Object> result = googleAuthService.completeRegistration(
                    pendingToken, firstName, lastName, sex, birth);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("status", "fail", "message", e.getMessage()));
        } catch (Exception e) {
            log.error("Google registration failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Registration failed"));
        }
    }

    @PostMapping("/servlet/api/auth/google/callback")
    public ResponseEntity<Map<String, Object>> callback(@RequestBody Map<String, String> payload) {
        String code = payload.get("code");
        String redirectUri = payload.get("redirect_uri");

        if (code == null || code.isBlank() || redirectUri == null || redirectUri.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "fail", "message", "Missing code or redirect_uri"));
        }

        try {
            Map<String, Object> result = googleAuthService.handleCallback(code, redirectUri);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Google auth callback failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "error", "message", "Google authentication failed"));
        }
    }
}
