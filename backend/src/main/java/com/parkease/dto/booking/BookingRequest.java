package com.parkease.dto.booking;

import com.parkease.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookingRequest(
        @NotNull(message = "Slot ID is required")
        Long slotId,

        @NotNull(message = "Booking date is required")
        LocalDate bookingDate,

        @NotNull(message = "Entry time is required")
        LocalTime entryTime,

        @NotNull(message = "Exit time is required")
        LocalTime exitTime,

        PaymentMethod paymentMethod
) {
}
