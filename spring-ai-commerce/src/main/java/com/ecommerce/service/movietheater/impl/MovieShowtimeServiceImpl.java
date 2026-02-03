package com.ecommerce.service.movietheater.impl;

import com.ecommerce.exception.InvalidOperationException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.movietheater.*;
import com.ecommerce.repository.movietheater.*;
import com.ecommerce.service.movietheater.MovieShowtimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MovieShowtimeServiceImpl implements MovieShowtimeService {

    private final MovieShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final MovieTheaterRepository theaterRepository;
    private final ScreeningRoomRepository screeningRoomRepository;
    private final ShowtimeSeatRepository showtimeSeatRepository;
    private final MovieTicketRepository ticketRepository;

    @Autowired
    public MovieShowtimeServiceImpl(MovieShowtimeRepository showtimeRepository,
                                  MovieRepository movieRepository,
                                  MovieTheaterRepository theaterRepository,
                                  ScreeningRoomRepository screeningRoomRepository,
                                  ShowtimeSeatRepository showtimeSeatRepository,
                                  MovieTicketRepository ticketRepository) {
        this.showtimeRepository = showtimeRepository;
        this.movieRepository = movieRepository;
        this.theaterRepository = theaterRepository;
        this.screeningRoomRepository = screeningRoomRepository;
        this.showtimeSeatRepository = showtimeSeatRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieShowtime> findAll() {
        return showtimeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovieShowtime> findAll(Pageable pageable) {
        return showtimeRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieShowtime> findByMovieId(Long movieId) {
        return showtimeRepository.findByMovieId(movieId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieShowtime> findByTheaterId(Long theaterId) {
        return showtimeRepository.findByTheaterId(theaterId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieShowtime> findByTheaterAndMovie(Long theaterId, Long movieId) {
        return showtimeRepository.findByTheaterIdAndMovieId(theaterId, movieId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieShowtime> findByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Invalid date range");
        }
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        return showtimeRepository.findByStartTimeBetween(startDateTime, endDateTime);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieShowtime> findAvailableShowtimes(Long movieId, Long theaterId, LocalDate date) {
        if (movieId == null && theaterId == null) {
            throw new IllegalArgumentException("Either movieId or theaterId must be provided");
        }
        
        LocalDateTime startOfDay = date != null ? date.atStartOfDay() : LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = date != null ? date.atTime(LocalTime.MAX) : LocalDate.now().atTime(LocalTime.MAX);
        
        if (movieId != null && theaterId != null) {
            return showtimeRepository.findByMovieIdAndTheaterIdAndStartTimeBetween(
                movieId, theaterId, startOfDay, endOfDay);
        } else if (movieId != null) {
            return showtimeRepository.findByMovieIdAndStartTimeBetween(movieId, startOfDay, endOfDay);
        } else {
            return showtimeRepository.findByTheaterIdAndStartTimeBetween(theaterId, startOfDay, endOfDay);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MovieShowtime> findById(Long id) {
        return showtimeRepository.findById(id);
    }

    @Override
    @Transactional
    public MovieShowtime save(MovieShowtime showtime) {
        // Validate required relationships
        if (showtime.getMovie() == null || showtime.getMovie().getId() == null) {
            throw new IllegalArgumentException("Showtime must be associated with a movie");
        }
        if (showtime.getTheater() == null || showtime.getTheater().getId() == null) {
            throw new IllegalArgumentException("Showtime must be associated with a theater");
        }
        if (showtime.getScreeningRoom() == null || showtime.getScreeningRoom().getId() == null) {
            throw new IllegalArgumentException("Showtime must be associated with a screening room");
        }
        
        // Verify movie exists
        Movie movie = movieRepository.findById(showtime.getMovie().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + showtime.getMovie().getId()));
        
        // Verify theater exists
        MovieTheater theater = theaterRepository.findById(showtime.getTheater().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Theater not found with id: " + showtime.getTheater().getId()));
        
        // Verify screening room exists and belongs to the theater
        ScreeningRoom screeningRoom = screeningRoomRepository.findById(showtime.getScreeningRoom().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Screening room not found with id: " + showtime.getScreeningRoom().getId()));
        
        if (!screeningRoom.getTheater().getId().equals(theater.getId())) {
            throw new InvalidOperationException("Screening room does not belong to the specified theater");
        }
        
        // Set end time if not provided (default to movie duration + 30 minutes for cleaning)
        if (showtime.getStartTime() != null && showtime.getEndTime() == null && movie.getDuration() != null) {
            showtime.setEndTime(showtime.getStartTime().plusMinutes(movie.getDuration() + 30));
        }
        
        // Check for overlapping showtimes in the same screening room
        if (showtime.getStartTime() != null && showtime.getEndTime() != null) {
            checkForOverlappingShowtimes(showtime);
        }
        
        // Set default status if not provided
        if (showtime.getStatus() == null) {
            showtime.setStatus(MovieShowtime.ShowtimeStatus.SCHEDULED);
        }
        
        // Save the showtime
        MovieShowtime savedShowtime = showtimeRepository.save(showtime);
        
        // Create showtime seats if not exists
        createShowtimeSeatsIfNeeded(savedShowtime, screeningRoom);
        
        return savedShowtime;
    }

    @Override
    @Transactional
    public MovieShowtime update(MovieShowtime showtime) {
        if (showtime.getId() == null) {
            throw new IllegalArgumentException("Showtime ID must not be null for update");
        }
        
        // Check if showtime exists
        MovieShowtime existingShowtime = showtimeRepository.findById(showtime.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Showtime not found with id: " + showtime.getId()));
        
        // Prevent updating a cancelled showtime
        if (existingShowtime.getStatus() == MovieShowtime.ShowtimeStatus.CANCELLED) {
            throw new InvalidOperationException("Cannot update a cancelled showtime");
        }
        
        // Update fields that are allowed to be modified
        boolean timeOrRoomChanged = false;
        
        if (showtime.getStartTime() != null && !showtime.getStartTime().equals(existingShowtime.getStartTime())) {
            existingShowtime.setStartTime(showtime.getStartTime());
            timeOrRoomChanged = true;
        }
        
        if (showtime.getEndTime() != null && !showtime.getEndTime().equals(existingShowtime.getEndTime())) {
            existingShowtime.setEndTime(showtime.getEndTime());
            timeOrRoomChanged = true;
        }
        
        if (showtime.getScreeningRoom() != null && showtime.getScreeningRoom().getId() != null && 
            !showtime.getScreeningRoom().getId().equals(existingShowtime.getScreeningRoom().getId())) {
            
            // Verify new screening room exists and belongs to the same theater
            ScreeningRoom newScreeningRoom = screeningRoomRepository.findById(showtime.getScreeningRoom().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Screening room not found with id: " + showtime.getScreeningRoom().getId()));
            
            if (!newScreeningRoom.getTheater().getId().equals(existingShowtime.getTheater().getId())) {
                throw new InvalidOperationException("Cannot move showtime to a screening room in a different theater");
            }
            
            existingShowtime.setScreeningRoom(newScreeningRoom);
            timeOrRoomChanged = true;
        }
        
        if (showtime.getStatus() != null) {
            existingShowtime.setStatus(showtime.getStatus());
        }
        
        if (showtime.getTicketPrice() != null) {
            existingShowtime.setTicketPrice(showtime.getTicketPrice());
        }
        
        if (showtime.getIs3d() != null) {
            existingShowtime.setIs3d(showtime.getIs3d());
        }
        
        if (showtime.getIsImax() != null) {
            existingShowtime.setIsImax(showtime.getIsImax());
        }
        
        if (showtime.getIsVip() != null) {
            existingShowtime.setIsVip(showtime.getIsVip());
        }
        
        // If time or room changed, check for overlapping showtimes
        if (timeOrRoomChanged) {
            checkForOverlappingShowtimes(existingShowtime);
            
            // Recreate showtime seats if screening room changed
            if (showtime.getScreeningRoom() != null && showtime.getScreeningRoom().getId() != null && 
                !showtime.getScreeningRoom().getId().equals(existingShowtime.getScreeningRoom().getId())) {
                
                // Delete existing showtime seats
                showtimeSeatRepository.deleteByShowtimeId(existingShowtime.getId());
                
                // Create new showtime seats for the new screening room
                createShowtimeSeatsIfNeeded(existingShowtime, existingShowtime.getScreeningRoom());
            }
        }
        
        return showtimeRepository.save(existingShowtime);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!showtimeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Showtime not found with id: " + id);
        }
        
        // Check if there are any tickets booked for this showtime
        long ticketCount = ticketRepository.countByShowtimeId(id);
        if (ticketCount > 0) {
            throw new InvalidOperationException("Cannot delete showtime with existing tickets. Cancel it instead.");
        }
        
        // Delete showtime seats
        showtimeSeatRepository.deleteByShowtimeId(id);
        
        // Delete the showtime
        showtimeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return showtimeRepository.existsById(id);
    }

    @Override
    @Transactional
    public void cancelShowtime(Long id, String reason) {
        MovieShowtime showtime = showtimeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Showtime not found with id: " + id));
        
        // Only allow cancelling scheduled showtimes
        if (showtime.getStatus() != MovieShowtime.ShowtimeStatus.SCHEDULED) {
            throw new InvalidOperationException("Only scheduled showtimes can be cancelled");
        }
        
        // Check if showtime is in the future
        if (showtime.getStartTime().isBefore(LocalDateTime.now())) {
            throw new InvalidOperationException("Cannot cancel a showtime that has already started or ended");
        }
        
        // Update status and cancellation reason
        showtime.setStatus(MovieShowtime.ShowtimeStatus.CANCELLED);
        showtime.setCancellationReason(reason);
        
        // Refund any booked tickets
        refundBookedTickets(showtime.getId(), "Showtime cancelled: " + reason);
        
        showtimeRepository.save(showtime);
    }

    @Override
    @Transactional
    public void rescheduleShowtime(Long id, LocalDateTime newStartTime, LocalDateTime newEndTime) {
        if (newStartTime == null || newEndTime == null || newStartTime.isAfter(newEndTime)) {
            throw new IllegalArgumentException("Invalid start/end time for rescheduling");
        }
        
        MovieShowtime showtime = showtimeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Showtime not found with id: " + id));
        
        // Only allow rescheduling scheduled showtimes
        if (showtime.getStatus() != MovieShowtime.ShowtimeStatus.SCHEDULED) {
            throw new InvalidOperationException("Only scheduled showtimes can be rescheduled");
        }
        
        // Check if showtime is in the future
        if (showtime.getStartTime().isBefore(LocalDateTime.now())) {
            throw new InvalidOperationException("Cannot reschedule a showtime that has already started");
        }
        
        // Check for overlapping showtimes with the new time
        boolean hasOverlap = showtimeRepository.existsByScreeningRoomAndTimeRange(
            showtime.getScreeningRoom().getId(),
            showtime.getId(), // exclude current showtime from overlap check
            newStartTime,
            newEndTime
        );
        
        if (hasOverlap) {
            throw new InvalidOperationException("The screening room is already booked for the requested time");
        }
        
        // Update showtime
        showtime.setStartTime(newStartTime);
        showtime.setEndTime(newEndTime);
        
        // Notify customers of the change (implementation depends on notification service)
        notifyCustomersOfReschedule(showtime);
        
        showtimeRepository.save(showtime);
    }

    @Override
    @Transactional(readOnly = true)
    public int getAvailableSeats(Long showtimeId) {
        if (!showtimeRepository.existsById(showtimeId)) {
            throw new ResourceNotFoundException("Showtime not found with id: " + showtimeId);
        }
        
        return showtimeRepository.countAvailableSeats(showtimeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieShowtime> findUpcomingShowtimesByTheater(Long theaterId, int daysAhead) {
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusDays(daysAhead);
        
        return showtimeRepository.findByTheaterIdAndStartTimeBetween(
            theaterId, start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieShowtime> findShowtimesForBooking(Long movieId, Long theaterId, LocalDate date) {
        if (movieId == null || theaterId == null) {
            throw new IllegalArgumentException("Both movieId and theaterId are required");
        }
        
        LocalDateTime startOfDay = date != null ? date.atStartOfDay() : LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = date != null ? date.atTime(LocalTime.MAX) : LocalDate.now().atTime(LocalTime.MAX);
        
        return showtimeRepository.findByMovieIdAndTheaterIdAndStartTimeBetween(
            movieId, theaterId, startOfDay, endOfDay);
    }
    
    private void checkForOverlappingShowtimes(MovieShowtime showtime) {
        if (showtime.getScreeningRoom() == null || showtime.getStartTime() == null || showtime.getEndTime() == null) {
            throw new IllegalArgumentException("Screening room, start time, and end time are required");
        }
        
        boolean hasOverlap = showtimeRepository.existsByScreeningRoomAndTimeRange(
            showtime.getScreeningRoom().getId(),
            showtime.getId() != null ? showtime.getId() : -1L, // For new showtime, use -1 to exclude nothing
            showtime.getStartTime(),
            showtime.getEndTime()
        );
        
        if (hasOverlap) {
            throw new InvalidOperationException("The screening room is already booked for the requested time");
        }
    }
    
    private void createShowtimeSeatsIfNeeded(MovieShowtime showtime, ScreeningRoom screeningRoom) {
        // Check if seats already exist for this showtime
        if (!showtimeSeatRepository.existsByShowtimeId(showtime.getId())) {
            // Create a showtime seat for each seat in the screening room
            screeningRoom.getSeats().forEach(seat -> {
                ShowtimeSeat showtimeSeat = new ShowtimeSeat();
                showtimeSeat.setShowtime(showtime);
                showtimeSeat.setSeat(seat);
                showtimeSeat.setStatus(SeatStatus.AVAILABLE);
                showtimeSeatRepository.save(showtimeSeat);
            });
        }
    }
    
    private void refundBookedTickets(Long showtimeId, String reason) {
        // Find all tickets for this showtime
        List<MovieTicket> tickets = ticketRepository.findByShowtimeId(showtimeId);
        
        // Process refund for each ticket
        tickets.forEach(ticket -> {
            if (ticket.getStatus() == MovieTicket.TicketStatus.CONFIRMED ||
                ticket.getStatus() == MovieTicket.TicketStatus.PAID) {
                
                // Update ticket status
                ticket.setStatus(MovieTicket.TicketStatus.REFUNDED);
                ticket.setCancellationReason(reason);
                ticket.setCancelledAt(LocalDateTime.now());
                
                // Process refund (implementation depends on payment service)
                processRefund(ticket);
                
                // Notify customer (implementation depends on notification service)
                notifyCustomerOfRefund(ticket);
            }
        });
        
        // Save updated tickets
        ticketRepository.saveAll(tickets);
    }
    
    private void processRefund(MovieTicket ticket) {
        // Implementation depends on your payment service
        // This is a placeholder for the actual refund logic
        // You would typically call your payment provider's API here
    }
    
    private void notifyCustomerOfRefund(MovieTicket ticket) {
        // Implementation depends on your notification service
        // This could be email, SMS, push notification, etc.
    }
    
    private void notifyCustomersOfReschedule(MovieShowtime showtime) {
        // Implementation depends on your notification service
        // This would notify all customers who have booked tickets for this showtime
    }
}
