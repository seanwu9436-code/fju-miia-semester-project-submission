package com.slc.incd.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.slc.incd.model.patientBasic.PatientBasicModel;
import com.slc.incd.security.JwtTokenProvider;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

@Service
public class GoogleAuthService {

    private static final Logger log = LoggerFactory.getLogger(GoogleAuthService.class);
    private static final long PENDING_EXPIRY_MS = 10 * 60 * 1000L; // 10 minutes

    private static final String TOKEN_ENDPOINT = "https://oauth2.googleapis.com/token";
    private static final String USERINFO_ENDPOINT = "https://www.googleapis.com/oauth2/v3/userinfo";

    @Value("${google.client.id}")
    private String clientId;

    @Value("${google.client.secret}")
    private String clientSecret;

    private final JwtTokenProvider jwtTokenProvider;
    private final PatientBasicModel patientBasicModel;
    private final UserRegisterService userRegisterService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public GoogleAuthService(JwtTokenProvider jwtTokenProvider,
            PatientBasicModel patientBasicModel,
            UserRegisterService userRegisterService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.patientBasicModel = patientBasicModel;
        this.userRegisterService = userRegisterService;
    }

    public String buildAuthorizationUrl(String redirectUri) {
        return "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id=" + encode(clientId)
                + "&redirect_uri=" + encode(redirectUri)
                + "&response_type=code"
                + "&scope=" + encode("openid email profile")
                + "&access_type=offline"
                + "&prompt=select_account";
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> handleCallback(String code, String redirectUri) throws Exception {
        String accessToken = exchangeCodeForToken(code, redirectUri);
        Map<String, Object> userInfo = fetchUserInfo(accessToken);

        String email = (String) userInfo.get("email");
        String firstName = (String) userInfo.getOrDefault("given_name", "");
        String lastName = (String) userInfo.getOrDefault("family_name", "");

        if (email == null || email.isBlank()) {
            throw new IllegalStateException("Google account has no email address");
        }

        Map<String, Object> existingUser = patientBasicModel.getPatientDataByUsername(email);

        if (existingUser == null || existingUser.isEmpty()) {
            // New user: issue a short-lived pending token, ask frontend to collect more
            // info
            String pendingToken = jwtTokenProvider.issueWithExpiry(email, Map.of(
                    "pending_google_registration", true,
                    "first_name", firstName,
                    "last_name", lastName), PENDING_EXPIRY_MS);

            log.info("Google auth: new user {}, registration pending", email);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "needs_registration");
            result.put("pending_token", pendingToken);
            result.put("first_name", firstName);
            result.put("last_name", lastName);
            return result;
        }

        log.info("Google auth: existing user {}", email);
        String jwt = jwtTokenProvider.issue(email, Map.of("role", "patient"));
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("token", jwt);
        result.put("username", email);
        result.put("role_id", "patient");
        result.put("case_id", existingUser.get("case_id")); // 回傳真實 case_id 供前端顯示與 LINE 綁定使用 非 email
        result.put("first_name", firstName);
        result.put("last_name", lastName);
        return result;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> completeRegistration(String pendingToken, String firstName,
            String lastName, String sex, String birth) throws Exception {
        Claims claims;
        try {
            claims = jwtTokenProvider.validate(pendingToken);
        } catch (JwtException e) {
            throw new IllegalArgumentException("Invalid or expired registration token");
        }

        if (!Boolean.TRUE.equals(claims.get("pending_google_registration"))) {
            throw new IllegalArgumentException("Token is not a pending registration token");
        }

        String email = claims.getSubject();

        // Guard: if somehow already registered between the two requests
        Map<String, Object> existingUser = patientBasicModel.getPatientDataByUsername(email);
        if (existingUser != null && !existingUser.isEmpty()) {
            String jwt = jwtTokenProvider.issue(email, Map.of("role", "patient"));
            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("token", jwt);
            result.put("username", email);
            result.put("role_id", "patient");
            result.put("first_name", existingUser.getOrDefault("first_name", firstName));
            result.put("last_name", existingUser.getOrDefault("surname", lastName));
            result.put("case_id", existingUser.get("case_id"));
            return result;
        }

        // 病患身分整合於 incdbpatientbasictbl 單表：username 即 email。
        // 不再另建 incdbusertbl 登入列；登入/識別與 LINE 綁定皆以病患表(case_id/username)為準。
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("first_name", firstName);
        userMap.put("last_name", lastName);
        userMap.put("sex", sex);
        userMap.put("birth", birth);
        userMap.put("username", email);
        String caseId = userRegisterService.registerUser(userMap);

        log.info("Google auth: registered new user {}", email);

        String jwt = jwtTokenProvider.issue(email, Map.of("role", "patient"));
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("token", jwt);
        result.put("username", email);
        result.put("role_id", "patient");
        result.put("first_name", firstName);
        result.put("last_name", lastName);
        result.put("case_id", caseId);
        return result;
    }

    @SuppressWarnings("unchecked")
    private String exchangeCodeForToken(String code, String redirectUri) throws Exception {
        String body = "grant_type=authorization_code"
                + "&code=" + encode(code)
                + "&redirect_uri=" + encode(redirectUri)
                + "&client_id=" + encode(clientId)
                + "&client_secret=" + encode(clientSecret);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(TOKEN_ENDPOINT))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            log.error("Google token exchange failed with status {}: {}", response.statusCode(), response.body());
            throw new IllegalStateException("Failed to exchange Google authorization code");
        }
        Map<String, Object> json = objectMapper.readValue(response.body(), Map.class);

        if (!json.containsKey("access_token")) {
            log.error("Google token exchange failed: {}", response.body());
            throw new IllegalStateException("Failed to exchange Google authorization code");
        }
        return (String) json.get("access_token");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchUserInfo(String accessToken) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(USERINFO_ENDPOINT))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(response.body(), Map.class);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
