package com.ecommerce.repository.movie;

import com.ecommerce.model.movie.MovieTheater;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieTheaterRepository extends JpaRepository<MovieTheater, Long> {
    List<MovieTheater> findByCity(String city);
    
    @Query("SELECT DISTINCT mt FROM MovieTheater mt " +
           "JOIN mt.screeningRooms sr " +
           "JOIN sr.showtimes st " +
           "WHERE st.movie.id = :movieId AND " +
           "st.showtime >= CURRENT_TIMESTAMP")
    List<MovieTheater> findTheatersShowingMovie(@Param("movieId") Long movieId);
    
    @Query("SELECT mt FROM MovieTheater mt WHERE " +
           "LOWER(mt.name) LIKE LOWER(concat('%', :query, '%')) OR " +
           "LOWER(mt.city) LIKE LOWER(concat('%', :query, '%'))")
    List<MovieTheater> search(@Param("query") String query);
    
    @Query("SELECT DISTINCT mt FROM MovieTheater mt " +
           "JOIN mt.screeningRooms sr " +
           "JOIN sr.showtimes st " +
           "WHERE st.movie.id = :movieId AND " +
           "st.showtime >= :startTime AND " +
           "st.showtime < :endTime")
    List<MovieTheater> findTheatersWithShowtimesInDateRange(
            @Param("movieId") Long movieId,
            @Param("startTime") java.time.LocalDateTime startTime,
            @Param("endTime") java.time.LocalDateTime endTime
    );
}
