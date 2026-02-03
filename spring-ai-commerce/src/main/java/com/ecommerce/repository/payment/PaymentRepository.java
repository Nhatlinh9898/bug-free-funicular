package com.ecommerce.repository.payment;

import com.ecommerce.model.payment.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByUserId(Long userId);
    
    @Query("SELECT p FROM Payment p WHERE " +
           "p.paymentReference = :reference")
    Optional<Payment> findByReference(@Param("reference") String reference);
    
    @Query("SELECT p FROM Payment p WHERE " +
           "p.user.id = :userId AND " +
           "p.paymentTime BETWEEN :startDate AND :endDate")
    List<Payment> findByUserAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT p FROM Payment p WHERE " +
           "p.entityType = :entityType AND " +
           "p.entityId = :entityId")
    Optional<Payment> findByEntity(
            @Param("entityType") Payment.EntityType entityType,
            @Param("entityId") Long entityId
    );
    
    @Query("SELECT p FROM Payment p WHERE " +
           "p.status = 'PENDING' AND " +
           "p.paymentTime < :expiryTime")
    List<Payment> findExpiredPayments(
            @Param("expiryTime") LocalDateTime expiryTime
    );
    
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE " +
           "p.status = 'COMPLETED' AND " +
           "p.paymentTime BETWEEN :startDate AND :endDate")
    Double getTotalRevenueForPeriod(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT p.paymentMethod, COUNT(p), SUM(p.amount) FROM Payment p WHERE " +
           "p.status = 'COMPLETED' AND " +
           "p.paymentTime BETWEEN :startDate AND :endDate " +
           "GROUP BY p.paymentMethod")
    List<Object[]> getPaymentMethodStats(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT p FROM Payment p WHERE " +
           "p.paymentTime BETWEEN :startDate AND :endDate " +
           "ORDER BY p.paymentTime DESC")
    Page<Payment> findPaymentsInDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
    
    @Query("SELECT p FROM Payment p WHERE " +
           "p.status = 'FAILED' AND " +
           "p.retryCount < :maxRetries AND " +
           "(p.lastRetryTime IS NULL OR p.lastRetryTime < :retryAfter)")
    List<Payment> findFailedPaymentsForRetry(
            @Param("maxRetries") int maxRetries,
            @Param("retryAfter") LocalDateTime retryAfter
    );
}
