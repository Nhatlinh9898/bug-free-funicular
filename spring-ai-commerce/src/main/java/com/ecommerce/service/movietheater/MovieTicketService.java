package com.ecommerce.service.movietheater;

import com.ecommerce.model.movietheater.MovieTicket;
import com.ecommerce.model.movietheater.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovieTicketService {
    List<MovieTicket> findAll();
    Page<MovieTicket> findAll(Pageable pageable);
    List<MovieTicket> findByUserId(Long userId);
    List<MovieTicket> findByShowtimeId(Long showtimeId);
    List<MovieTicket> findByStatus(TicketStatus status);
    List<MovieTicket> findByBookingDateBetween(LocalDate startDate, LocalDate endDate);
    List<MovieTicket> findUpcomingTicketsByUser(Long userId);
    List<MovieTicket> findPastTicketsByUser(Long userId, int months);
    Optional<MovieTicket> findById(Long id);
    Optional<MovieTicket> findByBookingNumber(String bookingNumber);
    MovieTicket save(MovieTicket ticket);
    MovieTicket update(MovieTicket ticket);
    void deleteById(Long id);
    boolean existsById(Long id);
    void cancelTicket(Long ticketId, String reason);
    void processRefund(Long ticketId, double amount);
    void sendTicketConfirmation(Long ticketId);
    void sendReminderForUpcomingShow(Long ticketId);
    double calculateTotalPrice(Long ticketId);
    int countTicketsSoldForShowtime(Long showtimeId);
    double calculateRevenueForShowtime(Long showtimeId);
    double calculateRevenueForTheater(Long theaterId, LocalDate startDate, LocalDate endDate);
    List<MovieTicket> findTicketsEligibleForRefund();
    void processAutomaticRefunds();
    List<MovieTicket> findTicketsForReminder();
    void sendShowtimeReminders();
}
