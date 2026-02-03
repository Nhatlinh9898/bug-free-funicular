package com.ecommerce.repository.movie;

import com.ecommerce.model.movie.Movie;
import com.ecommerce.model.movie.MovieShowtime;
import com.ecommerce.model.movie.ScreeningRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovieShowtimeRepository extends JpaRepository<MovieShowtime, Long> {
    List<MovieShowtime> findByMovieId(Long movieId);
    List<MovieShowtime> findByTheaterId(Long theaterId);
    List<MovieShowtime> findByRoomId(Long roomId);
    
    @Query("SELECT ms FROM MovieShowtime ms WHERE " +
           "ms.movie.id = :movieId AND " +
           "ms.showtime >= CURRENT_TIMESTAMP")
    List<MovieShowtime> findUpcomingShowtimesByMovie(@Param("movieId") Long movieId);
    
    @Query("SELECT ms FROM MovieShowtime ms WHERE " +
           "ms.theater.id = :theaterId AND " +
           "ms.showtime >= :startTime AND " +
           "ms.showtime < :endTime")
    List<MovieShowtime> findByTheaterAndDateTimeRange(
            @Param("theaterId") Long theaterId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    @Query("SELECT ms FROM MovieShowtime ms WHERE " +
           "ms.movie.id = :movieId AND " +
           "ms.theater.id = :theaterId AND " +
           "ms.showtime >= :startTime AND " +
           "ms.showtime < :endTime")
    List<MovieShowtime> findByMovieAndTheaterAndDateRange(
            @Param("movieId") Long movieId,
            @Param("theaterId") Long theaterId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    @Query("SELECT DISTINCT ms FROM MovieShowtime ms " +
           "LEFT JOIN FETCH ms.showtimeSeats ss " +
           "WHERE ms.id = :showtimeId")
    Optional<MovieShowtime> findByIdWithSeats(@Param("showtimeId") Long showtimeId);
    
    @Query("SELECT ms FROM MovieShowtime ms WHERE " +
           "ms.room.id = :roomId AND " +
           "((ms.showtime <= :endTime AND ms.endTime >= :startTime))")
    List<MovieShowtime> findConflictingShowtimes(
            @Param("roomId") Long roomId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
    
    @Query("SELECT ms FROM MovieShowtime ms WHERE " +
           "ms.room.id = :roomId AND " +
           "ms.showtime >= :startDate AND " +
           "ms.showtime < :endDate " +
           "ORDER BY ms.showtime")
    List<MovieShowtime> findScheduleForRoom(
            @Param("roomId") Long roomId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
