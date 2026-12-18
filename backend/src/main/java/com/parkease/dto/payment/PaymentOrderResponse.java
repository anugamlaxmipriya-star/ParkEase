package com.parkease.dto.payment;

import java.time.LocalDate;
import java.time.LocalTime;

public record PaymentOrderResponse(
        String orderId,
        long amount,
        String currency,
        String keyId,
        String locationName,
        String slotNumber,
        LocalDate bookingDate,
        LocalTime entryTime,
        LocalTime exitTime
) {
}
