package com.parkease.dto.parking;

import com.parkease.entity.SlotStatus;
import com.parkease.entity.SlotType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SlotRequest(
        @NotBlank(message = "Slot number is required")
        @Size(max = 20, message = "Slot number must not exceed 20 characters")
        String slotNumber,

        SlotType slotType,

        SlotStatus status
) {
}
