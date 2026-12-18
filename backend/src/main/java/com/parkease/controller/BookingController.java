package com.parkease.controller;

import com.parkease.dto.booking.BookingResponse;
import com.parkease.entity.BookingStatus;
import com.parkease.security.SecurityUtils;
import com.parkease.service.BookingService;
import com.parkease.service.RazorpayPaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for creating, viewing, and cancelling parking reservations.
 */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final RazorpayPaymentService razorpayPaymentService;

    public BookingController(BookingService bookingService, RazorpayPaymentService razorpayPaymentService) {
        this.bookingService = bookingService;
        this.razorpayPaymentService = razorpayPaymentService;
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> getMyBookings(
            Authentication authentication,
            @RequestParam(required = false) BookingStatus status
    ) {
        return ResponseEntity.ok(bookingService.getMyBookings(authentication.getName(), status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBookingById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(bookingService.getBookingById(
                id, authentication.getName(), SecurityUtils.isAdmin(authentication)));
    }

    @GetMapping("/code/{bookingCode}")
    public ResponseEntity<BookingResponse> getBookingByCode(
            @PathVariable String bookingCode,
            Authentication authentication
    ) {
        return ResponseEntity.ok(bookingService.getBookingByCode(
                bookingCode, authentication.getName(), SecurityUtils.isAdmin(authentication)));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(razorpayPaymentService.cancelBooking(
                id, authentication.getName(), SecurityUtils.isAdmin(authentication)));
    }
}
