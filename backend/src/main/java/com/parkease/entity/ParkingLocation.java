package com.parkease.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a parking facility/garage managed in ParkEase.
 */
@Entity
@Table(name = "parking_locations")
public class ParkingLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id")
    private Long id;

    @Column(name = "location_name", nullable = false, length = 150)
    private String locationName;

    @Column(name = "country", nullable = false, length = 60)
    private String country = "India";

    @Column(name = "state", nullable = false, length = 80)
    private String state = "Telangana";

    @Column(name = "district", nullable = false, length = 80)
    private String district = "Hyderabad";

    @Column(name = "city", nullable = false, length = 80)
    private String city = "Hyderabad";

    @Column(name = "area", nullable = false, length = 100)
    private String area = "";

    @Column(name = "landmark", length = 150)
    private String landmark;

    @Column(name = "pincode", length = 10)
    private String pincode;

    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @Column(name = "total_slots", nullable = false)
    private Integer totalSlots = 0;

    @Column(name = "price_per_hour", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerHour;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @JsonIgnore
    @OneToMany(mappedBy = "location", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ParkingSlot> slots = new ArrayList<>();

    public ParkingLocation() {
    }

    public ParkingLocation(String locationName, String address, Integer totalSlots, BigDecimal pricePerHour, String description) {
        this.locationName = locationName;
        this.address = address;
        this.totalSlots = totalSlots != null ? totalSlots : 0;
        this.pricePerHour = pricePerHour;
        this.description = description;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.totalSlots == null) {
            this.totalSlots = 0;
        }
        if (this.country == null || this.country.isBlank()) {
            this.country = "India";
        }
        if (this.state == null || this.state.isBlank()) {
            this.state = "Telangana";
        }
        if (this.district == null || this.district.isBlank()) {
            this.district = "Hyderabad";
        }
        if (this.city == null || this.city.isBlank()) {
            this.city = this.district;
        }
        if (this.area == null) {
            this.area = "";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getTotalSlots() {
        return totalSlots;
    }

    public void setTotalSlots(Integer totalSlots) {
        this.totalSlots = totalSlots;
    }

    public BigDecimal getPricePerHour() {
        return pricePerHour;
    }

    public void setPricePerHour(BigDecimal pricePerHour) {
        this.pricePerHour = pricePerHour;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<ParkingSlot> getSlots() {
        return slots;
    }

    public void setSlots(List<ParkingSlot> slots) {
        this.slots = slots;
    }
}
