package com.ecommerce.service.movietheater.impl;

import com.ecommerce.exception.InvalidOperationException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.movietheater.*;
import com.ecommerce.repository.movietheater.*;
import com.ecommerce.service.movietheater.MovieTicketService;
import com.ecommerce.service.movietheater.ShowtimeSeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class MovieTicketServiceImpl implements MovieTicketService {

    private static final int REMINDER_HOURS_BEFORE_SHOW = 24;
    private static final int REFUND_DEADLINE_HOURS_BEFORE_SHOW = 2;
    private static final double REFUND_PERCENTAGE = 0.9; // 90% refund

    private final MovieTicketRepository ticketRepository;
    private final ShowtimeSeatService showtimeSeatService;
    private final MovieShowtimeRepository showtimeRepository;
    private final UserRepository userRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final ShowtimeSeatRepository showtimeSeatRepository;

    @Autowired
    public MovieTicketServiceImpl(MovieTicketRepository ticketRepository,
                                ShowtimeSeatService showtimeSeatService,
                                MovieShowtimeRepository showtimeRepository,
                                UserRepository userRepository,
                                PaymentTransactionRepository paymentTransactionRepository,
                                ShowtimeSeatRepository showtimeSeatRepository) {
        this.ticketRepository = ticketRepository;
        this.showtimeSeatService = showtimeSeatService;
        this.showtimeRepository = showtimeRepository;
        this.userRepository = userRepository;
        this.paymentTransactionRepository = paymentTransactionRepository;
        this.showtimeSeatRepository = showtimeSeatRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTicket> findAll() {
        return ticketRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovieTicket> findAll(Pageable pageable) {
        return ticketRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTicket> findByUserId(Long userId) {
        return ticketRepository.findByUserIdOrderByShowtimeStartTimeDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTicket> findByShowtimeId(Long showtimeId) {
        return ticketRepository.findByShowtimeId(showtimeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTicket> findByStatus(TicketStatus status) {
        return ticketRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTicket> findByBookingDateBetween(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();
        return ticketRepository.findByBookingDateBetween(start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTicket> findUpcomingTicketsByUser(Long userId) {
        return ticketRepository.findUpcomingTicketsByUserId(userId, LocalDateTime.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTicket> findPastTicketsByUser(Long userId, int months) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusMonths(months);
        return ticketRepository.findPastTicketsByUserId(userId, cutoffDate);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MovieTicket> findById(Long id) {
        return ticketRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MovieTicket> findByBookingNumber(String bookingNumber) {
        return ticketRepository.findByBookingNumber(bookingNumber);
    }

    @Override
    @Transactional
    public MovieTicket save(MovieTicket ticket) {
        // Validate required fields
        if (ticket.getUser() == null || ticket.getUser().getId() == null) {
            throw new IllegalArgumentException("User is required for ticket");
        }
        
        if (ticket.getShowtime() == null || ticket.getShowtime().getId() == null) {
            throw new IllegalArgumentException("Showtime is required for ticket");
        }
        
        // Verify user exists
        userRepository.findById(ticket.getUser().getId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + ticket.getUser().getId()));
            
        // Verify showtime exists and is in the future
        MovieShowtime showtime = showtimeRepository.findById(ticket.getShowtime().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Showtime not found with id: " + ticket.getShowtime().getId()));
            
        if (showtime.getStartTime().isBefore(LocalDateTime.now())) {
            throw new InvalidOperationException("Cannot create ticket for a showtime that has already started");
        }
        
        // Set default values if not provided
        if (ticket.getBookingDate() == null) {
            ticket.setBookingDate(LocalDateTime.now());
        }
        
        if (ticket.getStatus() == null) {
            ticket.setStatus(TicketStatus.PENDING);
        }
        
        if (ticket.getBookingNumber() == null || ticket.getBookingNumber().trim().isEmpty()) {
            ticket.setBookingNumber(generateBookingNumber());
        }
        
        // Save the ticket first to get an ID
        MovieTicket savedTicket = ticketRepository.save(ticket);
        
        // Process ticket items (seats)
        if (ticket.getTicketItems() != null && !ticket.getTicketItems().isEmpty()) {
            // Validate and process each ticket item
            for (TicketItem item : ticket.getTicketItems()) {
                if (item.getShowtimeSeat() == null || item.getShowtimeSeat().getId() == null) {
                    throw new IllegalArgumentException("Showtime seat is required for each ticket item");
                }
                
                // Set ticket reference
                item.setTicket(savedTicket);
                
                // Validate seat is available and belongs to the showtime
                ShowtimeSeat seat = showtimeSeatService.findById(item.getShowtimeSeat().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Showtime seat not found with id: " + item.getShowtimeSeat().getId()));
                    
                if (!seat.getShowtime().getId().equals(showtime.getId())) {
                    throw new InvalidOperationException("Seat does not belong to the selected showtime");
                }
                
                if (seat.getStatus() != SeatStatus.AVAILABLE && 
                    (seat.getStatus() != SeatStatus.RESERVED || 
                     !seat.getReservedBy().equals(savedTicket.getUser().getId()))) {
                    throw new InvalidOperationException("One or more selected seats are not available");
                }
                
                // Set price if not provided
                if (item.getPrice() == null || item.getPrice() <= 0) {
                    item.setPrice(seat.getPrice());
                }
            }
            
            // Save ticket items
            // Note: This assumes a bidirectional relationship with CascadeType.ALL
            savedTicket.setTicketItems(ticket.getTicketItems());
            savedTicket = ticketRepository.save(savedTicket);
            
            // Update seat statuses to BOOKED
            List<Long> seatIds = savedTicket.getTicketItems().stream()
                .map(item -> item.getShowtimeSeat().getId())
                .collect(Collectors.toList());
                
            showtimeSeatService.batchUpdateSeatStatus(seatIds, SeatStatus.BOOKED);
            
            // Update ticket status to CONFIRMED
            if (savedTicket.getStatus() == TicketStatus.PENDING) {
                savedTicket.setStatus(TicketStatus.CONFIRMED);
                savedTicket = ticketRepository.save(savedTicket);
            }
        }
        
        return savedTicket;
    }

    @Override
    @Transactional
    public MovieTicket update(MovieTicket ticket) {
        if (ticket.getId() == null) {
            throw new IllegalArgumentException("Ticket ID must not be null for update");
        }
        
        // Check if ticket exists
        MovieTicket existingTicket = ticketRepository.findById(ticket.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticket.getId()));
        
        // Don't allow updating certain fields
        if (ticket.getUser() != null && !ticket.getUser().getId().equals(existingTicket.getUser().getId())) {
            throw new InvalidOperationException("Cannot change ticket user");
        }
        
        if (ticket.getShowtime() != null && !ticket.getShowtime().getId().equals(existingTicket.getShowtime().getId())) {
            throw new InvalidOperationException("Cannot change ticket showtime");
        }
        
        if (ticket.getBookingNumber() != null && !ticket.getBookingNumber().equals(existingTicket.getBookingNumber())) {
            throw new InvalidOperationException("Cannot change booking number");
        }
        
        // Update allowed fields
        if (ticket.getStatus() != null) {
            // Handle status transitions
            handleStatusTransition(existingTicket, ticket.getStatus());
            existingTicket.setStatus(ticket.getStatus());
        }
        
        if (ticket.getPaymentStatus() != null) {
            existingTicket.setPaymentStatus(ticket.getPaymentStatus());
        }
        
        if (ticket.getTotalPrice() != null) {
            existingTicket.setTotalPrice(ticket.getTotalPrice());
        }
        
        if (ticket.getNotes() != null) {
            existingTicket.setNotes(ticket.getNotes());
        }
        
        if (ticket.getCancellationReason() != null) {
            existingTicket.setCancellationReason(ticket.getCancellationReason());
        }
        
        if (ticket.getCancelledAt() != null) {
            existingTicket.setCancelledAt(ticket.getCancelledAt());
        }
        
        // Update ticket items if provided
        if (ticket.getTicketItems() != null && !ticket.getTicketItems().isEmpty()) {
            // For simplicity, we'll assume ticket items can't be changed after creation
            // In a real application, you might want to implement more sophisticated logic
            throw new InvalidOperationException("Ticket items cannot be updated after creation");
        }
        
        return ticketRepository.save(existingTicket);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        MovieTicket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + id));
            
        // Only allow deleting tickets that haven't been used
        if (ticket.getStatus() == TicketStatus.USED) {
            throw new InvalidOperationException("Cannot delete a used ticket");
        }
        
        // If ticket is confirmed, release the seats
        if (ticket.getStatus() == TicketStatus.CONFIRMED) {
            // Release seats
            List<Long> seatIds = ticket.getTicketItems().stream()
                .map(item -> item.getShowtimeSeat().getId())
                .collect(Collectors.toList());
                
            showtimeSeatService.batchUpdateSeatStatus(seatIds, SeatStatus.AVAILABLE);
        }
        
        // Delete the ticket
        ticketRepository.delete(ticket);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return ticketRepository.existsById(id);
    }

    @Override
    @Transactional
    public void cancelTicket(Long ticketId, String reason) {
        MovieTicket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
            
        // Check if ticket can be cancelled
        if (ticket.getStatus() != TicketStatus.CONFIRMED && ticket.getStatus() != TicketStatus.PENDING) {
            throw new InvalidOperationException("Only CONFIRMED or PENDING tickets can be cancelled");
        }
        
        // Check if showtime is too close to allow cancellation
        if (ChronoUnit.HOURS.between(LocalDateTime.now(), ticket.getShowtime().getStartTime()) < REFUND_DEADLINE_HOURS_BEFORE_SHOW) {
            throw new InvalidOperationException("Cannot cancel ticket less than " + REFUND_DEADLINE_HOURS_BEFORE_SHOW + " hours before showtime");
        }
        
        // Update ticket status
        ticket.setStatus(TicketStatus.CANCELLED);
        ticket.setCancellationReason(reason);
        ticket.setCancelledAt(LocalDateTime.now());
        
        // Release seats
        List<Long> seatIds = ticket.getTicketItems().stream()
            .map(item -> item.getShowtimeSeat().getId())
            .collect(Collectors.toList());
            
        showtimeSeatService.batchUpdateSeatStatus(seatIds, SeatStatus.AVAILABLE);
        
        // Process refund if payment was made
        if (ticket.getPaymentStatus() == PaymentStatus.PAID) {
            double refundAmount = calculateRefundAmount(ticket);
            processRefund(ticketId, refundAmount);
        }
        
        ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    public void processRefund(Long ticketId, double amount) {
        MovieTicket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
            
        if (ticket.getPaymentStatus() != PaymentStatus.PAID) {
            throw new InvalidOperationException("Cannot process refund for ticket with status: " + ticket.getPaymentStatus());
        }
        
        // Create refund transaction
        PaymentTransaction refund = new PaymentTransaction();
        refund.setTicket(ticket);
        refund.setAmount(-amount); // Negative amount for refund
        refund.setTransactionType(TransactionType.REFUND);
        refund.setStatus(TransactionStatus.COMPLETED);
        refund.setTransactionDate(LocalDateTime.now());
        refund.setPaymentMethod(ticket.getPaymentMethod());
        refund.setNotes("Refund for cancelled ticket #" + ticket.getBookingNumber());
        
        paymentTransactionRepository.save(refund);
        
        // Update ticket payment status
        ticket.setPaymentStatus(PaymentStatus.REFUNDED);
        ticket.setRefundAmount(amount);
        ticket.setRefundDate(LocalDateTime.now());
        
        ticketRepository.save(ticket);
        
        // TODO: Notify user about the refund
    }

    @Override
    public void sendTicketConfirmation(Long ticketId) {
        // Implementation depends on your notification service
        // This would typically send an email with ticket details and QR code
    }

    @Override
    public void sendReminderForUpcomingShow(Long ticketId) {
        // Implementation depends on your notification service
        // This would typically send a reminder email/SMS to the user
    }

    @Override
    @Transactional(readOnly = true)
    public double calculateTotalPrice(Long ticketId) {
        MovieTicket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
            
        return ticket.getTicketItems().stream()
            .mapToDouble(TicketItem::getPrice)
            .sum();
    }

    @Override
    @Transactional(readOnly = true)
    public int countTicketsSoldForShowtime(Long showtimeId) {
        return ticketRepository.countByShowtimeIdAndStatusNot(showtimeId, TicketStatus.CANCELLED);
    }

    @Override
    @Transactional(readOnly = true)
    public double calculateRevenueForShowtime(Long showtimeId) {
        List<MovieTicket> tickets = ticketRepository.findByShowtimeIdAndStatusNot(showtimeId, TicketStatus.CANCELLED);
        return tickets.stream()
            .mapToDouble(ticket -> ticket.getTicketItems().stream()
                .mapToDouble(TicketItem::getPrice)
                .sum())
            .sum();
    }

    @Override
    @Transactional(readOnly = true)
    public double calculateRevenueForTheater(Long theaterId, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();
        
        List<MovieTicket> tickets = ticketRepository.findByTheaterIdAndBookingDateBetween(
            theaterId, start, end, TicketStatus.CANCELLED);
            
        return tickets.stream()
            .mapToDouble(ticket -> ticket.getTicketItems().stream()
                .mapToDouble(TicketItem::getPrice)
                .sum())
            .sum();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTicket> findTicketsEligibleForRefund() {
        LocalDateTime cutoffTime = LocalDateTime.now().plusHours(REFUND_DEADLINE_HOURS_BEFORE_SHOW);
        return ticketRepository.findTicketsEligibleForRefund(cutoffTime);
    }

    @Override
    @Scheduled(cron = "0 0 * * * *") // Run every hour
    @Transactional
    public void processAutomaticRefunds() {
        List<MovieTicket> tickets = findTicketsEligibleForRefund();
        
        for (MovieTicket ticket : tickets) {
            try {
                double refundAmount = calculateRefundAmount(ticket);
                processRefund(ticket.getId(), refundAmount);
                
                // Update ticket status
                ticket.setStatus(TicketStatus.CANCELLED);
                ticket.setCancellationReason("Automatically cancelled due to showtime cancellation");
                ticket.setCancelledAt(LocalDateTime.now());
                
                ticketRepository.save(ticket);
                
            } catch (Exception e) {
                // Log the error and continue with other tickets
                // In a real application, you might want to implement retry logic
                e.printStackTrace();
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieTicket> findTicketsForReminder() {
        LocalDateTime reminderTime = LocalDateTime.now().plusHours(REMINDER_HOURS_BEFORE_SHOW);
        LocalDateTime reminderEndTime = reminderTime.plusMinutes(30); // 30-minute window
        
        return ticketRepository.findTicketsForReminder(
            reminderTime, 
            reminderEndTime,
            TicketStatus.CONFIRMED);
    }

    @Override
    @Scheduled(fixedRate = 1800000) // Run every 30 minutes
    public void sendShowtimeReminders() {
        List<MovieTicket> tickets = findTicketsForReminder();
        
        for (MovieTicket ticket : tickets) {
            try {
                sendReminderForUpcomingShow(ticket.getId());
                
                // Mark reminder as sent
                ticket.setReminderSent(true);
                ticketRepository.save(ticket);
                
            } catch (Exception e) {
                // Log the error and continue with other tickets
                e.printStackTrace();
            }
        }
    }
    
    private String generateBookingNumber() {
        // Generate a unique booking number (e.g., TKT-20230609-123456)
        String timestamp = String.valueOf(System.currentTimeMillis());
        String random = String.format("%06d", new Random().nextInt(999999));
        return "TKT-" + LocalDate.now().toString().replace("-", "") + "-" + random;
    }
    
    private void handleStatusTransition(MovieTicket ticket, TicketStatus newStatus) {
        TicketStatus currentStatus = ticket.getStatus();
        
        // Define allowed status transitions
        switch (currentStatus) {
            case PENDING:
                if (newStatus != TicketStatus.CONFIRMED && newStatus != TicketStatus.CANCELLED) {
                    throw new InvalidOperationException("Invalid status transition from " + currentStatus + " to " + newStatus);
                }
                break;
                
            case CONFIRMED:
                if (newStatus != TicketStatus.USED && newStatus != TicketStatus.CANCELLED) {
                    throw new InvalidOperationException("Invalid status transition from " + currentStatus + " to " + newStatus);
                }
                break;
                
            case USED:
                throw new InvalidOperationException("Cannot change status from USED to " + newStatus);
                
            case CANCELLED:
                throw new InvalidOperationException("Cannot change status from CANCELLED to " + newStatus);
                
            default:
                throw new IllegalStateException("Unknown ticket status: " + currentStatus);
        }
    }
    
    private double calculateRefundAmount(MovieTicket ticket) {
        if (ticket.getPaymentStatus() != PaymentStatus.PAID) {
            return 0.0;
        }
        
        // Calculate time until showtime
        long hoursUntilShow = ChronoUnit.HOURS.between(LocalDateTime.now(), ticket.getShowtime().getStartTime());
        
        // Apply refund policy
        double refundPercentage = 1.0; // Full refund by default
        
        if (hoursUntilShow < REFUND_DEADLINE_HOURS_BEFORE_SHOW) {
            // No refund if too close to showtime
            return 0.0;
        } else if (hoursUntilShow < 24) {
            // Partial refund if within 24 hours
            refundPercentage = REFUND_PERCENTAGE;
        }
        
        // Calculate total paid amount
        double totalPaid = ticket.getTicketItems().stream()
            .mapToDouble(TicketItem::getPrice)
            .sum();
            
        // Apply service fee if any
        // double serviceFee = calculateServiceFee(ticket);
        // totalPaid -= serviceFee;
        
        return totalPaid * refundPercentage;
    }
}
