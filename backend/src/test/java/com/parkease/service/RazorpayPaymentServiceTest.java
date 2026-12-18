package com.parkease.service;

import com.parkease.dto.booking.BookingRequest;
import com.parkease.dto.booking.BookingResponse;
import com.parkease.dto.payment.CreatePaymentOrderRequest;
import com.parkease.dto.payment.VerifyRazorpayPaymentRequest;
import com.parkease.entity.Booking;
import com.parkease.entity.PaymentMethod;
import com.parkease.entity.PaymentOrder;
import com.parkease.entity.PaymentOrderStatus;
import com.parkease.entity.ParkingLocation;
import com.parkease.entity.ParkingSlot;
import com.parkease.entity.SlotStatus;
import com.parkease.entity.SlotType;
import com.parkease.entity.User;
import com.parkease.exception.BadRequestException;
import com.parkease.exception.ConflictException;
import com.parkease.repository.PaymentOrderRepository;
import com.parkease.repository.ParkingSlotRepository;
import com.parkease.service.RazorpayGateway.GatewayOrder;
import com.parkease.service.RazorpayGateway.GatewayPayment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RazorpayPaymentServiceTest {

    private static final String EMAIL = "driver@parkease.test";
    private static final String KEY_ID = "rzp_test_public";
    private static final String KEY_SECRET = "test-secret";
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
    @Mock
    private RazorpayGateway razorpayGateway;

    private RazorpayPaymentService paymentService;
    private User user;
    private ParkingSlot slot;

    @BeforeEach
    void setUp() {
        paymentService = new RazorpayPaymentService(
                paymentOrderRepository,
                slotRepository,
                bookingService,
                userService,
                razorpayGateway,
                KEY_ID,
                KEY_SECRET
        );
        user = new User("Test Driver", EMAIL, "+910000000000", "not-used", null);
        slot = createSlot();
    }

    @Test
    void createOrderStoresPendingReservationUsingServerCalculatedAmount() {
        when(paymentOrderRepository.findByIdempotencyKey("request-1")).thenReturn(Optional.empty());
        when(slotRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(slot));
        when(bookingService.quoteBooking(12L, BOOKING_DATE, ENTRY_TIME, EXIT_TIME))
                .thenReturn(new BigDecimal("50.00"));
        when(paymentOrderRepository.existsOverlappingPendingOrder(
                eq(12L), eq(BOOKING_DATE), eq(PaymentOrderStatus.PENDING), any(LocalDateTime.class),
                eq(ENTRY_TIME), eq(EXIT_TIME)
        )).thenReturn(false);
        when(userService.getUserEntityByEmail(EMAIL)).thenReturn(user);
        when(razorpayGateway.createOrder(eq(5000L), any(String.class), any(Map.class)))
                .thenReturn(new GatewayOrder("order_test_1", 5000L, "INR"));
        when(paymentOrderRepository.save(any(PaymentOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = paymentService.createOrder(EMAIL, createOrderRequest("request-1"));

        assertEquals("order_test_1", response.orderId());
        assertEquals(5000L, response.amount());
        assertEquals(KEY_ID, response.keyId());
        assertEquals("Hyderabad Demo Parking", response.locationName());
        verify(paymentOrderRepository).save(any(PaymentOrder.class));
    }

    @Test
    void createOrderRejectsClientAmountThatDoesNotMatchServerQuote() {
        when(paymentOrderRepository.findByIdempotencyKey("request-1")).thenReturn(Optional.empty());
        when(slotRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(slot));
        when(bookingService.quoteBooking(12L, BOOKING_DATE, ENTRY_TIME, EXIT_TIME))
                .thenReturn(new BigDecimal("50.00"));

        assertThrows(ConflictException.class, () -> paymentService.createOrder(
                EMAIL,
                new CreatePaymentOrderRequest(
                        3L, 12L, BOOKING_DATE, ENTRY_TIME, EXIT_TIME,
                        PaymentMethod.CARD, new BigDecimal("1.00"), "request-1"
                )
        ));

        verify(razorpayGateway, never()).createOrder(anyLong(), any(String.class), any(Map.class));
        verify(paymentOrderRepository, never()).save(any(PaymentOrder.class));
    }

    @Test
    void verifiesCapturedPaymentBeforeCreatingConfirmedBooking() throws Exception {
        PaymentOrder order = createPendingOrder();
        when(paymentOrderRepository.findByRazorpayOrderIdForUpdate("order_test_1"))
                .thenReturn(Optional.of(order));
        when(razorpayGateway.fetchPayment("pay_test_1"))
                .thenReturn(new GatewayPayment("pay_test_1", "order_test_1", 5000L, "INR", "captured", "card"));
        BookingResponse confirmed = bookingResponse(91L);
        when(bookingService.createBooking(
                eq(EMAIL), any(BookingRequest.class), eq("RAZORPAY_TEST"), eq("pay_test_1")
        )).thenReturn(confirmed);
        when(bookingService.findBookingOrThrow(91L)).thenReturn(new Booking());

        BookingResponse response = paymentService.verifyPayment(
                EMAIL,
                new VerifyRazorpayPaymentRequest(
                        "order_test_1",
                        "pay_test_1",
                        signature("order_test_1", "pay_test_1")
                )
        );

        assertEquals(91L, response.id());
        assertEquals(PaymentOrderStatus.PAID, order.getStatus());
        assertEquals("pay_test_1", order.getRazorpayPaymentId());
        verify(bookingService).createBooking(
                EMAIL,
                new BookingRequest(12L, BOOKING_DATE, ENTRY_TIME, EXIT_TIME, PaymentMethod.CARD),
                "RAZORPAY_TEST",
                "pay_test_1"
        );
        verify(paymentOrderRepository).save(order);
    }

    @Test
    void rejectsInvalidSignatureWithoutCreatingBooking() {
        PaymentOrder order = createPendingOrder();
        when(paymentOrderRepository.findByRazorpayOrderIdForUpdate("order_test_1"))
                .thenReturn(Optional.of(order));

        assertThrows(BadRequestException.class, () -> paymentService.verifyPayment(
                EMAIL,
                new VerifyRazorpayPaymentRequest("order_test_1", "pay_test_1", "invalid")
        ));

        assertEquals(PaymentOrderStatus.PENDING, order.getStatus());
        verify(razorpayGateway, never()).fetchPayment(any(String.class));
        verify(bookingService, never()).createBooking(
                any(String.class), any(BookingRequest.class), any(String.class), any(String.class)
        );
    }

    @Test
    void rejectsUncapturedPaymentWithoutCreatingBooking() throws Exception {
        PaymentOrder order = createPendingOrder();
        when(paymentOrderRepository.findByRazorpayOrderIdForUpdate("order_test_1"))
                .thenReturn(Optional.of(order));
        when(razorpayGateway.fetchPayment("pay_test_1"))
                .thenReturn(new GatewayPayment("pay_test_1", "order_test_1", 5000L, "INR", "failed", "card"));

        assertThrows(BadRequestException.class, () -> paymentService.verifyPayment(
                EMAIL,
                new VerifyRazorpayPaymentRequest(
                        "order_test_1",
                        "pay_test_1",
                        signature("order_test_1", "pay_test_1")
                )
        ));

        assertEquals(PaymentOrderStatus.PENDING, order.getStatus());
        verify(bookingService, never()).createBooking(
                any(String.class), any(BookingRequest.class), any(String.class), any(String.class)
        );
    }

    @Test
    void cancellingCheckoutMarksOrderFailedWithoutCreatingBooking() {
        PaymentOrder order = createPendingOrder();
        when(paymentOrderRepository.findByRazorpayOrderIdForUpdate("order_test_1"))
                .thenReturn(Optional.of(order));

        paymentService.cancelOrder(EMAIL, "order_test_1");

        assertEquals(PaymentOrderStatus.FAILED, order.getStatus());
        verify(paymentOrderRepository).save(order);
        verify(bookingService, never()).createBooking(
                any(String.class), any(BookingRequest.class), any(String.class), any(String.class)
        );
    }

    @Test
    void rejectsLiveKeyIdentifiers() {
        RazorpayPaymentService liveKeyService = new RazorpayPaymentService(
                paymentOrderRepository,
                slotRepository,
                bookingService,
                userService,
                razorpayGateway,
                "rzp_live_not-allowed",
                KEY_SECRET
        );

        assertThrows(ConflictException.class, () -> liveKeyService.createOrder(
                EMAIL,
                createOrderRequest("request-1")
        ));
    }

    private CreatePaymentOrderRequest createOrderRequest(String idempotencyKey) {
        return new CreatePaymentOrderRequest(
                3L, 12L, BOOKING_DATE, ENTRY_TIME, EXIT_TIME,
                PaymentMethod.CARD, new BigDecimal("50.00"), idempotencyKey
        );
    }

    private PaymentOrder createPendingOrder() {
        PaymentOrder order = new PaymentOrder();
        order.setRazorpayOrderId("order_test_1");
        order.setIdempotencyKey("request-1");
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

    private String signature(String orderId, String paymentId) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(KEY_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(
                mac.doFinal((orderId + "|" + paymentId).getBytes(StandardCharsets.UTF_8))
        );
    }
}
