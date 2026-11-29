
package com.certiverify.certificate.api;

import com.certiverify.certificate.model.IssuedCertificate;
import com.certiverify.certificate.repo.CertificateRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    private final CertificateRepository repo;
    private final RestTemplate rest;

    @Value("${certificate.signing-secret}")
    private String signingSecret;

    public CertificateController(
            CertificateRepository repo,
            @Lazy RestTemplate rest) {
        this.repo = repo;
        this.rest = rest;
    }

    // 1. Issue a certificate for an approved application
    @PostMapping("/issue/{applicationId}")
    public ResponseEntity<IssuedCertificate> issue(
            @PathVariable Long applicationId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {

        Map<String, Object> app;

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.AUTHORIZATION, auth);

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<Map<String, Object>> response =
                    rest.exchange(
                            "http://application-service/api/applications/"
                                    + applicationId,
                            HttpMethod.GET,
                            entity,
                            new ParameterizedTypeReference<Map<String, Object>>() {}
                    );

            app = response.getBody();

        } catch (RestClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Application not found or Application Service unavailable"
            );
        }

        if (app == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Application response is empty"
            );
        }

        if (!"APPROVED".equalsIgnoreCase(
                String.valueOf(app.get("status")))) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only approved applications can receive certificates"
            );
        }

        try {
            IssuedCertificate certificate = new IssuedCertificate();

            certificate.setApplicationId(applicationId);
            certificate.setUserId(
                    Long.valueOf(String.valueOf(app.get("userId")))
            );
            certificate.setCourseName(
                    String.valueOf(app.get("courseName"))
            );
            certificate.setIssueDate(
                    Instant.now().truncatedTo(ChronoUnit.MICROS)
            );

            // Save first to generate certificate ID
            certificate = repo.save(certificate);

            // Generate digital signature
            certificate.setSignature(sign(certificate));

            // Save certificate with signature
            certificate = repo.save(certificate);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(certificate);

        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Certificate could not be issued"
            );
        }
    }

    // 2. Get a certificate using certificate ID
    @GetMapping("/{id}")
    public ResponseEntity<IssuedCertificate> get(
            @PathVariable Long id) {

        IssuedCertificate certificate = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Certificate not found with ID: " + id
                ));

        return ResponseEntity.ok(certificate);
    }

    // 3. Get all issued certificates
    @GetMapping
    public ResponseEntity<List<IssuedCertificate>> getAll() {

        return ResponseEntity.ok(repo.findAll());
    }

    // 4. Generate HMAC SHA256 certificate signature
    private String sign(IssuedCertificate certificate) {

        try {
            String data =
                    certificate.getCertificateId() + "|"
                    + certificate.getApplicationId() + "|"
                    + certificate.getUserId() + "|"
                    + certificate.getCourseName() + "|"
                    + certificate.getIssueDate();

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    signingSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(key);

            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(
                            mac.doFinal(data.getBytes(StandardCharsets.UTF_8))
                    );

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Certificate signing failed", e
            );
        }
    }
}

// Load-balanced RestTemplate configuration
@Configuration
class CertificateRestConfig {

    @Bean
    @LoadBalanced
    RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
