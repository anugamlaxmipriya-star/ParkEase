package com.parkease.service;

import com.parkease.dto.booking.BookingRequest;
import com.parkease.dto.booking.BookingResponse;
import com.parkease.entity.Booking;
import com.parkease.entity.BookingStatus;
import com.parkease.entity.ParkingSlot;
import com.parkease.entity.Payment;
import com.parkease.entity.PaymentMethod;
import com.parkease.entity.PaymentStatus;
import com.parkease.entity.SlotStatus;
import com.parkease.entity.User;
import com.parkease.exception.BadRequestException;
import com.parkease.exception.ConflictException;
import com.parkease.exception.ForbiddenException;
import com.parkease.exception.ResourceNotFoundException;
import com.parkease.repository.BookingRepository;
import com.parkease.repository.ParkingSlotRepository;
import com.parkease.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

/**
 * Orchestrates parking reservations, overlap validation, pricing, checkout payments, and status transitions.
 */
@Service
public class BookingService {

    private static final EnumSet<BookingStatus> BLOCKING_STATUSES =
            EnumSet.of(BookingStatus.CONFIRMED, BookingStatus.ACTIVE);

    private final BookingRepository bookingRepository;
    private final ParkingSlotRepository slotRepository;
    private final PaymentRepository paymentRepository;
    private final UserService userService;
    private final ParkingSlotService slotService;

    public BookingService(
            BookingRepository bookingRepository,
            ParkingSlotRepository slotRepository,
            PaymentRepository paymentRepository,
            UserService userService,
            ParkingSlotService slotService
    ) {
        this.bookingRepository = bookingRepository;
        this.slotRepository = slotRepository;
        this.paymentRepository = paymentRepository;
        this.userService = userService;
        this.slotService = slotService;
    }

    @Transactional(readOnly = true)
    public BigDecimal quoteBooking(
            Long slotId,
            LocalDate bookingDate,
            LocalTime entryTime,
            LocalTime exitTime
    ) {
        validateBookingWindow(bookingDate, entryTime, exitTime);
        ParkingSlot slot = slotService.findSlotOrThrow(slotId);
        validateSlotCanBeBooked(slot, bookingDate, entryTime, exitTime);
        return calculateTotalAmount(slot.getLocation().getPricePerHour(), entryTime, exitTime);
    }

    @Transactional
    public BookingResponse createBooking(
            String userEmail,
            BookingRequest request,
            String paymentProvider,
            String transactionRef
    ) {
        return createBooking(userEmail, request, paymentProvider, transactionRef, PaymentStatus.PAID);
    }

    @Transactional
    public BookingResponse createBooking(
            String userEmail,
            BookingRequest request,
            String paymentProvider,
            String transactionRef,
            PaymentStatus paymentStatus
    ) {
        validateBookingWindow(request.bookingDate(), request.entryTime(), request.exitTime());

        User user = userService.getUserEntityByEmail(userEmail);
        ParkingSlot slot = slotService.findSlotOrThrow(request.slotId());
        validateSlotCanBeBooked(slot, request.bookingDate(), request.entryTime(), request.exitTime());

        BigDecimal totalAmount = calculateTotalAmount(
                slot.getLocation().getPricePerHour(),
                request.entryTime(),
                request.exitTime()
        );

        Booking booking = new Booking();
        booking.setBookingCode(generateUniqueBookingCode());
        booking.setUser(user);
        booking.setSlot(slot);
        booking.setBookingDate(request.bookingDate());
        booking.setEntryTime(request.entryTime());
        booking.setExitTime(request.exitTime());
        booking.setTotalAmount(totalAmount);
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        Booking savedBooking = bookingRepository.save(booking);

        Payment payment = new Payment();
        payment.setBooking(savedBooking);
        payment.setAmount(totalAmount);
        payment.setPaymentMethod(request.paymentMethod() != null ? request.paymentMethod() : PaymentMethod.CARD);
        payment.setPaymentStatus(paymentStatus);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setTransactionRef(transactionRef);
        payment.setPaymentProvider(paymentProvider);

        Payment savedPayment = paymentRepository.save(payment);
        savedBooking.setPayment(savedPayment);

        return BookingResponse.from(savedBooking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(String userEmail, BookingStatus status) {
        User user = userService.getUserEntityByEmail(userEmail);
        List<Booking> bookings = (status == null)
                ? bookingRepository.findByUserIdOrderByBookingDateDescEntryTimeDesc(user.getId())
                : bookingRepository.findByUserIdAndBookingStatusOrderByBookingDateDescEntryTimeDesc(user.getId(), status);
        return bookings.stream().map(BookingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long bookingId, String userEmail, boolean isAdmin) {
        Booking booking = findBookingOrThrow(bookingId);
        verifyAccess(booking, userEmail, isAdmin);
        return BookingResponse.from(booking);
    }

    @Transactional(readOnly = true)
    public BookingResponse getBookingByCode(String bookingCode, String userEmail, boolean isAdmin) {
        Booking booking = bookingRepository.findByBookingCode(bookingCode.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with code: " + bookingCode));
        verifyAccess(booking, userEmail, isAdmin);
        return BookingResponse.from(booking);
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId, String userEmail, boolean isAdmin) {
        Booking booking = findBookingOrThrow(bookingId);
        verifyAccess(booking, userEmail, isAdmin);

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking is already cancelled");
        }
        if (booking.getBookingStatus() == BookingStatus.COMPLETED) {
            throw new BadRequestException("Completed bookings cannot be cancelled");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);

        ParkingSlot slot = booking.getSlot();
        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            slot.setStatus(SlotStatus.AVAILABLE);
            slotRepository.save(slot);
        }

        Payment payment = booking.getPayment();
        if (payment != null && payment.getPaymentStatus() == PaymentStatus.PAID) {
            payment.setPaymentStatus(PaymentStatus.REFUNDED);
            paymentRepository.save(payment);
        }

        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponse updateBookingStatus(Long bookingId, BookingStatus newStatus) {
        Booking booking = findBookingOrThrow(bookingId);
        BookingStatus currentStatus = booking.getBookingStatus();

        if (currentStatus == newStatus) {
            return BookingResponse.from(booking);
        }
        if (currentStatus == BookingStatus.CANCELLED || currentStatus == BookingStatus.COMPLETED) {
            throw new BadRequestException("Cannot change status of a " + currentStatus + " booking");
        }

        booking.setBookingStatus(newStatus);
        ParkingSlot slot = booking.getSlot();

        switch (newStatus) {
            case ACTIVE -> {
                slot.setStatus(SlotStatus.OCCUPIED);
                slotRepository.save(slot);
            }
            case COMPLETED -> {
                slot.setStatus(SlotStatus.AVAILABLE);
                slotRepository.save(slot);
            }
            case CANCELLED -> {
                slot.setStatus(SlotStatus.AVAILABLE);
                slotRepository.save(slot);
                Payment payment = booking.getPayment();
                if (payment != null && payment.getPaymentStatus() == PaymentStatus.PAID) {
                    payment.setPaymentStatus(PaymentStatus.REFUNDED);
                    paymentRepository.save(payment);
                }
            }
            case CONFIRMED -> {
                // Keep confirmed state
            }
        }

        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings(BookingStatus status) {
        List<Booking> bookings = (status == null)
                ? bookingRepository.findAllByOrderByCreatedAtDesc()
                : bookingRepository.findByBookingStatusOrderByBookingDateDescEntryTimeDesc(status);
        return bookings.stream().map(BookingResponse::from).toList();
    }

    public Booking findBookingOrThrow(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));
    }

    public void verifyAccess(Booking booking, String userEmail, boolean isAdmin) {
        if (!isAdmin && !booking.getUser().getEmail().equalsIgnoreCase(userEmail)) {
            throw new ForbiddenException("You do not have permission to access this booking");
        }
    }

    private void validateBookingWindow(LocalDate bookingDate, LocalTime entryTime, LocalTime exitTime) {
        if (bookingDate.isBefore(LocalDate.now())) {
            throw new BadRequestException("Booking date cannot be in the past");
        }
        if (!exitTime.isAfter(entryTime)) {
            throw new BadRequestException("Exit time must be after entry time");
        }
        long minutes = Duration.between(entryTime, exitTime).toMinutes();
        if (minutes < 30) {
            throw new BadRequestException("Minimum booking duration is 30 minutes");
        }
    }

    private void validateSlotCanBeBooked(
            ParkingSlot slot,
            LocalDate bookingDate,
            LocalTime entryTime,
            LocalTime exitTime
    ) {
        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new ConflictException("Parking slot '" + slot.getSlotNumber() + "' is currently " + slot.getStatus());
        }

        boolean overlaps = bookingRepository.existsOverlappingBooking(
                slot.getId(),
                bookingDate,
                entryTime,
                exitTime,
                BLOCKING_STATUSES
        );
        if (overlaps) {
            throw new ConflictException("Parking slot '" + slot.getSlotNumber()
                    + "' is already booked for the selected date and time window");
        }
    }

    private BigDecimal calculateTotalAmount(BigDecimal pricePerHour, LocalTime entryTime, LocalTime exitTime) {
        long minutes = Duration.between(entryTime, exitTime).toMinutes();
        return pricePerHour
                .multiply(BigDecimal.valueOf(minutes))
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    private String generateUniqueBookingCode() {
        String code;
        do {
            code = "PK-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (bookingRepository.findByBookingCode(code).isPresent());
        return code;
    }

}
