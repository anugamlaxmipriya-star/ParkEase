package com.parkease.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record DemoPaymentOrderResponse(
        String orderId,
        BigDecimal amount,
        String currency,
        String locationName,
        String slotNumber,
        LocalDate bookingDate,
        LocalTime entryTime,
        LocalTime exitTime
) {
}
