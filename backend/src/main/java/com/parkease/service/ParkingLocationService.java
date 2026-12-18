package com.parkease.service;

import com.parkease.dto.parking.LocationRequest;
import com.parkease.dto.parking.LocationResponse;
import com.parkease.entity.ParkingLocation;
import com.parkease.entity.SlotStatus;
import com.parkease.exception.ConflictException;
import com.parkease.exception.ResourceNotFoundException;
import com.parkease.repository.ParkingLocationRepository;
import com.parkease.repository.ParkingSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Manages parking locations, Indian state/district filtering, and live slot availability counts.
 */
@Service
public class ParkingLocationService {

    private final ParkingLocationRepository locationRepository;
    private final ParkingSlotRepository slotRepository;

    public ParkingLocationService(
            ParkingLocationRepository locationRepository,
            ParkingSlotRepository slotRepository
    ) {
        this.locationRepository = locationRepository;
        this.slotRepository = slotRepository;
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> getLocations(String state, String district, String search) {
        String normalizedState = normalizeFilter(state);
        String normalizedDistrict = normalizeFilter(district);
        String normalizedSearch = normalizeFilter(search);

        return locationRepository.searchLocations(normalizedState, normalizedDistrict, normalizedSearch)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getStates() {
        return locationRepository.findDistinctStates();
    }

    @Transactional(readOnly = true)
    public List<String> getDistricts(String state) {
        return locationRepository.findDistinctDistrictsByState(normalizeFilter(state));
    }

    @Transactional(readOnly = true)
    public LocationResponse getLocationById(Long id) {
        return toResponse(findLocationOrThrow(id));
    }

    @Transactional
    public LocationResponse createLocation(LocationRequest request) {
        String normalizedName = request.locationName().trim();
        if (locationRepository.existsByLocationNameIgnoreCase(normalizedName)) {
            throw new ConflictException("Parking location '" + normalizedName + "' already exists");
        }

        ParkingLocation location = new ParkingLocation();
        applyRequestFields(location, request, normalizedName);
        if (request.totalSlots() != null) {
            location.setTotalSlots(request.totalSlots());
        }

        return toResponse(locationRepository.save(location));
    }

    @Transactional
    public LocationResponse updateLocation(Long id, LocationRequest request) {
        ParkingLocation location = findLocationOrThrow(id);
        String normalizedName = request.locationName().trim();
        if (!location.getLocationName().equalsIgnoreCase(normalizedName)
                && locationRepository.existsByLocationNameIgnoreCase(normalizedName)) {
            throw new ConflictException("Parking location '" + normalizedName + "' already exists");
        }

        applyRequestFields(location, request, normalizedName);
        if (request.totalSlots() != null) {
            location.setTotalSlots(request.totalSlots());
        }

        return toResponse(locationRepository.save(location));
    }

    @Transactional
    public void deleteLocation(Long id) {
        ParkingLocation location = findLocationOrThrow(id);
        locationRepository.delete(location);
    }

    public ParkingLocation findLocationOrThrow(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parking location not found with id: " + id));
    }

    private void applyRequestFields(ParkingLocation location, LocationRequest request, String normalizedName) {
        String state = nonBlankOrDefault(request.state(), "Telangana");
        String district = nonBlankOrDefault(request.district(), "Hyderabad");
        location.setLocationName(normalizedName);
        location.setCountry(nonBlankOrDefault(request.country(), "India"));
        location.setState(state);
        location.setDistrict(district);
        location.setCity(nonBlankOrDefault(request.city(), district));
        location.setArea(request.area() != null ? request.area().trim() : "");
        location.setLandmark(request.landmark() != null ? request.landmark().trim() : null);
        location.setPincode(request.pincode() != null ? request.pincode().trim() : null);
        location.setAddress(request.address().trim());
        location.setPricePerHour(request.pricePerHour());
        location.setDescription(request.description() != null ? request.description().trim() : null);
    }

    private LocationResponse toResponse(ParkingLocation location) {
        long availableCount = slotRepository.countByLocationIdAndStatus(location.getId(), SlotStatus.AVAILABLE);
        long occupiedCount = slotRepository.countByLocationIdAndStatus(location.getId(), SlotStatus.OCCUPIED);
        long reservedCount = slotRepository.countByLocationIdAndStatus(location.getId(), SlotStatus.RESERVED);
        return LocationResponse.from(location, availableCount, occupiedCount, reservedCount);
    }

    private static String normalizeFilter(String value) {
        if (value == null || value.isBlank() || "ALL".equalsIgnoreCase(value.trim())) {
            return null;
        }
        return value.trim();
    }

    private static String nonBlankOrDefault(String value, String fallback) {
        return (value != null && !value.isBlank()) ? value.trim() : fallback;
    }
}
