package com.ecommerce.repository.movie;

import com.ecommerce.model.movie.MovieShowtime;
import com.ecommerce.model.movie.MovieTicket;
import com.ecommerce.model.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MovieTicketRepository extends JpaRepository<MovieTicket, Long> {
    List<MovieTicket> findByUserId(Long userId);
    List<MovieTicket> findByShowtimeId(Long showtimeId);
    
    @Query("SELECT t FROM MovieTicket t WHERE " +
           "t.bookingNumber = :bookingNumber")
    Optional<MovieTicket> findByBookingNumber(@Param("bookingNumber") String bookingNumber);
    
    @Query("SELECT t FROM MovieTicket t WHERE " +
           "t.user.id = :userId AND " +
           "t.showtime.showtime >= :startDate AND " +
           "t.showtime.showtime < :endDate")
    List<MovieTicket> findByUserAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT t FROM MovieTicket t WHERE " +
           "t.showtime.theater.id = :theaterId AND " +
           "t.bookingTime >= :startDate AND " +
           "t.bookingTime < :endDate")
    List<MovieTicket> findByTheaterAndDateRange(
            @Param("theaterId") Long theaterId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT t FROM MovieTicket t WHERE " +
           "t.showtime.id = :showtimeId AND " +
           "t.status = 'CONFIRMED'")
    List<MovieTicket> findConfirmedTicketsForShowtime(@Param("showtimeId") Long showtimeId);
    
    @Query("SELECT t FROM MovieTicket t WHERE " +
           "t.showtime.id = :showtimeId AND " +
           "t.status = 'CANCELLED'")
    List<MovieTicket> findCancelledTicketsForShowtime(@Param("showtimeId") Long showtimeId);
    
    @Query("SELECT t FROM MovieTicket t WHERE " +
           "t.user.id = :userId AND " +
           "t.status = 'CONFIRMED' AND " +
           "t.showtime.showtime > CURRENT_TIMESTAMP")
    List<MovieTicket> findUpcomingTicketsForUser(@Param("userId") Long userId);
    
    @Query("SELECT t FROM MovieTicket t WHERE " +
           "t.user.id = :userId AND " +
           "t.status = 'CONFIRMED' AND " +
           "t.showtime.showtime < CURRENT_TIMESTAMP")
    List<MovieTicket> findPastTicketsForUser(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(t) FROM MovieTicket t WHERE " +
           "t.showtime.theater.id = :theaterId AND " +
           "FUNCTION('DATE', t.bookingTime) = CURRENT_DATE")
    long countTicketsSoldToday(@Param("theaterId") Long theaterId);
    
    @Query("SELECT t FROM MovieTicket t WHERE " +
           "t.showtime.theater.id = :theaterId AND " +
           "FUNCTION('DATE', t.bookingTime) = FUNCTION('DATE', CURRENT_DATE) " +
           "ORDER BY t.bookingTime DESC")
    Page<MovieTicket> findTodayTickets(
            @Param("theaterId") Long theaterId,
            Pageable pageable
    );
}
