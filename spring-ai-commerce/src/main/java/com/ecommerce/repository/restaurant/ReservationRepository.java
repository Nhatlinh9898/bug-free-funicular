package com.ecommerce.repository.restaurant;

import com.ecommerce.model.restaurant.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByRestaurantId(Long restaurantId);
    List<Reservation> findByRestaurantIdAndStatusIn(Long restaurantId, List<Reservation.ReservationStatus> statuses);
    
    @Query("SELECT r FROM Reservation r WHERE r.restaurant.id = :restaurantId AND " +
           "r.reservationTime BETWEEN :startDate AND :endDate")
    List<Reservation> findByRestaurantAndDateRange(
            @Param("restaurantId") Long restaurantId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT r FROM Reservation r WHERE r.user.id = :userId AND " +
           "r.reservationTime BETWEEN :startDate AND :endDate")
    List<Reservation> findByUserAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE " +
           "r.table.id = :tableId AND " +
           "r.status IN ('PENDING', 'CONFIRMED') AND " +
           "r.reservationTime BETWEEN :startTime AND :endTime")
    boolean existsByTableAndTimeRange(
            @Param("tableId") Long tableId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    @Query("SELECT r FROM Reservation r WHERE " +
           "r.restaurant.id = :restaurantId AND " +
           "r.status = 'CONFIRMED' AND " +
           "r.reservationTime BETWEEN :startTime AND :endTime")
    List<Reservation> findConfirmedReservationsForTimeRange(
            @Param("restaurantId") Long restaurantId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
