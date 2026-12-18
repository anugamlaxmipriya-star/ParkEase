package com.parkease.dto.booking;

import com.parkease.dto.payment.PaymentResponse;
import com.parkease.entity.Booking;
import com.parkease.entity.BookingStatus;
import com.parkease.entity.SlotType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record BookingResponse(
        Long id,
        String bookingCode,
        Long userId,
        String userName,
        String userEmail,
        Long locationId,
        String locationName,
        String locationAddress,
        Long slotId,
        String slotNumber,
        SlotType slotType,
        LocalDate bookingDate,
        LocalTime entryTime,
        LocalTime exitTime,
        BigDecimal totalAmount,
        BookingStatus bookingStatus,
        PaymentResponse payment,
        LocalDateTime createdAt
) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getBookingCode(),
                booking.getUser().getId(),
                booking.getUser().getName(),
                booking.getUser().getEmail(),
                booking.getSlot().getLocation().getId(),
                booking.getSlot().getLocation().getLocationName(),
                booking.getSlot().getLocation().getAddress(),
                booking.getSlot().getId(),
                booking.getSlot().getSlotNumber(),
                booking.getSlot().getSlotType(),
                booking.getBookingDate(),
                booking.getEntryTime(),
                booking.getExitTime(),
                booking.getTotalAmount(),
                booking.getBookingStatus(),
                PaymentResponse.from(booking.getPayment()),
                booking.getCreatedAt()
        );
    }
}
