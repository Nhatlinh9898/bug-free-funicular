package com.ecommerce.service.movietheater;

import com.ecommerce.model.movietheater.ShowtimeSeat;
import com.ecommerce.model.movietheater.SeatStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ShowtimeSeatService {
    List<ShowtimeSeat> findAll();
    Page<ShowtimeSeat> findAll(Pageable pageable);
    List<ShowtimeSeat> findByShowtimeId(Long showtimeId);
    List<ShowtimeSeat> findBySeatId(Long seatId);
    List<ShowtimeSeat> findByShowtimeIdAndStatus(Long showtimeId, SeatStatus status);
    Optional<ShowtimeSeat> findById(Long id);
    ShowtimeSeat save(ShowtimeSeat showtimeSeat);
    ShowtimeSeat update(ShowtimeSeat showtimeSeat);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateSeatStatus(Long id, SeatStatus status);
    void batchUpdateSeatStatus(List<Long> showtimeSeatIds, SeatStatus status);
    boolean isSeatAvailable(Long showtimeId, Long seatId);
    int countAvailableSeatsByShowtime(Long showtimeId);
    List<ShowtimeSeat> findAvailableSeatsByShowtime(Long showtimeId);
    List<ShowtimeSeat> findBookedSeatsByShowtime(Long showtimeId);
    void reserveSeats(List<Long> showtimeSeatIds, Long userId);
    void confirmSeatReservations(List<Long> showtimeSeatIds, Long ticketId);
    void releaseExpiredReservations(int minutes);
    void releaseReservation(Long showtimeSeatId);
    List<ShowtimeSeat> findReservedSeatsByUser(Long userId);
    List<ShowtimeSeat> findReservedSeatsByShowtime(Long showtimeId);
    boolean isSeatReservedByUser(Long showtimeSeatId, Long userId);
    void validateSeatsForBooking(List<Long> showtimeSeatIds);
    void updateSeatPricing(Long showtimeSeatId, double price);
    void batchUpdateSeatPricing(List<Long> showtimeSeatIds, double price);
}
