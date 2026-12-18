package com.parkease.dto.parking;

import com.parkease.entity.ParkingLocation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LocationResponse(
        Long id,
        String locationName,
        String country,
        String state,
        String district,
        String city,
        String area,
        String landmark,
        String pincode,
        String address,
        Integer totalSlots,
        long availableSlots,
        long occupiedSlots,
        long reservedSlots,
        BigDecimal pricePerHour,
        String description,
        LocalDateTime createdAt
) {
    public static LocationResponse from(
            ParkingLocation location,
            long availableSlots,
            long occupiedSlots,
            long reservedSlots
    ) {
        return new LocationResponse(
                location.getId(),
                location.getLocationName(),
                location.getCountry(),
                location.getState(),
                location.getDistrict(),
                location.getCity(),
                location.getArea(),
                location.getLandmark(),
                location.getPincode(),
                location.getAddress(),
                location.getTotalSlots(),
                availableSlots,
                occupiedSlots,
                reservedSlots,
                location.getPricePerHour(),
                location.getDescription(),
                location.getCreatedAt()
        );
    }
}
