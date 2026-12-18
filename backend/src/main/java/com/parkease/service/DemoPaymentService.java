package com.parkease.service;

import com.parkease.dto.booking.BookingRequest;
import com.parkease.dto.booking.BookingResponse;
import com.parkease.dto.payment.CreatePaymentOrderRequest;
import com.parkease.dto.payment.DemoPaymentOrderResponse;
import com.parkease.dto.payment.DemoPaymentOutcome;
import com.parkease.dto.payment.DemoPaymentResultResponse;
import com.parkease.entity.Booking;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DemoPaymentService {

    private static final String PROVIDER = "DEMO_SIMULATOR";
    private static final String CURRENCY = "INR";
    private static final int ORDER_EXPIRY_MINUTES = 20;
    private static final String IDEMPOTENCY_PREFIX = "DEMO_";

    private final PaymentOrderRepository paymentOrderRepository;
    private final ParkingSlotRepository slotRepository;
    private final BookingService bookingService;
    private final UserService userService;

    public DemoPaymentService(
            PaymentOrderRepository paymentOrderRepository,
            ParkingSlotRepository slotRepository,
            BookingService bookingService,
            UserService userService
    ) {
        this.paymentOrderRepository = paymentOrderRepository;
        this.slotRepository = slotRepository;
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @Transactional
    public DemoPaymentOrderResponse createOrder(String userEmail, CreatePaymentOrderRequest request) {
        String idempotencyKey = IDEMPOTENCY_PREFIX + request.idempotencyKey();
        PaymentOrder previousAttempt = paymentOrderRepository.findByIdempotencyKey(idempotencyKey)
                .orElse(null);
        if (previousAttempt != null) {
            verifySameOrderRequest(previousAttempt, userEmail, request);
            if (previousAttempt.getStatus() == PaymentOrderStatus.PENDING
                    && previousAttempt.getExpiresAt().isAfter(LocalDateTime.now())) {
                return toResponse(previousAttempt);
            }
            throw new ConflictException("This demo payment attempt is no longer active. Start a new checkout.");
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
        PaymentOrder order = new PaymentOrder();
        order.setRazorpayOrderId("demo_" + UUID.randomUUID().toString().replace("-", ""));
        order.setIdempotencyKey(idempotencyKey);
        order.setUser(user);
        order.setSlot(slot);
        order.setBookingDate(request.bookingDate());
        order.setEntryTime(request.entryTime());
        order.setExitTime(request.exitTime());
        order.setTotalAmount(amount);
        order.setCurrency(CURRENCY);
        order.setPreferredPaymentMethod(request.paymentMethod());
        order.setStatus(PaymentOrderStatus.PENDING);
        order.setExpiresAt(now.plusMinutes(ORDER_EXPIRY_MINUTES));

        return toResponse(paymentOrderRepository.save(order));
    }

    @Transactional
    public DemoPaymentResultResponse simulate(
            String userEmail,
            String orderId,
            DemoPaymentOutcome outcome
    ) {
        PaymentOrder order = paymentOrderRepository.findByRazorpayOrderIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Demo payment order not found"));
        verifyOwner(order, userEmail);

        if (!orderId.startsWith("demo_")) {
            throw new BadRequestException("This is not a demo payment order");
        }
        if (order.getStatus() == PaymentOrderStatus.PAID) {
            return new DemoPaymentResultResponse(
                    "SUCCESS",
                    "Demo payment is already complete.",
                    BookingResponse.from(bookingService.findBookingOrThrow(order.getBooking().getId()))
            );
        }
        if (order.getStatus() != PaymentOrderStatus.PENDING) {
            return new DemoPaymentResultResponse(
                    order.getStatus().name(),
                    "This demo payment attempt is no longer active. Start a new checkout.",
                    null
            );
        }
        if (order.getExpiresAt().isBefore(LocalDateTime.now())) {
            order.setStatus(PaymentOrderStatus.EXPIRED);
            paymentOrderRepository.save(order);
            return new DemoPaymentResultResponse("EXPIRED", "The demo payment attempt expired. Try again.", null);
        }
        if (outcome == DemoPaymentOutcome.FAILED) {
            order.setStatus(PaymentOrderStatus.FAILED);
            paymentOrderRepository.save(order);
            return new DemoPaymentResultResponse(
                    "FAILED",
                    "Demo payment failed. No booking was confirmed; you can retry.",
                    null
            );
        }

        BookingResponse confirmed = bookingService.createBooking(
                userEmail,
                new BookingRequest(
                        order.getSlot().getId(),
                        order.getBookingDate(),
                        order.getEntryTime(),
                        order.getExitTime(),
                        order.getPreferredPaymentMethod()
                ),
                PROVIDER,
                "DEMO-" + UUID.randomUUID().toString().replace("-", ""),
                PaymentStatus.DEMO_SUCCESS
        );
        Booking booking = bookingService.findBookingOrThrow(confirmed.id());
        order.setBooking(booking);
        order.setStatus(PaymentOrderStatus.PAID);
        paymentOrderRepository.save(order);
        return new DemoPaymentResultResponse(
                "SUCCESS",
                "Demo payment successful. Your booking is confirmed.",
                confirmed
        );
    }

    private void verifySameOrderRequest(
            PaymentOrder existing,
            String userEmail,
            CreatePaymentOrderRequest request
    ) {
        verifyOwner(existing, userEmail);
        if (!existing.getRazorpayOrderId().startsWith("demo_")
                || !existing.getSlot().getId().equals(request.slotId())
                || !existing.getSlot().getLocation().getId().equals(request.locationId())
                || !existing.getBookingDate().equals(request.bookingDate())
                || !existing.getEntryTime().equals(request.entryTime())
                || !existing.getExitTime().equals(request.exitTime())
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

    private DemoPaymentOrderResponse toResponse(PaymentOrder order) {
        return new DemoPaymentOrderResponse(
                order.getRazorpayOrderId(),
                order.getTotalAmount(),
                order.getCurrency(),
                order.getSlot().getLocation().getLocationName(),
                order.getSlot().getSlotNumber(),
                order.getBookingDate(),
                order.getEntryTime(),
                order.getExitTime()
        );
    }
}
