package com.ecommerce.service.movietheater;

import com.ecommerce.model.movietheater.MovieShowtime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovieShowtimeService {
    List<MovieShowtime> findAll();
    Page<MovieShowtime> findAll(Pageable pageable);
    List<MovieShowtime> findByMovieId(Long movieId);
    List<MovieShowtime> findByTheaterId(Long theaterId);
    List<MovieShowtime> findByTheaterAndMovie(Long theaterId, Long movieId);
    List<MovieShowtime> findByDateRange(LocalDate startDate, LocalDate endDate);
    List<MovieShowtime> findAvailableShowtimes(Long movieId, Long theaterId, LocalDate date);
    Optional<MovieShowtime> findById(Long id);
    MovieShowtime save(MovieShowtime showtime);
    MovieShowtime update(MovieShowtime showtime);
    void deleteById(Long id);
    boolean existsById(Long id);
    void cancelShowtime(Long id, String reason);
    void rescheduleShowtime(Long id, LocalDateTime newStartTime, LocalDateTime newEndTime);
    int getAvailableSeats(Long showtimeId);
    List<MovieShowtime> findUpcomingShowtimesByTheater(Long theaterId, int daysAhead);
    List<MovieShowtime> findShowtimesForBooking(Long movieId, Long theaterId, LocalDate date);
}
