package com.parkease.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class RazorpayRestClient implements RazorpayGateway {

    private static final String API_BASE_URL = "https://api.razorpay.com/v1";
    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;

    public RazorpayRestClient(
            @Value("${parkease.razorpay.key-id:}") String keyId,
            @Value("${parkease.razorpay.key-secret:}") String keySecret
    ) {
        this.restClient = RestClient.builder()
                .baseUrl(API_BASE_URL)
                .defaultHeaders(headers -> headers.setBasicAuth(keyId, keySecret))
                .build();
    }

    @Override
    public GatewayOrder createOrder(long amountPaise, String receipt, Map<String, String> notes) {
        Map<String, Object> response = restClient.post()
                .uri("/orders")
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .body(Map.of(
                        "amount", amountPaise,
                        "currency", "INR",
                        "receipt", receipt,
                        "notes", notes
                ))
                .retrieve()
                .body(MAP_TYPE);

        return new GatewayOrder(
                stringValue(response, "id"),
                longValue(response, "amount"),
                stringValue(response, "currency")
        );
    }

    @Override
    public GatewayPayment fetchPayment(String paymentId) {
        return readPayment(restClient.get()
                .uri("/payments/{paymentId}", paymentId)
                .retrieve()
                .body(MAP_TYPE));
    }

    @Override
    public GatewayPayment capturePayment(String paymentId, long amountPaise, String currency) {
        return readPayment(restClient.post()
                .uri("/payments/{paymentId}/capture", paymentId)
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .body(Map.of("amount", amountPaise, "currency", currency))
                .retrieve()
                .body(MAP_TYPE));
    }

    @Override
    public GatewayRefund refundPayment(String paymentId, long amountPaise) {
        Map<String, Object> response = restClient.post()
                .uri("/payments/{paymentId}/refund", paymentId)
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .body(Map.of("amount", amountPaise))
                .retrieve()
                .body(MAP_TYPE);
        return new GatewayRefund(
                stringValue(response, "id"),
                stringValue(response, "payment_id"),
                longValue(response, "amount"),
                stringValue(response, "status")
        );
    }

    private GatewayPayment readPayment(Map<String, Object> response) {
        return new GatewayPayment(
                stringValue(response, "id"),
                stringValue(response, "order_id"),
                longValue(response, "amount"),
                stringValue(response, "currency"),
                stringValue(response, "status"),
                stringValue(response, "method")
        );
    }

    private static String stringValue(Map<String, Object> response, String key) {
        Object value = response == null ? null : response.get(key);
        if (!(value instanceof String text) || text.isBlank()) {
            throw new IllegalStateException("Razorpay response is missing " + key);
        }
        return text;
    }

    private static long longValue(Map<String, Object> response, String key) {
        Object value = response == null ? null : response.get(key);
        if (!(value instanceof Number number)) {
            throw new IllegalStateException("Razorpay response is missing " + key);
        }
        return number.longValue();
    }
}
