package com.ecommerce.service.movietheater;

import com.ecommerce.model.movietheater.Seat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface SeatService {
    List<Seat> findAll();
    Page<Seat> findAll(Pageable pageable);
    List<Seat> findByScreeningRoomId(Long screeningRoomId);
    List<Seat> findAvailableSeatsByScreeningRoomId(Long screeningRoomId);
    List<Seat> findByShowtimeId(Long showtimeId);
    List<Seat> findAvailableSeatsByShowtimeId(Long showtimeId);
    Optional<Seat> findById(Long id);
    Seat save(Seat seat);
    Seat update(Seat seat);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateSeatStatus(Long id, String status);
    boolean isSeatAvailableForShowtime(Long seatId, Long showtimeId);
    int countAvailableSeatsByScreeningRoomId(Long screeningRoomId);
    int countAvailableSeatsByShowtimeId(Long showtimeId);
    List<String> getAvailableSeatTypesByScreeningRoomId(Long screeningRoomId);
    List<Seat> findByScreeningRoomIdAndSeatType(Long screeningRoomId, String seatType);
    void batchUpdateSeatStatus(List<Long> seatIds, String status);
}
