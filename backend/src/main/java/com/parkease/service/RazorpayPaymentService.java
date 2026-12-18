package com.parkease.service;

import com.parkease.dto.booking.BookingRequest;
import com.parkease.dto.booking.BookingResponse;
import com.parkease.dto.payment.CreatePaymentOrderRequest;
import com.parkease.dto.payment.PaymentOrderResponse;
import com.parkease.dto.payment.VerifyRazorpayPaymentRequest;
import com.parkease.entity.Booking;
import com.parkease.entity.BookingStatus;
import com.parkease.entity.Payment;
import com.parkease.entity.PaymentMethod;
import com.parkease.entity.PaymentOrder;
import com.parkease.entity.PaymentOrderStatus;
import com.parkease.entity.PaymentStatus;
import com.parkease.entity.User;
import com.parkease.exception.BadRequestException;
import com.parkease.exception.ConflictException;
import com.parkease.exception.ForbiddenException;
import com.parkease.exception.ResourceNotFoundException;
import com.parkease.repository.PaymentOrderRepository;
import com.parkease.repository.ParkingSlotRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class RazorpayPaymentService {

    private static final String PROVIDER = "RAZORPAY_TEST";
    private static final String CURRENCY = "INR";
    private static final int ORDER_EXPIRY_MINUTES = 20;

    private final PaymentOrderRepository paymentOrderRepository;
    private final ParkingSlotRepository slotRepository;
    private final BookingService bookingService;
    private final UserService userService;
    private final RazorpayGateway razorpayGateway;
    private final String keyId;
    private final String keySecret;

    public RazorpayPaymentService(
            PaymentOrderRepository paymentOrderRepository,
            ParkingSlotRepository slotRepository,
            BookingService bookingService,
            UserService userService,
            RazorpayGateway razorpayGateway,
            @Value("${parkease.razorpay.key-id:}") String keyId,
            @Value("${parkease.razorpay.key-secret:}") String keySecret
    ) {
        this.paymentOrderRepository = paymentOrderRepository;
        this.slotRepository = slotRepository;
        this.bookingService = bookingService;
        this.userService = userService;
        this.razorpayGateway = razorpayGateway;
        this.keyId = keyId;
        this.keySecret = keySecret;
    }

    @Transactional
    public PaymentOrderResponse createOrder(String userEmail, CreatePaymentOrderRequest request) {
        requireTestCredentials();
        PaymentOrder previousAttempt = paymentOrderRepository.findByIdempotencyKey(request.idempotencyKey())
                .orElse(null);
        if (previousAttempt != null) {
            verifySameOrderRequest(previousAttempt, userEmail, request);
            if (previousAttempt.getStatus() == PaymentOrderStatus.PENDING
                    && previousAttempt.getExpiresAt().isAfter(LocalDateTime.now())) {
                return toResponse(previousAttempt);
            }
            throw new ConflictException("This payment attempt is no longer active. Start a new checkout.");
        }

        var slot = slotRepository.findByIdForUpdate(request.slotId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parking slot not found with id: " + request.slotId()));
        if (!slot.getLocation().getId().equals(request.locationId())) {
            throw new BadRequestException("The selected bay does not belong to the selected parking facility");
        }

        BigDecimal amount = bookingService.quoteBooking(
                request.slotId(),
                request.bookingDate(),
                request.entryTime(),
                request.exitTime()
        );
        if (amount.compareTo(request.expectedAmount()) != 0) {
            throw new ConflictException("The parking price changed. Review the amount and try again.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (paymentOrderRepository.existsOverlappingPendingOrder(
                slot.getId(),
                request.bookingDate(),
                PaymentOrderStatus.PENDING,
                now,
                request.entryTime(),
                request.exitTime()
        )) {
            throw new ConflictException("This bay is currently reserved for another payment attempt.");
        }

        User user = userService.getUserEntityByEmail(userEmail);
        long amountPaise = amount.movePointRight(2).longValueExact();
        String receipt = "pe_" + UUID.randomUUID().toString().replace("-", "");
        RazorpayGateway.GatewayOrder gatewayOrder;
        try {
            gatewayOrder = razorpayGateway.createOrder(
                    amountPaise,
                    receipt,
                    Map.of(
                            "location_id", request.locationId().toString(),
                            "slot_id", request.slotId().toString(),
                            "booking_date", request.bookingDate().toString(),
                            "entry_time", request.entryTime().toString(),
                            "exit_time", request.exitTime().toString()
                    )
            );
        } catch (RestClientException ex) {
            throw new BadRequestException("Razorpay TEST order creation failed. Check the test credentials and retry.");
        }

        if (gatewayOrder.amount() != amountPaise || !CURRENCY.equals(gatewayOrder.currency())) {
            throw new BadRequestException("Razorpay returned an order with an unexpected amount or currency");
        }

        PaymentOrder paymentOrder = new PaymentOrder();
        paymentOrder.setRazorpayOrderId(gatewayOrder.id());
        paymentOrder.setIdempotencyKey(request.idempotencyKey());
        paymentOrder.setUser(user);
        paymentOrder.setSlot(slot);
        paymentOrder.setBookingDate(request.bookingDate());
        paymentOrder.setEntryTime(request.entryTime());
        paymentOrder.setExitTime(request.exitTime());
        paymentOrder.setTotalAmount(amount);
        paymentOrder.setCurrency(CURRENCY);
        paymentOrder.setPreferredPaymentMethod(request.paymentMethod());
        paymentOrder.setStatus(PaymentOrderStatus.PENDING);
        paymentOrder.setExpiresAt(now.plusMinutes(ORDER_EXPIRY_MINUTES));

        return toResponse(paymentOrderRepository.save(paymentOrder));
    }

    @Transactional
    public BookingResponse verifyPayment(String userEmail, VerifyRazorpayPaymentRequest request) {
        requireTestCredentials();
        PaymentOrder paymentOrder = paymentOrderRepository
                .findByRazorpayOrderIdForUpdate(request.razorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment order not found"));
        verifyOwner(paymentOrder, userEmail);

        if (paymentOrder.getStatus() == PaymentOrderStatus.PAID) {
            if (!request.razorpayPaymentId().equals(paymentOrder.getRazorpayPaymentId())) {
                throw new ConflictException("This order was already completed with a different payment");
            }
            return BookingResponse.from(bookingService.findBookingOrThrow(paymentOrder.getBooking().getId()));
        }
        if (paymentOrder.getStatus() != PaymentOrderStatus.PENDING) {
            throw new ConflictException("This payment order is no longer active. Start a new checkout.");
        }
        if (!RazorpaySignatureVerifier.isValid(
                keySecret,
                request.razorpayOrderId(),
                request.razorpayPaymentId(),
                request.razorpaySignature()
        )) {
            throw new BadRequestException("Razorpay payment signature verification failed");
        }

        RazorpayGateway.GatewayPayment verifiedPayment;
        try {
            verifiedPayment = razorpayGateway.fetchPayment(request.razorpayPaymentId());
            validateGatewayPayment(paymentOrder, verifiedPayment, request.razorpayPaymentId());
            if ("authorized".equalsIgnoreCase(verifiedPayment.status())) {
                verifiedPayment = razorpayGateway.capturePayment(
                        verifiedPayment.id(),
                        verifiedPayment.amount(),
                        verifiedPayment.currency()
                );
            }
        } catch (RestClientException ex) {
            throw new BadRequestException("Razorpay could not verify the payment. Retry verification.");
        }

        validateGatewayPayment(paymentOrder, verifiedPayment, request.razorpayPaymentId());
        if (!"captured".equalsIgnoreCase(verifiedPayment.status())) {
            throw new BadRequestException("Razorpay has not captured this payment");
        }

        PaymentMethod actualMethod = mapPaymentMethod(verifiedPayment.method());
        if (actualMethod != paymentOrder.getPreferredPaymentMethod()) {
            throw new BadRequestException("Razorpay payment method does not match the selected checkout method");
        }
        BookingResponse confirmed = bookingService.createBooking(
                userEmail,
                new BookingRequest(
                        paymentOrder.getSlot().getId(),
                        paymentOrder.getBookingDate(),
                        paymentOrder.getEntryTime(),
                        paymentOrder.getExitTime(),
                        actualMethod
                ),
                PROVIDER,
                verifiedPayment.id()
        );
        Booking booking = bookingService.findBookingOrThrow(confirmed.id());
        paymentOrder.setBooking(booking);
        paymentOrder.setRazorpayPaymentId(verifiedPayment.id());
        paymentOrder.setStatus(PaymentOrderStatus.PAID);
        paymentOrderRepository.save(paymentOrder);
        return confirmed;
    }

    @Transactional
    public void cancelOrder(String userEmail, String orderId) {
        PaymentOrder paymentOrder = paymentOrderRepository.findByRazorpayOrderIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment order not found"));
        verifyOwner(paymentOrder, userEmail);

        if (paymentOrder.getStatus() == PaymentOrderStatus.PENDING) {
            paymentOrder.setStatus(
                    paymentOrder.getExpiresAt().isBefore(LocalDateTime.now())
                            ? PaymentOrderStatus.EXPIRED
                            : PaymentOrderStatus.FAILED
            );
            paymentOrderRepository.save(paymentOrder);
        } else if (paymentOrder.getStatus() == PaymentOrderStatus.PAID) {
            throw new ConflictException("A completed payment order cannot be cancelled");
        }
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId, String userEmail, boolean isAdmin) {
        Booking booking = bookingService.findBookingOrThrow(bookingId);
        bookingService.verifyAccess(booking, userEmail, isAdmin);

        if (booking.getBookingStatus() == BookingStatus.CANCELLED
                || booking.getBookingStatus() == BookingStatus.COMPLETED) {
            return bookingService.cancelBooking(bookingId, userEmail, isAdmin);
        }

        Payment payment = booking.getPayment();
        if (payment != null
                && PROVIDER.equals(payment.getPaymentProvider())
                && payment.getPaymentStatus() == PaymentStatus.PAID) {
            requireTestCredentials();
            RazorpayGateway.GatewayRefund refund;
            try {
                refund = razorpayGateway.refundPayment(
                        payment.getTransactionRef(),
                        payment.getAmount().movePointRight(2).longValueExact()
                );
            } catch (RestClientException ex) {
                throw new BadRequestException("Razorpay could not refund this test payment. The booking remains active.");
            }
            if (!payment.getTransactionRef().equals(refund.paymentId())
                    || payment.getAmount().movePointRight(2).longValueExact() != refund.amount()
                    || !"processed".equalsIgnoreCase(refund.status())) {
                throw new BadRequestException("Razorpay has not completed the refund. The booking remains active.");
            }
        }

        return bookingService.cancelBooking(bookingId, userEmail, isAdmin);
    }

    private void validateGatewayPayment(
            PaymentOrder order,
            RazorpayGateway.GatewayPayment payment,
            String expectedPaymentId
    ) {
        long expectedAmountPaise = order.getTotalAmount().movePointRight(2).longValueExact();
        if (!expectedPaymentId.equals(payment.id())
                || !order.getRazorpayOrderId().equals(payment.orderId())
                || payment.amount() != expectedAmountPaise
                || !order.getCurrency().equals(payment.currency())) {
            throw new BadRequestException("Razorpay payment details do not match this reservation");
        }
    }

    private PaymentMethod mapPaymentMethod(String method) {
        if (method == null) {
            throw new BadRequestException("Razorpay did not return a payment method");
        }
        return switch (method.toLowerCase()) {
            case "card" -> PaymentMethod.CARD;
            case "upi" -> PaymentMethod.UPI;
            case "netbanking" -> PaymentMethod.NET_BANKING;
            case "wallet" -> PaymentMethod.WALLET;
            default -> throw new BadRequestException("Razorpay returned an unsupported payment method");
        };
    }

    private void verifySameOrderRequest(
            PaymentOrder existing,
            String userEmail,
            CreatePaymentOrderRequest request
    ) {
        verifyOwner(existing, userEmail);
        if (!existing.getSlot().getId().equals(request.slotId())
                || !existing.getBookingDate().equals(request.bookingDate())
                || !existing.getEntryTime().equals(request.entryTime())
                || !existing.getExitTime().equals(request.exitTime())
                || !existing.getSlot().getLocation().getId().equals(request.locationId())
                || existing.getPreferredPaymentMethod() != request.paymentMethod()
                || existing.getTotalAmount().compareTo(request.expectedAmount()) != 0) {
            throw new ConflictException("This idempotency key has already been used for a different reservation");
        }
    }

    private void verifyOwner(PaymentOrder order, String userEmail) {
        if (!order.getUser().getEmail().equalsIgnoreCase(userEmail)) {
            throw new ForbiddenException("You do not have permission to access this payment order");
        }
    }

    private PaymentOrderResponse toResponse(PaymentOrder order) {
        return new PaymentOrderResponse(
                order.getRazorpayOrderId(),
                order.getTotalAmount().movePointRight(2).longValueExact(),
                order.getCurrency(),
                keyId,
                order.getSlot().getLocation().getLocationName(),
                order.getSlot().getSlotNumber(),
                order.getBookingDate(),
                order.getEntryTime(),
                order.getExitTime()
        );
    }

    private void requireTestCredentials() {
        if (keyId == null || !keyId.startsWith("rzp_test_") || keySecret == null || keySecret.isBlank()) {
            throw new ConflictException(
                    "Razorpay TEST credentials are not configured. Set RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET."
            );
        }
    }
}
