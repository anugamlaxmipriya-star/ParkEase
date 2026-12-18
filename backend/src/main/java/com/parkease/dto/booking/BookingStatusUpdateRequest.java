package com.parkease.dto.booking;

import com.parkease.entity.BookingStatus;
import jakarta.validation.constraints.NotNull;

public record BookingStatusUpdateRequest(
        @NotNull(message = "Booking status is required")
        BookingStatus bookingStatus
) {
}
