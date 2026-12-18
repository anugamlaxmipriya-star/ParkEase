package com.parkease.repository;

import com.parkease.entity.PaymentOrder;
import com.parkease.entity.PaymentOrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {

    Optional<PaymentOrder> findByIdempotencyKey(String idempotencyKey);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PaymentOrder p WHERE p.razorpayOrderId = :orderId")
    Optional<PaymentOrder> findByRazorpayOrderIdForUpdate(@Param("orderId") String orderId);

    @Query("""
            SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
            FROM PaymentOrder p
            WHERE p.slot.id = :slotId
              AND p.bookingDate = :bookingDate
              AND p.status = :status
              AND p.expiresAt > :now
              AND p.entryTime < :exitTime
              AND p.exitTime > :entryTime
            """)
    boolean existsOverlappingPendingOrder(
            @Param("slotId") Long slotId,
            @Param("bookingDate") LocalDate bookingDate,
            @Param("status") PaymentOrderStatus status,
            @Param("now") LocalDateTime now,
            @Param("entryTime") LocalTime entryTime,
            @Param("exitTime") LocalTime exitTime
    );
}
