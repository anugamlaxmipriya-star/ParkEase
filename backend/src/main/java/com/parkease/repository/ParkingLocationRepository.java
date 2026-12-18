package com.parkease.repository;

import com.parkease.entity.ParkingLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ParkingLocationRepository extends JpaRepository<ParkingLocation, Long> {

    boolean existsByLocationNameIgnoreCase(String locationName);

    @Query("""
            SELECT l FROM ParkingLocation l
            WHERE (:state IS NULL OR LOWER(l.state) = LOWER(:state))
              AND (:district IS NULL OR LOWER(l.district) = LOWER(:district))
              AND (:search IS NULL
                   OR LOWER(l.locationName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(l.address) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(l.area) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(l.landmark, '')) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(l.city) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(l.district) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY l.district ASC, l.locationName ASC
            """)
    List<ParkingLocation> searchLocations(
            @Param("state") String state,
            @Param("district") String district,
            @Param("search") String search
    );

    @Query("SELECT DISTINCT l.state FROM ParkingLocation l ORDER BY l.state ASC")
    List<String> findDistinctStates();

    @Query("SELECT DISTINCT l.district FROM ParkingLocation l WHERE (:state IS NULL OR LOWER(l.state) = LOWER(:state)) ORDER BY l.district ASC")
    List<String> findDistinctDistrictsByState(@Param("state") String state);
}
