package com.ecommerce.repository.movie;

import com.ecommerce.model.movie.ScreeningRoom;
import com.ecommerce.model.movie.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByRoomId(Long roomId);
    
    @Query("SELECT s FROM Seat s WHERE " +
           "s.room.id = :roomId AND " +
           "s.rowNumber = :rowNumber AND " +
           "s.seatNumber = :seatNumber")
    Optional<Seat> findByPosition(
            @Param("roomId") Long roomId,
            @Param("rowNumber") int rowNumber,
            @Param("seatNumber") int seatNumber
    );
    
    @Query("SELECT s FROM Seat s " +
           "LEFT JOIN FETCH s.showtimeSeats ss " +
           "LEFT JOIN ss.showtime st " +
           "WHERE s.room.id = :roomId AND " +
           "st.id = :showtimeId")
    List<Seat> findByRoomAndShowtimeWithStatus(
            @Param("roomId") Long roomId,
            @Param("showtimeId") Long showtimeId
    );
    
    @Query("SELECT s FROM Seat s " +
           "JOIN s.showtimeSeats ss " +
           "WHERE ss.showtime.id = :showtimeId AND " +
           "ss.status = 'AVAILABLE'")
    List<Seat> findAvailableSeatsForShowtime(@Param("showtimeId") Long showtimeId);
    
    @Query("SELECT s FROM Seat s " +
           "JOIN s.showtimeSeats ss " +
           "WHERE ss.showtime.id = :showtimeId AND " +
           "ss.status = 'RESERVED'")
    List<Seat> findReservedSeatsForShowtime(@Param("showtimeId") Long showtimeId);
    
    @Query("SELECT s FROM Seat s " +
           "JOIN s.showtimeSeats ss " +
           "JOIN ss.ticket t " +
           "WHERE t.id = :ticketId")
    List<Seat> findByTicketId(@Param("ticketId") Long ticketId);
}
