package com.parkease.service;

import com.parkease.dto.payment.PaymentResponse;
import com.parkease.entity.Booking;
import com.parkease.entity.Payment;
import com.parkease.entity.User;
import com.parkease.exception.ResourceNotFoundException;
import com.parkease.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Provides authenticated queries for saved payment records.
 */
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingService bookingService;
    private final UserService userService;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingService bookingService,
            UserService userService
    ) {
        this.paymentRepository = paymentRepository;
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(String userEmail) {
        User user = userService.getUserEntityByEmail(userEmail);
        return paymentRepository.findByBookingUserIdOrderByPaymentDateDesc(user.getId())
                .stream()
                .map(PaymentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBookingId(Long bookingId, String userEmail, boolean isAdmin) {
        Booking booking = bookingService.findBookingOrThrow(bookingId);
        bookingService.verifyAccess(booking, userEmail, isAdmin);

        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for booking id: " + bookingId));
        return PaymentResponse.from(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAllByOrderByPaymentDateDesc()
                .stream()
                .map(PaymentResponse::from)
                .toList();
    }
}
