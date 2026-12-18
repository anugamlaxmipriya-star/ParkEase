package com.parkease.service;

import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RazorpaySignatureVerifierTest {

    @Test
    void acceptsValidRazorpayHmacAndRejectsTamperedValues() throws Exception {
        String signature = signature("test-secret", "order_test_1", "pay_test_1");

        assertTrue(RazorpaySignatureVerifier.isValid(
                "test-secret", "order_test_1", "pay_test_1", signature));
        assertFalse(RazorpaySignatureVerifier.isValid(
                "test-secret", "order_other", "pay_test_1", signature));
        assertFalse(RazorpaySignatureVerifier.isValid(
                "test-secret", "order_test_1", "pay_test_1", "not-hex"));
    }

    private String signature(String secret, String orderId, String paymentId) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(
                mac.doFinal((orderId + "|" + paymentId).getBytes(StandardCharsets.UTF_8))
        );
    }
}
