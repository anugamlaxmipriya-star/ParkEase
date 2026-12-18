package com.parkease.dto.parking;

import com.parkease.entity.SlotStatus;
import jakarta.validation.constraints.NotNull;

public record SlotStatusUpdateRequest(
        @NotNull(message = "Slot status is required")
        SlotStatus status
) {
}
