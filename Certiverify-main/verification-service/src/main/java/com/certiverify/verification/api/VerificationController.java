
package com.certiverify.verification.api;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.certiverify.verification.model.IssuedCertificate;
import com.certiverify.verification.repo.CertificateRepository;

@RestController
@RequestMapping("/api/verify")
public class VerificationController {

    private final CertificateRepository repo;

    @Value("${certificate.signing-secret}")
    private String secret;

    public VerificationController(CertificateRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/{id}")
    public Map<String, Object> verify(@PathVariable("id") Long id) {

        if (id == null || id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid certificate ID"
            );
        }

        Optional<IssuedCertificate> optionalCertificate =
                repo.findById(id);

        if (optionalCertificate.isEmpty()) {
            return Map.of(
                    "certificateId", id,
                    "status", "NOT_FOUND",
                    "authentic", false
            );
        }

        IssuedCertificate certificate = optionalCertificate.get();

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "Certificate signing secret is not configured"
            );
        }

        boolean valid = MessageDigest.isEqual(
                decodeSignature(certificate.getSignature()),
                decodeSignature(generateSignature(certificate))
        );

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("certificateId", id);
        response.put("status", valid ? "VALID" : "TAMPERED");
        response.put("authentic", valid);
        response.put("userId", certificate.getUserId());
        response.put("courseName", certificate.getCourseName());
        response.put("issueDate", certificate.getIssueDate());

        return response;
    }

    private byte[] decodeSignature(String signature) {

        try {
            if (signature == null || signature.isBlank()) {
                return new byte[0];
            }

            return Base64.getUrlDecoder().decode(signature);

        } catch (IllegalArgumentException e) {
            return new byte[0];
        }
    }

    private String generateSignature(IssuedCertificate certificate) {

        try {

            String data =
                    certificate.getCertificateId() + "|"
                    + certificate.getApplicationId() + "|"
                    + certificate.getUserId() + "|"
                    + certificate.getCourseName() + "|"
                    + certificate.getIssueDate();

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(key);

            byte[] signatureBytes = mac.doFinal(
                    data.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(signatureBytes);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to verify certificate signature",
                    e
            );
        }
    }
}
