package com.parkease.service;

import com.parkease.dto.booking.BookingRequest;
import com.parkease.dto.booking.BookingResponse;
import com.parkease.dto.payment.CreatePaymentOrderRequest;
import com.parkease.dto.payment.DemoPaymentOutcome;
import com.parkease.entity.Booking;
import com.parkease.entity.PaymentMethod;
import com.parkease.entity.PaymentOrder;
import com.parkease.entity.PaymentOrderStatus;
import com.parkease.entity.PaymentStatus;
import com.parkease.entity.ParkingLocation;
import com.parkease.entity.ParkingSlot;
import com.parkease.entity.SlotStatus;
import com.parkease.entity.SlotType;
import com.parkease.entity.User;
import com.parkease.exception.ConflictException;
import com.parkease.repository.PaymentOrderRepository;
import com.parkease.repository.ParkingSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DemoPaymentServiceTest {

    private static final String EMAIL = "driver@parkease.test";
    private static final LocalDate BOOKING_DATE = LocalDate.now().plusDays(1);
    private static final LocalTime ENTRY_TIME = LocalTime.of(9, 0);
    private static final LocalTime EXIT_TIME = LocalTime.of(10, 0);

    @Mock
    private PaymentOrderRepository paymentOrderRepository;
    @Mock
    private ParkingSlotRepository slotRepository;
    @Mock
    private BookingService bookingService;
    @Mock
    private UserService userService;

    private DemoPaymentService demoPaymentService;
    private User user;
    private ParkingSlot slot;

    @BeforeEach
    void setUp() {
        demoPaymentService = new DemoPaymentService(
                paymentOrderRepository, slotRepository, bookingService, userService);
        user = new User("Test Driver", EMAIL, "+910000000000", "not-used", null);
        slot = createSlot();
    }

    @Test
    void createsPendingOrderWithServerCalculatedAmount() {
        when(paymentOrderRepository.findByIdempotencyKey("DEMO_request-1")).thenReturn(Optional.empty());
        when(slotRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(slot));
        when(bookingService.quoteBooking(12L, BOOKING_DATE, ENTRY_TIME, EXIT_TIME))
                .thenReturn(new BigDecimal("50.00"));
        when(paymentOrderRepository.existsOverlappingPendingOrder(
                eq(12L), eq(BOOKING_DATE), eq(PaymentOrderStatus.PENDING), any(LocalDateTime.class),
                eq(ENTRY_TIME), eq(EXIT_TIME)
        )).thenReturn(false);
        when(userService.getUserEntityByEmail(EMAIL)).thenReturn(user);
        when(paymentOrderRepository.save(any(PaymentOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = demoPaymentService.createOrder(EMAIL, createOrderRequest("request-1", "50.00"));

        assertEquals(new BigDecimal("50.00"), response.amount());
        assertEquals("INR", response.currency());
        assertEquals("Hyderabad Demo Parking", response.locationName());
        verify(paymentOrderRepository).save(any(PaymentOrder.class));
    }

    @Test
    void rejectsClientAmountThatDoesNotMatchParkingQuote() {
        when(paymentOrderRepository.findByIdempotencyKey("DEMO_request-1")).thenReturn(Optional.empty());
        when(slotRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(slot));
        when(bookingService.quoteBooking(12L, BOOKING_DATE, ENTRY_TIME, EXIT_TIME))
                .thenReturn(new BigDecimal("50.00"));

        assertThrows(ConflictException.class, () -> demoPaymentService.createOrder(
                EMAIL, createOrderRequest("request-1", "1.00")));

        verify(paymentOrderRepository, never()).save(any(PaymentOrder.class));
    }

    @Test
    void successfulSimulationCreatesConfirmedBookingWithDemoSuccessStatus() {
        PaymentOrder order = createPendingOrder();
        BookingResponse confirmed = bookingResponse(91L);
        when(paymentOrderRepository.findByRazorpayOrderIdForUpdate("demo_order_1"))
                .thenReturn(Optional.of(order));
        when(bookingService.createBooking(
                eq(EMAIL),
                any(BookingRequest.class),
                eq("DEMO_SIMULATOR"),
                any(String.class),
                eq(PaymentStatus.DEMO_SUCCESS)
        )).thenReturn(confirmed);
        when(bookingService.findBookingOrThrow(91L)).thenReturn(new Booking());

        var result = demoPaymentService.simulate(EMAIL, "demo_order_1", DemoPaymentOutcome.SUCCESS);

        assertEquals("SUCCESS", result.status());
        assertEquals(91L, result.booking().id());
        assertEquals(PaymentOrderStatus.PAID, order.getStatus());
        verify(bookingService).createBooking(
                eq(EMAIL),
                eq(new BookingRequest(12L, BOOKING_DATE, ENTRY_TIME, EXIT_TIME, PaymentMethod.CARD)),
                eq("DEMO_SIMULATOR"),
                argThat(reference -> reference != null && reference.matches("DEMO-[0-9a-f]{32}")),
                eq(PaymentStatus.DEMO_SUCCESS)
        );
        verify(paymentOrderRepository).save(order);
    }

    @Test
    void failedSimulationDoesNotCreateOrConfirmBooking() {
        PaymentOrder order = createPendingOrder();
        when(paymentOrderRepository.findByRazorpayOrderIdForUpdate("demo_order_1"))
                .thenReturn(Optional.of(order));

        var result = demoPaymentService.simulate(EMAIL, "demo_order_1", DemoPaymentOutcome.FAILED);

        assertEquals("FAILED", result.status());
        assertNull(result.booking());
        assertEquals(PaymentOrderStatus.FAILED, order.getStatus());
        verify(paymentOrderRepository).save(order);
        verify(bookingService, never()).createBooking(
                any(String.class),
                any(BookingRequest.class),
                any(String.class),
                any(String.class),
                any(PaymentStatus.class)
        );
    }

    private CreatePaymentOrderRequest createOrderRequest(String idempotencyKey, String amount) {
        return new CreatePaymentOrderRequest(
                3L, 12L, BOOKING_DATE, ENTRY_TIME, EXIT_TIME,
                PaymentMethod.CARD, new BigDecimal(amount), idempotencyKey
        );
    }

    private PaymentOrder createPendingOrder() {
        PaymentOrder order = new PaymentOrder();
        order.setRazorpayOrderId("demo_order_1");
        order.setIdempotencyKey("DEMO_request-1");
        order.setUser(user);
        order.setSlot(slot);
        order.setBookingDate(BOOKING_DATE);
        order.setEntryTime(ENTRY_TIME);
        order.setExitTime(EXIT_TIME);
        order.setTotalAmount(new BigDecimal("50.00"));
        order.setCurrency("INR");
        order.setPreferredPaymentMethod(PaymentMethod.CARD);
        order.setStatus(PaymentOrderStatus.PENDING);
        order.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        return order;
    }

    private ParkingSlot createSlot() {
        ParkingLocation location = new ParkingLocation();
        location.setId(3L);
        location.setLocationName("Hyderabad Demo Parking");
        location.setAddress("Test Address");
        location.setPricePerHour(new BigDecimal("50.00"));

        ParkingSlot parkingSlot = new ParkingSlot(location, "A1", SlotType.STANDARD, SlotStatus.AVAILABLE);
        parkingSlot.setId(12L);
        return parkingSlot;
    }

    private BookingResponse bookingResponse(Long id) {
        return new BookingResponse(
                id, "PK-TEST0001", 5L, "Test Driver", EMAIL,
                3L, "Hyderabad Demo Parking", "Test Address",
                12L, "A1", SlotType.STANDARD, BOOKING_DATE, ENTRY_TIME, EXIT_TIME,
                new BigDecimal("50.00"), com.parkease.entity.BookingStatus.CONFIRMED, null, LocalDateTime.now()
        );
    }
}
