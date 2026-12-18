package com.parkease.dto.payment;

import com.parkease.entity.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record CreatePaymentOrderRequest(
        @NotNull Long locationId,
        @NotNull Long slotId,
        @NotNull LocalDate bookingDate,
        @NotNull LocalTime entryTime,
        @NotNull LocalTime exitTime,
        @NotNull PaymentMethod paymentMethod,
        @NotNull @DecimalMin("0.01") BigDecimal expectedAmount,
        @NotBlank @Size(max = 64) String idempotencyKey
) {
}
