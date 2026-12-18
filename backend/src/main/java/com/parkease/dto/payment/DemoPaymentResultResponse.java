package com.parkease.dto.payment;

import com.parkease.dto.booking.BookingResponse;

public record DemoPaymentResultResponse(
        String status,
        String message,
        BookingResponse booking
) {
}
