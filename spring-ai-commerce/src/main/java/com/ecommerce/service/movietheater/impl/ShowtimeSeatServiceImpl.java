package com.ecommerce.service.movietheater.impl;

import com.ecommerce.exception.InvalidOperationException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.movietheater.*;
import com.ecommerce.repository.movietheater.*;
import com.ecommerce.service.movietheater.ShowtimeSeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ShowtimeSeatServiceImpl implements ShowtimeSeatService {

    private static final int RESERVATION_TIMEOUT_MINUTES = 10;

    private final ShowtimeSeatRepository showtimeSeatRepository;
    private final MovieShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final MovieTicketRepository ticketRepository;
    private final UserRepository userRepository;

    @Autowired
    public ShowtimeSeatServiceImpl(ShowtimeSeatRepository showtimeSeatRepository,
                                 MovieShowtimeRepository showtimeRepository,
                                 SeatRepository seatRepository,
                                 MovieTicketRepository ticketRepository,
                                 UserRepository userRepository) {
        this.showtimeSeatRepository = showtimeSeatRepository;
        this.showtimeRepository = showtimeRepository;
        this.seatRepository = seatRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeSeat> findAll() {
        return showtimeSeatRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ShowtimeSeat> findAll(Pageable pageable) {
        return showtimeSeatRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeSeat> findByShowtimeId(Long showtimeId) {
        return showtimeSeatRepository.findByShowtimeId(showtimeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeSeat> findBySeatId(Long seatId) {
        return showtimeSeatRepository.findBySeatId(seatId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeSeat> findByShowtimeIdAndStatus(Long showtimeId, SeatStatus status) {
        return showtimeSeatRepository.findByShowtimeIdAndStatus(showtimeId, status);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ShowtimeSeat> findById(Long id) {
        return showtimeSeatRepository.findById(id);
    }

    @Override
    @Transactional
    public ShowtimeSeat save(ShowtimeSeat showtimeSeat) {
        // Validate required fields
        if (showtimeSeat.getShowtime() == null || showtimeSeat.getShowtime().getId() == null) {
            throw new IllegalArgumentException("Showtime is required for showtime seat");
        }
        
        if (showtimeSeat.getSeat() == null || showtimeSeat.getSeat().getId() == null) {
            throw new IllegalArgumentException("Seat is required for showtime seat");
        }
        
        // Verify showtime exists and is in the future
        MovieShowtime showtime = showtimeRepository.findById(showtimeSeat.getShowtime().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Showtime not found with id: " + showtimeSeat.getShowtime().getId()));
            
        if (showtime.getStartTime().isBefore(LocalDateTime.now())) {
            throw new InvalidOperationException("Cannot add seat to a showtime that has already started");
        }
        
        // Verify seat exists and belongs to the showtime's screening room
        Seat seat = seatRepository.findById(showtimeSeat.getSeat().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Seat not found with id: " + showtimeSeat.getSeat().getId()));
            
        if (!seat.getScreeningRoom().getId().equals(showtime.getScreeningRoom().getId())) {
            throw new InvalidOperationException("Seat does not belong to the showtime's screening room");
        }
        
        // Check if showtime seat already exists
        boolean exists = showtimeSeatRepository.existsByShowtimeIdAndSeatId(
            showtimeSeat.getShowtime().getId(), 
            showtimeSeat.getSeat().getId());
            
        if (exists) {
            throw new InvalidOperationException("Seat is already assigned to this showtime");
        }
        
        // Set default values if not provided
        if (showtimeSeat.getStatus() == null) {
            showtimeSeat.setStatus(SeatStatus.AVAILABLE);
        }
        
        if (showtimeSeat.getPrice() == null) {
            // Default to showtime's base price or seat type price
            showtimeSeat.setPrice(showtime.getTicketPrice());
        }
        
        return showtimeSeatRepository.save(showtimeSeat);
    }

    @Override
    @Transactional
    public ShowtimeSeat update(ShowtimeSeat showtimeSeat) {
        if (showtimeSeat.getId() == null) {
            throw new IllegalArgumentException("Showtime seat ID must not be null for update");
        }
        
        // Check if showtime seat exists
        ShowtimeSeat existingSeat = showtimeSeatRepository.findById(showtimeSeat.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Showtime seat not found with id: " + showtimeSeat.getId()));
        
        // Don't allow updating showtime or seat - create a new showtime seat instead
        if ((showtimeSeat.getShowtime() != null && !showtimeSeat.getShowtime().getId().equals(existingSeat.getShowtime().getId())) ||
            (showtimeSeat.getSeat() != null && !showtimeSeat.getSeat().getId().equals(existingSeat.getSeat().getId()))) {
            throw new InvalidOperationException("Cannot change showtime or seat for an existing showtime seat");
        }
        
        // Update status if provided
        if (showtimeSeat.getStatus() != null) {
            // Additional validation for status changes
            if (existingSeat.getStatus() == SeatStatus.BOOKED && 
                (showtimeSeat.getStatus() == SeatStatus.AVAILABLE || showtimeSeat.getStatus() == SeatStatus.RESERVED)) {
                throw new InvalidOperationException("Cannot change status from BOOKED to " + showtimeSeat.getStatus());
            }
            
            existingSeat.setStatus(showtimeSeat.getStatus());
        }
        
        // Update price if provided
        if (showtimeSeat.getPrice() != null && showtimeSeat.getPrice() > 0) {
            existingSeat.setPrice(showtimeSeat.getPrice());
        }
        
        // Update reserved by user if provided
        if (showtimeSeat.getReservedBy() != null) {
            existingSeat.setReservedBy(showtimeSeat.getReservedBy());
        }
        
        // Update reservation time if provided
        if (showtimeSeat.getReservedAt() != null) {
            existingSeat.setReservedAt(showtimeSeat.getReservedAt());
        }
        
        // Update ticket reference if provided
        if (showtimeSeat.getTicket() != null) {
            existingSeat.setTicket(showtimeSeat.getTicket());
        }
        
        return showtimeSeatRepository.save(existingSeat);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        ShowtimeSeat showtimeSeat = showtimeSeatRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Showtime seat not found with id: " + id));
        
        // Don't allow deleting if seat is already booked
        if (showtimeSeat.getStatus() == SeatStatus.BOOKED) {
            throw new InvalidOperationException("Cannot delete a booked showtime seat");
        }
        
        showtimeSeatRepository.delete(showtimeSeat);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return showtimeSeatRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateSeatStatus(Long id, SeatStatus status) {
        ShowtimeSeat showtimeSeat = showtimeSeatRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Showtime seat not found with id: " + id));
        
        // Validate status transition
        if (showtimeSeat.getStatus() == SeatStatus.BOOKED && 
            (status == SeatStatus.AVAILABLE || status == SeatStatus.RESERVED)) {
            throw new InvalidOperationException("Cannot change status from BOOKED to " + status);
        }
        
        showtimeSeat.setStatus(status);
        showtimeSeatRepository.save(showtimeSeat);
    }

    @Override
    @Transactional
    public void batchUpdateSeatStatus(List<Long> showtimeSeatIds, SeatStatus status) {
        if (showtimeSeatIds == null || showtimeSeatIds.isEmpty()) {
            throw new IllegalArgumentException("Showtime seat IDs cannot be null or empty");
        }
        
        // Validate status transition for all seats
        if (status == SeatStatus.AVAILABLE || status == SeatStatus.RESERVED) {
            List<ShowtimeSeat> bookedSeats = showtimeSeatRepository
                .findByIdInAndStatus(showtimeSeatIds, SeatStatus.BOOKED);
                
            if (!bookedSeats.isEmpty()) {
                throw new InvalidOperationException("Cannot change status of booked seats to " + status);
            }
        }
        
        // Update status for all seats
        List<ShowtimeSeat> seats = showtimeSeatRepository.findAllById(showtimeSeatIds);
        seats.forEach(seat -> seat.setStatus(status));
        showtimeSeatRepository.saveAll(seats);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSeatAvailable(Long showtimeId, Long seatId) {
        return showtimeSeatRepository.isSeatAvailable(showtimeId, seatId);
    }

    @Override
    @Transactional(readOnly = true)
    public int countAvailableSeatsByShowtime(Long showtimeId) {
        return showtimeSeatRepository.countByShowtimeIdAndStatus(showtimeId, SeatStatus.AVAILABLE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeSeat> findAvailableSeatsByShowtime(Long showtimeId) {
        return showtimeSeatRepository.findByShowtimeIdAndStatus(showtimeId, SeatStatus.AVAILABLE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeSeat> findBookedSeatsByShowtime(Long showtimeId) {
        return showtimeSeatRepository.findByShowtimeIdAndStatus(showtimeId, SeatStatus.BOOKED);
    }

    @Override
    @Transactional
    public void reserveSeats(List<Long> showtimeSeatIds, Long userId) {
        if (showtimeSeatIds == null || showtimeSeatIds.isEmpty()) {
            throw new IllegalArgumentException("Showtime seat IDs cannot be null or empty");
        }
        
        // Verify user exists
        userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        // Get all showtime seats
        List<ShowtimeSeat> seats = showtimeSeatRepository.findAllById(showtimeSeatIds);
        
        // Validate all seats exist and are available
        if (seats.size() != showtimeSeatIds.size()) {
            throw new ResourceNotFoundException("One or more showtime seats not found");
        }
        
        // Check if all seats are available
        List<ShowtimeSeat> unavailableSeats = seats.stream()
            .filter(seat -> seat.getStatus() != SeatStatus.AVAILABLE)
            .collect(Collectors.toList());
            
        if (!unavailableSeats.isEmpty()) {
            throw new InvalidOperationException("One or more seats are not available for reservation");
        }
        
        // Reserve all seats
        LocalDateTime now = LocalDateTime.now();
        seats.forEach(seat -> {
            seat.setStatus(SeatStatus.RESERVED);
            seat.setReservedBy(userId);
            seat.setReservedAt(now);
        });
        
        showtimeSeatRepository.saveAll(seats);
    }

    @Override
    @Transactional
    public void confirmSeatReservations(List<Long> showtimeSeatIds, Long ticketId) {
        if (showtimeSeatIds == null || showtimeSeatIds.isEmpty()) {
            throw new IllegalArgumentException("Showtime seat IDs cannot be null or empty");
        }
        
        // Verify ticket exists
        MovieTicket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
        
        // Get all showtime seats
        List<ShowtimeSeat> seats = showtimeSeatRepository.findAllById(showtimeSeatIds);
        
        // Validate all seats exist and are reserved
        if (seats.size() != showtimeSeatIds.size()) {
            throw new ResourceNotFoundException("One or more showtime seats not found");
        }
        
        // Check if all seats are reserved
        List<ShowtimeSeat> invalidSeats = seats.stream()
            .filter(seat -> seat.getStatus() != SeatStatus.RESERVED || 
                           !seat.getReservedBy().equals(ticket.getUser().getId()))
            .collect(Collectors.toList());
            
        if (!invalidSeats.isEmpty()) {
            throw new InvalidOperationException("One or more seats are not reserved by the ticket owner");
        }
        
        // Confirm reservations by updating status to BOOKED and linking to ticket
        LocalDateTime now = LocalDateTime.now();
        seats.forEach(seat -> {
            seat.setStatus(SeatStatus.BOOKED);
            seat.setTicket(ticket);
            seat.setBookedAt(now);
        });
        
        showtimeSeatRepository.saveAll(seats);
    }

    @Override
    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    @Transactional
    public void releaseExpiredReservations(int minutes) {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(minutes);
        List<ShowtimeSeat> expiredReservations = showtimeSeatRepository
            .findByStatusAndReservedAtBefore(SeatStatus.RESERVED, threshold);
            
        if (!expiredReservations.isEmpty()) {
            expiredReservations.forEach(seat -> {
                seat.setStatus(SeatStatus.AVAILABLE);
                seat.setReservedBy(null);
                seat.setReservedAt(null);
            });
            
            showtimeSeatRepository.saveAll(expiredReservations);
            
            // TODO: Notify users about expired reservations
        }
    }

    @Override
    @Transactional
    public void releaseReservation(Long showtimeSeatId) {
        ShowtimeSeat seat = showtimeSeatRepository.findById(showtimeSeatId)
            .orElseThrow(() -> new ResourceNotFoundException("Showtime seat not found with id: " + showtimeSeatId));
            
        if (seat.getStatus() != SeatStatus.RESERVED) {
            throw new InvalidOperationException("Only reserved seats can be released");
        }
        
        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setReservedBy(null);
        seat.setReservedAt(null);
        
        showtimeSeatRepository.save(seat);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeSeat> findReservedSeatsByUser(Long userId) {
        return showtimeSeatRepository.findByReservedBy(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShowtimeSeat> findReservedSeatsByShowtime(Long showtimeId) {
        return showtimeSeatRepository.findByShowtimeIdAndStatus(showtimeId, SeatStatus.RESERVED);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSeatReservedByUser(Long showtimeSeatId, Long userId) {
        return showtimeSeatRepository.existsByIdAndReservedBy(showtimeSeatId, userId);
    }

    @Override
    @Transactional
    public void validateSeatsForBooking(List<Long> showtimeSeatIds) {
        if (showtimeSeatIds == null || showtimeSeatIds.isEmpty()) {
            throw new IllegalArgumentException("Showtime seat IDs cannot be null or empty");
        }
        
        // Get all showtime seats
        List<ShowtimeSeat> seats = showtimeSeatRepository.findAllById(showtimeSeatIds);
        
        // Validate all seats exist
        if (seats.size() != showtimeSeatIds.size()) {
            throw new ResourceNotFoundException("One or more showtime seats not found");
        }
        
        // Check if all seats are from the same showtime
        Set<Long> showtimeIds = seats.stream()
            .map(seat -> seat.getShowtime().getId())
            .collect(Collectors.toSet());
            
        if (showtimeIds.size() != 1) {
            throw new InvalidOperationException("All seats must be from the same showtime");
        }
        
        // Check if all seats are available or reserved by the same user
        Long showtimeId = showtimeIds.iterator().next();
        Long userId = null;
        
        for (ShowtimeSeat seat : seats) {
            if (seat.getStatus() == SeatStatus.BOOKED) {
                throw new InvalidOperationException("One or more seats are already booked");
            } else if (seat.getStatus() == SeatStatus.RESERVED) {
                if (userId == null) {
                    userId = seat.getReservedBy();
                } else if (!userId.equals(seat.getReservedBy())) {
                    throw new InvalidOperationException("Seats are reserved by different users");
                }
            } else if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new InvalidOperationException("One or more seats are not available");
            }
            
            // Check if seat reservation has expired
            if (seat.getStatus() == SeatStatus.RESERVED && 
                seat.getReservedAt().plusMinutes(RESERVATION_TIMEOUT_MINUTES).isBefore(LocalDateTime.now())) {
                releaseReservation(seat.getId());
                throw new InvalidOperationException("Seat reservation has expired. Please try again.");
            }
        }
    }

    @Override
    @Transactional
    public void updateSeatPricing(Long showtimeSeatId, double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        
        ShowtimeSeat seat = showtimeSeatRepository.findById(showtimeSeatId)
            .orElseThrow(() -> new ResourceNotFoundException("Showtime seat not found with id: " + showtimeSeatId));
            
        seat.setPrice(price);
        showtimeSeatRepository.save(seat);
    }

    @Override
    @Transactional
    public void batchUpdateSeatPricing(List<Long> showtimeSeatIds, double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        
        if (showtimeSeatIds == null || showtimeSeatIds.isEmpty()) {
            throw new IllegalArgumentException("Showtime seat IDs cannot be null or empty");
        }
        
        List<ShowtimeSeat> seats = showtimeSeatRepository.findAllById(showtimeSeatIds);
        seats.forEach(seat -> seat.setPrice(price));
        showtimeSeatRepository.saveAll(seats);
    }
}
