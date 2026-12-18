package com.parkease.repository;

import com.parkease.entity.Booking;
import com.parkease.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingCode(String bookingCode);

    List<Booking> findByUserIdOrderByBookingDateDescEntryTimeDesc(Long userId);

    List<Booking> findByUserIdAndBookingStatusOrderByBookingDateDescEntryTimeDesc(Long userId, BookingStatus status);

    List<Booking> findAllByOrderByCreatedAtDesc();

    List<Booking> findByBookingStatusOrderByBookingDateDescEntryTimeDesc(BookingStatus status);

    long countByBookingStatus(BookingStatus status);

    @Query("""
            SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
            FROM Booking b
            WHERE b.slot.id = :slotId
              AND b.bookingDate = :bookingDate
              AND b.bookingStatus IN :blockingStatuses
              AND b.entryTime < :exitTime
              AND b.exitTime > :entryTime
            """)
    boolean existsOverlappingBooking(
            @Param("slotId") Long slotId,
            @Param("bookingDate") LocalDate bookingDate,
            @Param("entryTime") LocalTime entryTime,
            @Param("exitTime") LocalTime exitTime,
            @Param("blockingStatuses") Collection<BookingStatus> blockingStatuses
    );

    @Query("""
            SELECT DISTINCT b.slot.id
            FROM Booking b
            WHERE b.slot.location.id = :locationId
              AND b.bookingDate = :bookingDate
              AND b.bookingStatus IN :blockingStatuses
              AND b.entryTime < :exitTime
              AND b.exitTime > :entryTime
            """)
    List<Long> findBookedSlotIdsForWindow(
            @Param("locationId") Long locationId,
            @Param("bookingDate") LocalDate bookingDate,
            @Param("entryTime") LocalTime entryTime,
            @Param("exitTime") LocalTime exitTime,
            @Param("blockingStatuses") Collection<BookingStatus> blockingStatuses
    );
}
