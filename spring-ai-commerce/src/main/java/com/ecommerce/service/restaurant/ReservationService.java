package com.ecommerce.service.restaurant;

import com.ecommerce.model.restaurant.Reservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationService {
    List<Reservation> findAllByUserId(Long userId);
    List<Reservation> findAllByRestaurantId(Long restaurantId);
    Page<Reservation> findAllByRestaurantId(Long restaurantId, Pageable pageable);
    List<Reservation> findRestaurantReservationsInDateRange(Long restaurantId, LocalDateTime startDate, LocalDateTime endDate);
    List<Reservation> findUserReservationsInDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate);
    List<Reservation> findUpcomingReservations(Long restaurantId);
    List<Reservation> findCurrentReservations(Long restaurantId);
    Optional<Reservation> findById(Long id);
    Reservation save(Reservation reservation);
    Reservation update(Reservation reservation);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateReservationStatus(Long id, Reservation.ReservationStatus status);
    void checkInReservation(Long id, LocalDateTime checkInTime);
    void checkOutReservation(Long id, LocalDateTime checkOutTime);
    boolean isTableAvailableForReservation(Long tableId, LocalDateTime startTime, LocalDateTime endTime);
}
