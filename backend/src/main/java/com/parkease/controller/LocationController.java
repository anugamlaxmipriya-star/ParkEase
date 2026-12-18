package com.parkease.controller;

import com.parkease.dto.parking.LocationRequest;
import com.parkease.dto.parking.LocationResponse;
import com.parkease.dto.parking.SlotRequest;
import com.parkease.dto.parking.SlotResponse;
import com.parkease.entity.SlotStatus;
import com.parkease.entity.SlotType;
import com.parkease.service.ParkingLocationService;
import com.parkease.service.ParkingSlotService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * REST endpoints for searching Indian parking locations by state, district, and area/landmark,
 * and inspecting or managing their parking bays.
 */
@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final ParkingLocationService locationService;
    private final ParkingSlotService slotService;

    public LocationController(ParkingLocationService locationService, ParkingSlotService slotService) {
        this.locationService = locationService;
        this.slotService = slotService;
    }

    @GetMapping
    public ResponseEntity<List<LocationResponse>> getLocations(
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(locationService.getLocations(state, district, search));
    }

    @GetMapping("/states")
    public ResponseEntity<List<String>> getStates() {
        return ResponseEntity.ok(locationService.getStates());
    }

    @GetMapping("/districts")
    public ResponseEntity<List<String>> getDistricts(@RequestParam(required = false) String state) {
        return ResponseEntity.ok(locationService.getDistricts(state));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocationResponse> getLocationById(@PathVariable Long id) {
        return ResponseEntity.ok(locationService.getLocationById(id));
    }

    @GetMapping("/{id}/slots")
    public ResponseEntity<List<SlotResponse>> getLocationSlots(
            @PathVariable Long id,
            @RequestParam(required = false) SlotStatus status,
            @RequestParam(required = false) SlotType slotType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime entryTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime exitTime
    ) {
        return ResponseEntity.ok(slotService.getSlotsByLocation(id, status, slotType, date, entryTime, exitTime));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LocationResponse> createLocation(@Valid @RequestBody LocationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(locationService.createLocation(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LocationResponse> updateLocation(
            @PathVariable Long id,
            @Valid @RequestBody LocationRequest request
    ) {
        return ResponseEntity.ok(locationService.updateLocation(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteLocation(@PathVariable Long id) {
        locationService.deleteLocation(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/slots")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SlotResponse> addSlot(
            @PathVariable Long id,
            @Valid @RequestBody SlotRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(slotService.addSlot(id, request));
    }
}
