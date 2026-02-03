package com.ecommerce.repository.movie;

import com.ecommerce.model.movie.MovieTheater;
import com.ecommerce.model.movie.ScreeningRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScreeningRoomRepository extends JpaRepository<ScreeningRoom, Long> {
    List<ScreeningRoom> findByTheaterId(Long theaterId);
    
    @Query("SELECT sr FROM ScreeningRoom sr WHERE " +
           "sr.theater.id = :theaterId AND " +
           "sr.roomNumber = :roomNumber")
    Optional<ScreeningRoom> findByTheaterAndRoomNumber(
            @Param("theaterId") Long theaterId,
            @Param("roomNumber") String roomNumber
    );
    
    @Query("SELECT DISTINCT sr FROM ScreeningRoom sr " +
           "JOIN sr.showtimes st " +
           "WHERE st.movie.id = :movieId AND " +
           "st.showtime >= CURRENT_TIMESTAMP")
    List<ScreeningRoom> findRoomsShowingMovie(@Param("movieId") Long movieId);
    
    @Query("SELECT sr FROM ScreeningRoom sr " +
           "JOIN FETCH sr.seats " +
           "WHERE sr.id = :roomId")
    Optional<ScreeningRoom> findByIdWithSeats(@Param("roomId") Long roomId);
    
    @Query("SELECT sr FROM ScreeningRoom sr " +
           "JOIN FETCH sr.seats s " +
           "LEFT JOIN FETCH s.showtimeSeats ss " +
           "LEFT JOIN FETCH ss.showtime st " +
           "WHERE sr.id = :roomId AND " +
           "st.id = :showtimeId")
    Optional<ScreeningRoom> findByIdWithSeatsAndShowtime(
            @Param("roomId") Long roomId,
            @Param("showtimeId") Long showtimeId
    );
}
