package com.parkease.controller;

import com.parkease.dto.admin.DashboardStatsResponse;
import com.parkease.dto.booking.BookingResponse;
import com.parkease.dto.booking.BookingStatusUpdateRequest;
import com.parkease.dto.payment.PaymentResponse;
import com.parkease.dto.user.UserResponse;
import com.parkease.entity.BookingStatus;
import com.parkease.entity.Role;
import com.parkease.service.AdminDashboardService;
import com.parkease.service.BookingService;
import com.parkease.service.PaymentService;
import com.parkease.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Administrative endpoints for dashboard metrics, user roles, bookings, and payments.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminDashboardService dashboardService;
    private final UserService userService;
    private final BookingService bookingService;
    private final PaymentService paymentService;

    public AdminController(
            AdminDashboardService dashboardService,
            UserService userService,
            BookingService bookingService,
            PaymentService paymentService
    ) {
        this.dashboardService = dashboardService;
        this.userService = userService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStatsResponse> getDashboardStats() {
        return ResponseEntity.ok(dashboardService.getDashboardStats());
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PatchMapping("/users/{id}/role")
    public ResponseEntity<UserResponse> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, Role> payload
    ) {
        Role role = payload.get("role");
        if (role == null) {
            throw new com.parkease.exception.BadRequestException("Role is required");
        }
        return ResponseEntity.ok(userService.updateUserRole(id, role));
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>> getAllBookings(
            @RequestParam(required = false) BookingStatus status
    ) {
        return ResponseEntity.ok(bookingService.getAllBookings(status));
    }

    @PatchMapping("/bookings/{id}/status")
    public ResponseEntity<BookingResponse> updateBookingStatus(
            @PathVariable Long id,
            @Valid @RequestBody BookingStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(bookingService.updateBookingStatus(id, request.bookingStatus()));
    }

    @GetMapping("/payments")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }
}
