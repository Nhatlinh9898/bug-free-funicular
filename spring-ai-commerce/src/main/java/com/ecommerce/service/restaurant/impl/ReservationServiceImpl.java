package com.ecommerce.service.restaurant.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.restaurant.Reservation;
import com.ecommerce.model.restaurant.Table;
import com.ecommerce.repository.restaurant.ReservationRepository;
import com.ecommerce.repository.restaurant.TableRepository;
import com.ecommerce.service.restaurant.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final TableRepository tableRepository;

    @Autowired
    public ReservationServiceImpl(ReservationRepository reservationRepository, 
                                TableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findAllByUserId(Long userId) {
        return reservationRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findAllByRestaurantId(Long restaurantId) {
        return reservationRepository.findByRestaurantId(restaurantId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Reservation> findAllByRestaurantId(Long restaurantId, Pageable pageable) {
        return reservationRepository.findByRestaurantId(restaurantId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findRestaurantReservationsInDateRange(Long restaurantId, 
                                                                  LocalDateTime startDate, 
                                                                  LocalDateTime endDate) {
        return reservationRepository.findByRestaurantAndDateRange(restaurantId, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findUserReservationsInDateRange(Long userId, 
                                                           LocalDateTime startDate, 
                                                           LocalDateTime endDate) {
        return reservationRepository.findByUserAndDateRange(userId, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findUpcomingReservations(Long restaurantId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfDay = now.plusDays(7);
        return reservationRepository.findByRestaurantAndDateRange(restaurantId, now, endOfDay);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findCurrentReservations(Long restaurantId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourAgo = now.minusHours(1);
        return reservationRepository.findByRestaurantAndDateRange(restaurantId, oneHourAgo, now);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Reservation> findById(Long id) {
        return reservationRepository.findById(id);
    }

    @Override
    @Transactional
    public Reservation save(Reservation reservation) {
        // Validate table availability
        if (reservation.getTable() != null) {
            boolean isAvailable = isTableAvailableForReservation(
                reservation.getTable().getId(),
                reservation.getReservationTime(),
                reservation.getReservationTime().plusHours(2) // Assuming 2-hour reservation by default
            );
            if (!isAvailable) {
                throw new IllegalStateException("The selected table is not available for the requested time");
            }
        }
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional
    public Reservation update(Reservation reservation) {
        if (!reservationRepository.existsById(reservation.getId())) {
            throw new ResourceNotFoundException("Reservation not found with id: " + reservation.getId());
        }
        
        // If table or time is being updated, validate availability
        Reservation existing = reservationRepository.findById(reservation.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservation.getId()));
            
        if ((reservation.getTable() != null && !reservation.getTable().equals(existing.getTable())) ||
            (reservation.getReservationTime() != null && !reservation.getReservationTime().equals(existing.getReservationTime()))) {
            
            LocalDateTime endTime = reservation.getReservationTime() != null ?
                reservation.getReservationTime().plusHours(2) : // Assuming 2-hour reservation
                existing.getReservationTime().plusHours(2);
                
            boolean isAvailable = isTableAvailableForReservation(
                reservation.getTable() != null ? reservation.getTable().getId() : existing.getTable().getId(),
                reservation.getReservationTime() != null ? reservation.getReservationTime() : existing.getReservationTime(),
                endTime
            );
            
            if (!isAvailable) {
                throw new IllegalStateException("The selected table is not available for the requested time");
            }
        }
        
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation not found with id: " + id);
        }
        reservationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return reservationRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateReservationStatus(Long id, Reservation.ReservationStatus status) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        reservation.setStatus(status);
        reservationRepository.save(reservation);
    }

    @Override
    @Transactional
    public void checkInReservation(Long id, LocalDateTime checkInTime) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        reservation.setCheckInTime(checkInTime);
        reservation.setStatus(Reservation.ReservationStatus.CHECKED_IN);
        
        // Update table status to OCCUPIED
        if (reservation.getTable() != null) {
            Table table = reservation.getTable();
            table.setStatus(Table.TableStatus.OCCUPIED);
            tableRepository.save(table);
        }
        
        reservationRepository.save(reservation);
    }

    @Override
    @Transactional
    public void checkOutReservation(Long id, LocalDateTime checkOutTime) {
        Reservation reservation = reservationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        reservation.setCheckOutTime(checkOutTime);
        reservation.setStatus(Reservation.ReservationStatus.COMPLETED);
        
        // Update table status to AVAILABLE
        if (reservation.getTable() != null) {
            Table table = reservation.getTable();
            table.setStatus(Table.TableStatus.AVAILABLE);
            tableRepository.save(table);
        }
        
        reservationRepository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isTableAvailableForReservation(Long tableId, LocalDateTime startTime, LocalDateTime endTime) {
        return !reservationRepository.existsByTableAndTimeRange(tableId, startTime, endTime);
    }
}
