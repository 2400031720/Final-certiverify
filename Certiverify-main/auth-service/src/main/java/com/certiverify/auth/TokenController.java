
package com.certiverify.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;

@RestController
public class TokenController {

    @Value("${security.jwt.secret}")
    private String secret;

    @PostMapping("/auth/token")
    public Map<String, Object> token(@RequestBody Map<String, String> body) {

        if (body == null
                || !Objects.equals("institution", body.get("username"))
                || !Objects.equals("demo123", body.get("password"))) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
            );
        }

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT secret is not configured");
        }

        long now = Instant.now().getEpochSecond();

        String header = base64Url(
                "{\"alg\":\"HS256\",\"typ\":\"JWT\"}"
        );

        String payload = base64Url(
                "{\"sub\":\"institution\",\"role\":\"INSTITUTION\",\"iat\":"
                        + now + ",\"exp\":" + (now + 3600) + "}"
        );

        String input = header + "." + payload;
        String signature = sign(input);

        return Map.of(
                "token", input + "." + signature,
                "tokenType", "Bearer",
                "expiresIn", 3600
        );
    }

    private String base64Url(String value) {
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String input) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(key);

            byte[] signature = mac.doFinal(
                    input.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(signature);

        } catch (Exception e) {
            throw new IllegalStateException("JWT signing failed", e);
        }
    }
}
