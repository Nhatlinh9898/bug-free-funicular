package com.ecommerce.repository.movie;

import com.ecommerce.model.movie.MovieShowtime;
import com.ecommerce.model.movie.Seat;
import com.ecommerce.model.movie.ShowtimeSeat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShowtimeSeatRepository extends JpaRepository<ShowtimeSeat, Long> {
    List<ShowtimeSeat> findByShowtimeId(Long showtimeId);
    List<ShowtimeSeat> findBySeatId(Long seatId);
    
    @Query("SELECT ss FROM ShowtimeSeat ss WHERE " +
           "ss.showtime.id = :showtimeId AND " +
           "ss.seat.id = :seatId")
    Optional<ShowtimeSeat> findByShowtimeAndSeat(
            @Param("showtimeId") Long showtimeId,
            @Param("seatId") Long seatId
    );
    
    @Query("SELECT ss FROM ShowtimeSeat ss WHERE " +
           "ss.showtime.id = :showtimeId AND " +
           "ss.status = 'AVAILABLE'")
    List<ShowtimeSeat> findAvailableSeats(@Param("showtimeId") Long showtimeId);
    
    @Query("SELECT ss FROM ShowtimeSeat ss WHERE " +
           "ss.showtime.id = :showtimeId AND " +
           "ss.status = 'RESERVED'")
    List<ShowtimeSeat> findReservedSeats(@Param("showtimeId") Long showtimeId);
    
    @Query("SELECT ss FROM ShowtimeSeat ss WHERE " +
           "ss.showtime.id = :showtimeId AND " +
           "ss.seat.id IN :seatIds")
    List<ShowtimeSeat> findByShowtimeAndSeats(
            @Param("showtimeId") Long showtimeId,
            @Param("seatIds") List<Long> seatIds
    );
    
    @Query("SELECT ss FROM ShowtimeSeat ss WHERE " +
           "ss.ticket.id = :ticketId")
    List<ShowtimeSeat> findByTicketId(@Param("ticketId") Long ticketId);
    
    @Query("SELECT COUNT(ss) > 0 FROM ShowtimeSeat ss WHERE " +
           "ss.showtime.id = :showtimeId AND " +
           "ss.seat.id IN :seatIds AND " +
           "ss.status != 'AVAILABLE'")
    boolean areSeatsAlreadyBooked(
            @Param("showtimeId") Long showtimeId,
            @Param("seatIds") List<Long> seatIds
    );
}
