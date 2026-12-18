package com.parkease.dto.admin;

import java.math.BigDecimal;

public record DashboardStatsResponse(
        long totalUsers,
        long totalLocations,
        long totalSlots,
        long availableSlots,
        long occupiedSlots,
        long reservedSlots,
        long totalBookings,
        long confirmedBookings,
        long activeBookings,
        long completedBookings,
        long cancelledBookings,
        BigDecimal totalRevenue
) {
}
