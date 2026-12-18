package com.parkease.controller;

import com.parkease.dto.parking.SlotRequest;
import com.parkease.dto.parking.SlotResponse;
import com.parkease.dto.parking.SlotStatusUpdateRequest;
import com.parkease.service.ParkingSlotService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for inspecting and managing individual parking slots.
 */
@RestController
@RequestMapping("/api/slots")
public class SlotController {

    private final ParkingSlotService slotService;

    public SlotController(ParkingSlotService slotService) {
        this.slotService = slotService;
    }

    @GetMapping("/{slotId}")
    public ResponseEntity<SlotResponse> getSlot(@PathVariable Long slotId) {
        return ResponseEntity.ok(slotService.getSlotById(slotId));
    }

    @PutMapping("/{slotId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SlotResponse> updateSlot(
            @PathVariable Long slotId,
            @Valid @RequestBody SlotRequest request
    ) {
        return ResponseEntity.ok(slotService.updateSlot(slotId, request));
    }

    @PatchMapping("/{slotId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SlotResponse> updateSlotStatus(
            @PathVariable Long slotId,
            @Valid @RequestBody SlotStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(slotService.updateSlotStatus(slotId, request.status()));
    }

    @DeleteMapping("/{slotId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteSlot(@PathVariable Long slotId) {
        slotService.deleteSlot(slotId);
        return ResponseEntity.noContent().build();
    }
}
