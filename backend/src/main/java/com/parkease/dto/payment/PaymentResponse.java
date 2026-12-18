package com.parkease.dto.payment;

import com.parkease.entity.Payment;
import com.parkease.entity.PaymentMethod;
import com.parkease.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long bookingId,
        String bookingCode,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        LocalDateTime paymentDate,
        String transactionRef,
        String paymentProvider
) {
    public static PaymentResponse from(Payment payment) {
        if (payment == null) {
            return null;
        }
        return new PaymentResponse(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getBooking().getBookingCode(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getPaymentDate(),
                payment.getTransactionRef(),
                payment.getPaymentProvider()
        );
    }
}
