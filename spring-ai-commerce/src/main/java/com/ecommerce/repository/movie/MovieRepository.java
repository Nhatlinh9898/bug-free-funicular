package com.ecommerce.repository.movie;

import com.ecommerce.model.movie.Movie;
import com.ecommerce.model.movie.MovieStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByStatus(MovieStatus status);
    
    @Query("SELECT m FROM Movie m WHERE m.releaseDate <= CURRENT_DATE AND (m.endDate IS NULL OR m.endDate >= CURRENT_DATE)")
    List<Movie> findNowShowing();
    
    @Query("SELECT m FROM Movie m WHERE m.releaseDate > CURRENT_DATE")
    List<Movie> findComingSoon();
    
    @Query("SELECT m FROM Movie m WHERE " +
           "LOWER(m.title) LIKE LOWER(concat('%', :query, '%')) OR " +
           "LOWER(m.director) LIKE LOWER(concat('%', :query, '%')) OR " +
           "EXISTS (SELECT 1 FROM m.cast c WHERE LOWER(c) LIKE LOWER(concat('%', :query, '%')))")
    List<Movie> search(@Param("query") String query);
    
    @Query("SELECT DISTINCT m FROM Movie m " +
           "JOIN m.showtimes st " +
           "WHERE st.theater.id = :theaterId AND " +
           "st.showtime >= :startDate AND " +
           "st.showtime < :endDate")
    List<Movie> findMoviesByTheaterAndDateRange(
            @Param("theaterId") Long theaterId,
            @Param("startDate") java.time.LocalDateTime startDate,
            @Param("endDate") java.time.LocalDateTime endDate
    );
    
    @Query("SELECT m FROM Movie m WHERE " +
           "(:genre IS NULL OR :genre MEMBER OF m.genres) AND " +
           "(:minRating IS NULL OR m.rating >= :minRating) AND " +
           "(:status IS NULL OR m.status = :status) AND " +
           "(COALESCE(:languages) IS NULL OR m.language IN :languages) AND " +
           "(COALESCE(:formats) IS NULL OR EXISTS (SELECT 1 FROM m.showtimes st WHERE st.format IN :formats))")
    Page<Movie> filterMovies(
            @Param("genre") String genre,
            @Param("minRating") Double minRating,
            @Param("status") MovieStatus status,
            @Param("languages") List<String> languages,
            @Param("formats") List<String> formats,
            Pageable pageable
    );
    
    @Query("SELECT m FROM Movie m WHERE m.releaseDate BETWEEN :startDate AND :endDate")
    List<Movie> findByReleaseDateBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
