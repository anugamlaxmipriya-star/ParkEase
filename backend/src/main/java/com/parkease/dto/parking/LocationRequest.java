package com.parkease.dto.parking;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record LocationRequest(
        @NotBlank(message = "Location name is required")
        @Size(max = 150, message = "Location name must not exceed 150 characters")
        String locationName,

        @Size(max = 60, message = "Country must not exceed 60 characters")
        String country,

        @Size(max = 80, message = "State must not exceed 80 characters")
        String state,

        @Size(max = 80, message = "District must not exceed 80 characters")
        String district,

        @Size(max = 80, message = "City must not exceed 80 characters")
        String city,

        @Size(max = 100, message = "Area must not exceed 100 characters")
        String area,

        @Size(max = 150, message = "Landmark must not exceed 150 characters")
        String landmark,

        @Size(max = 10, message = "PIN code must not exceed 10 characters")
        String pincode,

        @NotBlank(message = "Address is required")
        @Size(max = 255, message = "Address must not exceed 255 characters")
        String address,

        @Min(value = 0, message = "Total slots cannot be negative")
        Integer totalSlots,

        @NotNull(message = "Price per hour is required")
        @DecimalMin(value = "0.01", message = "Price per hour must be greater than zero")
        BigDecimal pricePerHour,

        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description
) {
}
