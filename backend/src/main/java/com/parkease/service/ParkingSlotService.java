package com.parkease.service;

import com.parkease.dto.parking.SlotRequest;
import com.parkease.dto.parking.SlotResponse;
import com.parkease.entity.BookingStatus;
import com.parkease.entity.ParkingLocation;
import com.parkease.entity.ParkingSlot;
import com.parkease.entity.SlotStatus;
import com.parkease.entity.SlotType;
import com.parkease.exception.BadRequestException;
import com.parkease.exception.ConflictException;
import com.parkease.exception.ResourceNotFoundException;
import com.parkease.repository.BookingRepository;
import com.parkease.repository.ParkingLocationRepository;
import com.parkease.repository.ParkingSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages individual parking slots and time-window availability lookups.
 */
@Service
public class ParkingSlotService {

    private static final EnumSet<BookingStatus> BLOCKING_STATUSES =
            EnumSet.of(BookingStatus.CONFIRMED, BookingStatus.ACTIVE);

    private final ParkingSlotRepository slotRepository;
    private final ParkingLocationRepository locationRepository;
    private final ParkingLocationService locationService;
    private final BookingRepository bookingRepository;

    public ParkingSlotService(
            ParkingSlotRepository slotRepository,
            ParkingLocationRepository locationRepository,
            ParkingLocationService locationService,
            BookingRepository bookingRepository
    ) {
        this.slotRepository = slotRepository;
        this.locationRepository = locationRepository;
        this.locationService = locationService;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> getSlotsByLocation(
            Long locationId,
            SlotStatus status,
            SlotType slotType,
            LocalDate date,
            LocalTime entryTime,
            LocalTime exitTime
    ) {
        locationService.findLocationOrThrow(locationId);

        boolean hasWindowQuery = (date != null || entryTime != null || exitTime != null);
        if (hasWindowQuery && (date == null || entryTime == null || exitTime == null)) {
            throw new BadRequestException("date, entryTime, and exitTime must all be provided together");
        }
        if (hasWindowQuery && !exitTime.isAfter(entryTime)) {
            throw new BadRequestException("exitTime must be after entryTime");
        }

        List<ParkingSlot> slots = slotRepository.findByLocationIdOrderBySlotNumberAsc(locationId);

        Set<Long> bookedSlotIds = hasWindowQuery
                ? new HashSet<>(bookingRepository.findBookedSlotIdsForWindow(
                        locationId, date, entryTime, exitTime, BLOCKING_STATUSES))
                : Set.of();

        return slots.stream()
                .filter(slot -> status == null || slot.getStatus() == status)
                .filter(slot -> slotType == null || slot.getSlotType() == slotType)
                .map(slot -> {
                    boolean available = slot.getStatus() == SlotStatus.AVAILABLE && !bookedSlotIds.contains(slot.getId());
                    return SlotResponse.from(slot, available);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public SlotResponse getSlotById(Long slotId) {
        ParkingSlot slot = findSlotOrThrow(slotId);
        return SlotResponse.from(slot, slot.getStatus() == SlotStatus.AVAILABLE);
    }

    @Transactional
    public SlotResponse addSlot(Long locationId, SlotRequest request) {
        ParkingLocation location = locationService.findLocationOrThrow(locationId);
        String normalizedSlotNumber = request.slotNumber().trim().toUpperCase();

        if (slotRepository.existsByLocationIdAndSlotNumberIgnoreCase(locationId, normalizedSlotNumber)) {
            throw new ConflictException("Slot '" + normalizedSlotNumber + "' already exists at this location");
        }

        ParkingSlot slot = new ParkingSlot(
                location,
                normalizedSlotNumber,
                request.slotType() != null ? request.slotType() : SlotType.STANDARD,
                request.status() != null ? request.status() : SlotStatus.AVAILABLE
        );

        ParkingSlot saved = slotRepository.save(slot);
        syncLocationTotalSlots(location);
        return SlotResponse.from(saved, saved.getStatus() == SlotStatus.AVAILABLE);
    }

    @Transactional
    public SlotResponse updateSlot(Long slotId, SlotRequest request) {
        ParkingSlot slot = findSlotOrThrow(slotId);
        String normalizedSlotNumber = request.slotNumber().trim().toUpperCase();
        Long locationId = slot.getLocation().getId();

        if (!slot.getSlotNumber().equalsIgnoreCase(normalizedSlotNumber)
                && slotRepository.existsByLocationIdAndSlotNumberIgnoreCase(locationId, normalizedSlotNumber)) {
            throw new ConflictException("Slot '" + normalizedSlotNumber + "' already exists at this location");
        }

        slot.setSlotNumber(normalizedSlotNumber);
        if (request.slotType() != null) {
            slot.setSlotType(request.slotType());
        }
        if (request.status() != null) {
            slot.setStatus(request.status());
        }

        ParkingSlot saved = slotRepository.save(slot);
        return SlotResponse.from(saved, saved.getStatus() == SlotStatus.AVAILABLE);
    }

    @Transactional
    public SlotResponse updateSlotStatus(Long slotId, SlotStatus status) {
        ParkingSlot slot = findSlotOrThrow(slotId);
        slot.setStatus(status);
        ParkingSlot saved = slotRepository.save(slot);
        return SlotResponse.from(saved, saved.getStatus() == SlotStatus.AVAILABLE);
    }

    @Transactional
    public void deleteSlot(Long slotId) {
        ParkingSlot slot = findSlotOrThrow(slotId);
        ParkingLocation location = slot.getLocation();
        slotRepository.delete(slot);
        slotRepository.flush();
        syncLocationTotalSlots(location);
    }

    public ParkingSlot findSlotOrThrow(Long slotId) {
        return slotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Parking slot not found with id: " + slotId));
    }

    private void syncLocationTotalSlots(ParkingLocation location) {
        long count = slotRepository.countByLocationId(location.getId());
        location.setTotalSlots((int) count);
        locationRepository.save(location);
    }
}
