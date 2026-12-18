package com.parkease.repository;

import com.parkease.entity.ParkingSlot;
import com.parkease.entity.SlotStatus;
import com.parkease.entity.SlotType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ParkingSlot s JOIN FETCH s.location WHERE s.id = :slotId")
    Optional<ParkingSlot> findByIdForUpdate(@Param("slotId") Long slotId);

    List<ParkingSlot> findByLocationIdOrderBySlotNumberAsc(Long locationId);

    List<ParkingSlot> findByLocationIdAndStatusOrderBySlotNumberAsc(Long locationId, SlotStatus status);

    List<ParkingSlot> findByLocationIdAndSlotTypeOrderBySlotNumberAsc(Long locationId, SlotType slotType);

    Optional<ParkingSlot> findByIdAndLocationId(Long slotId, Long locationId);

    boolean existsByLocationIdAndSlotNumberIgnoreCase(Long locationId, String slotNumber);

    long countByLocationId(Long locationId);

    long countByStatus(SlotStatus status);

    long countByLocationIdAndStatus(Long locationId, SlotStatus status);
}
