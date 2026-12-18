package com.parkease.controller;

import com.parkease.dto.booking.BookingResponse;
import com.parkease.dto.payment.CreatePaymentOrderRequest;
import com.parkease.dto.payment.DemoPaymentOrderResponse;
import com.parkease.dto.payment.DemoPaymentResultResponse;
import com.parkease.dto.payment.PaymentOrderResponse;
import com.parkease.dto.payment.PaymentResponse;
import com.parkease.dto.payment.SimulateDemoPaymentRequest;
import com.parkease.dto.payment.VerifyRazorpayPaymentRequest;
import com.parkease.security.SecurityUtils;
import com.parkease.service.DemoPaymentService;
import com.parkease.service.PaymentService;
import com.parkease.service.RazorpayPaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST endpoints for viewing and processing booking payments in INR.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final RazorpayPaymentService razorpayPaymentService;
    private final DemoPaymentService demoPaymentService;

    public PaymentController(
            PaymentService paymentService,
            RazorpayPaymentService razorpayPaymentService,
            DemoPaymentService demoPaymentService
    ) {
        this.paymentService = paymentService;
        this.razorpayPaymentService = razorpayPaymentService;
        this.demoPaymentService = demoPaymentService;
    }

    @PostMapping("/demo/orders")
    public ResponseEntity<DemoPaymentOrderResponse> createDemoOrder(
            Authentication authentication,
            @RequestBody @Valid CreatePaymentOrderRequest request
    ) {
        return ResponseEntity.ok(demoPaymentService.createOrder(authentication.getName(), request));
    }

    @PostMapping("/demo/orders/{orderId}/simulate")
    public ResponseEntity<DemoPaymentResultResponse> simulateDemoPayment(
            Authentication authentication,
            @PathVariable String orderId,
            @RequestBody @Valid SimulateDemoPaymentRequest request
    ) {
        return ResponseEntity.ok(demoPaymentService.simulate(
                authentication.getName(), orderId, request.outcome()));
    }

    @PostMapping("/orders")
    public ResponseEntity<PaymentOrderResponse> createOrder(
            Authentication authentication,
            @RequestBody @Valid CreatePaymentOrderRequest request
    ) {
        return ResponseEntity.ok(razorpayPaymentService.createOrder(authentication.getName(), request));
    }

    @PostMapping("/verify")
    public ResponseEntity<BookingResponse> verifyPayment(
            Authentication authentication,
            @RequestBody @Valid VerifyRazorpayPaymentRequest request
    ) {
        return ResponseEntity.ok(razorpayPaymentService.verifyPayment(authentication.getName(), request));
    }

    @PostMapping("/orders/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(
            Authentication authentication,
            @PathVariable String orderId
    ) {
        razorpayPaymentService.cancelOrder(authentication.getName(), orderId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getMyPayments(Authentication authentication) {
        return ResponseEntity.ok(paymentService.getMyPayments(authentication.getName()));
    }

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<PaymentResponse> getPaymentByBookingId(
            @PathVariable Long bookingId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(paymentService.getPaymentByBookingId(
                bookingId, authentication.getName(), SecurityUtils.isAdmin(authentication)));
    }
}
