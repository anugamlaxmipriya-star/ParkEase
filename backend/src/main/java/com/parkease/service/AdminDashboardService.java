package com.parkease.service;

import com.parkease.dto.admin.DashboardStatsResponse;
import com.parkease.entity.BookingStatus;
import com.parkease.entity.PaymentStatus;
import com.parkease.entity.SlotStatus;
import com.parkease.repository.BookingRepository;
import com.parkease.repository.ParkingLocationRepository;
import com.parkease.repository.ParkingSlotRepository;
import com.parkease.repository.PaymentRepository;
import com.parkease.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Aggregates operational metrics for the administrator dashboard.
 */
@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final ParkingLocationRepository locationRepository;
    private final ParkingSlotRepository slotRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;

    public AdminDashboardService(
            UserRepository userRepository,
            ParkingLocationRepository locationRepository,
            ParkingSlotRepository slotRepository,
            BookingRepository bookingRepository,
            PaymentRepository paymentRepository
    ) {
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.slotRepository = slotRepository;
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {
        BigDecimal totalRevenue = paymentRepository.sumAmountByPaymentStatus(PaymentStatus.PAID);
        return new DashboardStatsResponse(
                userRepository.count(),
                locationRepository.count(),
                slotRepository.count(),
                slotRepository.countByStatus(SlotStatus.AVAILABLE),
                slotRepository.countByStatus(SlotStatus.OCCUPIED),
                slotRepository.countByStatus(SlotStatus.RESERVED),
                bookingRepository.count(),
                bookingRepository.countByBookingStatus(BookingStatus.CONFIRMED),
                bookingRepository.countByBookingStatus(BookingStatus.ACTIVE),
                bookingRepository.countByBookingStatus(BookingStatus.COMPLETED),
                bookingRepository.countByBookingStatus(BookingStatus.CANCELLED),
                totalRevenue != null ? totalRevenue : BigDecimal.ZERO
        );
    }
}
