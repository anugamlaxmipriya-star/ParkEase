package com.parkease.service;

import java.util.Map;

public interface RazorpayGateway {

    GatewayOrder createOrder(long amountPaise, String receipt, Map<String, String> notes);

    GatewayPayment fetchPayment(String paymentId);

    GatewayPayment capturePayment(String paymentId, long amountPaise, String currency);

    GatewayRefund refundPayment(String paymentId, long amountPaise);

    record GatewayOrder(String id, long amount, String currency) {
    }

    record GatewayPayment(
            String id,
            String orderId,
            long amount,
            String currency,
            String status,
            String method
    ) {
    }

    record GatewayRefund(String id, String paymentId, long amount, String status) {
    }
}
