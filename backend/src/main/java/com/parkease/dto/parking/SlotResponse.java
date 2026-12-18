package com.parkease.dto.parking;

import com.parkease.entity.ParkingSlot;
import com.parkease.entity.SlotStatus;
import com.parkease.entity.SlotType;

public record SlotResponse(
        Long id,
        Long locationId,
        String locationName,
        String slotNumber,
        SlotType slotType,
        SlotStatus status,
        boolean availableForWindow
) {
    public static SlotResponse from(ParkingSlot slot, boolean availableForWindow) {
        return new SlotResponse(
                slot.getId(),
                slot.getLocation().getId(),
                slot.getLocation().getLocationName(),
                slot.getSlotNumber(),
                slot.getSlotType(),
                slot.getStatus(),
                availableForWindow
        );
    }
}
