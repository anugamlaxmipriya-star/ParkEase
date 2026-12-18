package com.parkease.security;

import com.parkease.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Stateless HMAC-SHA256 JWT token issuer and verifier using standard JDK cryptography.
 */
@Service
public class JwtService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

    private final byte[] secretBytes;
    private final long expirationMs;
    private final ObjectMapper objectMapper;

    public JwtService(
            @Value("${parkease.security.jwt.secret}") String secret,
            @Value("${parkease.security.jwt.expiration-ms:86400000}") long expirationMs,
            ObjectMapper objectMapper
    ) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 bytes long");
        }
        this.secretBytes = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationMs = expirationMs;
        this.objectMapper = objectMapper;
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(expirationMs);

        Map<String, Object> header = Map.of(
                "alg", "HS256",
                "typ", "JWT"
        );

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", user.getEmail());
        payload.put("uid", user.getId());
        payload.put("role", user.getRole().name());
        payload.put("iat", now.getEpochSecond());
        payload.put("exp", expiry.getEpochSecond());

        String encodedHeader = encodeBase64Url(objectMapper.writeValueAsBytes(header));
        String encodedPayload = encodeBase64Url(objectMapper.writeValueAsBytes(payload));
        String signingInput = encodedHeader + "." + encodedPayload;
        String signature = encodeBase64Url(sign(signingInput));

        return signingInput + "." + signature;
    }

    public String extractEmail(String token) {
        Map<String, Object> claims = parseAndVerifyClaims(token);
        Object sub = claims.get("sub");
        return sub != null ? sub.toString() : null;
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            Map<String, Object> claims = parseAndVerifyClaims(token);
            String email = claims.get("sub") != null ? claims.get("sub").toString() : null;
            if (email == null || !email.equalsIgnoreCase(userDetails.getUsername())) {
                return false;
            }
            long expEpochSeconds = ((Number) claims.get("exp")).longValue();
            return Instant.now().getEpochSecond() < expEpochSeconds;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private Map<String, Object> parseAndVerifyClaims(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token is empty");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Malformed JWT token");
        }

        String signingInput = parts[0] + "." + parts[1];
        byte[] expectedSignature = sign(signingInput);
        byte[] actualSignature = Base64.getUrlDecoder().decode(parts[2]);

        if (!MessageDigest.isEqual(expectedSignature, actualSignature)) {
            throw new IllegalArgumentException("Invalid JWT signature");
        }

        byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
        Map<String, Object> claims = objectMapper.readValue(payloadBytes, MAP_TYPE);

        Object expObj = claims.get("exp");
        if (!(expObj instanceof Number expNum)) {
            throw new IllegalArgumentException("Missing JWT expiration");
        }
        if (Instant.now().getEpochSecond() >= expNum.longValue()) {
            throw new IllegalArgumentException("Expired JWT token");
        }
        return claims;
    }

    private byte[] sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secretBytes, HMAC_ALGORITHM));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to sign JWT token", ex);
        }
    }

    private static String encodeBase64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
