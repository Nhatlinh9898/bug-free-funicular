package com.ecommerce.service.movietheater.impl;

import com.ecommerce.exception.InvalidOperationException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.movietheater.*;
import com.ecommerce.repository.movietheater.*;
import com.ecommerce.service.movietheater.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class SeatServiceImpl implements SeatService {

    private final SeatRepository seatRepository;
    private final ScreeningRoomRepository screeningRoomRepository;
    private final ShowtimeSeatRepository showtimeSeatRepository;
    private final MovieShowtimeRepository showtimeRepository;

    @Autowired
    public SeatServiceImpl(SeatRepository seatRepository,
                         ScreeningRoomRepository screeningRoomRepository,
                         ShowtimeSeatRepository showtimeSeatRepository,
                         MovieShowtimeRepository showtimeRepository) {
        this.seatRepository = seatRepository;
        this.screeningRoomRepository = screeningRoomRepository;
        this.showtimeSeatRepository = showtimeSeatRepository;
        this.showtimeRepository = showtimeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seat> findAll() {
        return seatRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Seat> findAll(Pageable pageable) {
        return seatRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seat> findByScreeningRoomId(Long screeningRoomId) {
        return seatRepository.findByScreeningRoomId(screeningRoomId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seat> findAvailableSeatsByScreeningRoomId(Long screeningRoomId) {
        return seatRepository.findByScreeningRoomIdAndStatus(screeningRoomId, SeatStatus.AVAILABLE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seat> findByShowtimeId(Long showtimeId) {
        return seatRepository.findByShowtimeId(showtimeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seat> findAvailableSeatsByShowtimeId(Long showtimeId) {
        return seatRepository.findAvailableSeatsByShowtimeId(showtimeId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Seat> findById(Long id) {
        return seatRepository.findById(id);
    }

    @Override
    @Transactional
    public Seat save(Seat seat) {
        // Validate required fields
        if (seat.getScreeningRoom() == null || seat.getScreeningRoom().getId() == null) {
            throw new IllegalArgumentException("Screening room is required for seat");
        }
        
        if (seat.getSeatNumber() == null || seat.getSeatNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Seat number is required");
        }
        
        // Verify screening room exists
        screeningRoomRepository.findById(seat.getScreeningRoom().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Screening room not found with id: " + seat.getScreeningRoom().getId()));
        
        // Check for duplicate seat number in the same room
        boolean seatExists = seatRepository.existsByScreeningRoomIdAndSeatNumber(
            seat.getScreeningRoom().getId(), seat.getSeatNumber().trim());
            
        if (seatExists) {
            throw new InvalidOperationException("Seat number " + seat.getSeatNumber() + " already exists in this screening room");
        }
        
        // Set default values if not provided
        if (seat.getSeatType() == null || seat.getSeatType().trim().isEmpty()) {
            seat.setSeatType("STANDARD");
        }
        
        if (seat.getStatus() == null) {
            seat.setStatus(SeatStatus.AVAILABLE);
        }
        
        // Save the seat
        Seat savedSeat = seatRepository.save(seat);
        
        // Create showtime seats for all future showtimes in this room
        createShowtimeSeatsForNewSeat(savedSeat);
        
        return savedSeat;
    }

    @Override
    @Transactional
    public Seat update(Seat seat) {
        if (seat.getId() == null) {
            throw new IllegalArgumentException("Seat ID must not be null for update");
        }
        
        // Check if seat exists
        Seat existingSeat = seatRepository.findById(seat.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Seat not found with id: " + seat.getId()));
        
        // Update fields that are allowed to be modified
        if (seat.getSeatNumber() != null && !seat.getSeatNumber().trim().isEmpty() 
                && !seat.getSeatNumber().equals(existingSeat.getSeatNumber())) {
            
            // Check for duplicate seat number in the same room
            boolean seatExists = seatRepository.existsByScreeningRoomIdAndSeatNumber(
                existingSeat.getScreeningRoom().getId(), seat.getSeatNumber().trim());
                
            if (seatExists) {
                throw new InvalidOperationException("Seat number " + seat.getSeatNumber() + " already exists in this screening room");
            }
            
            existingSeat.setSeatNumber(seat.getSeatNumber().trim());
        }
        
        if (seat.getSeatType() != null && !seat.getSeatType().trim().isEmpty()) {
            existingSeat.setSeatType(seat.getSeatType().trim());
        }
        
        if (seat.getRowLabel() != null) {
            existingSeat.setRowLabel(seat.getRowLabel());
        }
        
        if (seat.getPosition() != null) {
            existingSeat.setPosition(seat.getPosition());
        }
        
        // Status updates are handled by the updateSeatStatus method
        
        return seatRepository.save(existingSeat);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Seat seat = seatRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Seat not found with id: " + id));
        
        // Check if seat is booked in any showtime
        boolean isBooked = showtimeSeatRepository.existsBySeatIdAndStatus(seat.getId(), SeatStatus.BOOKED);
        if (isBooked) {
            throw new InvalidOperationException("Cannot delete seat that is booked in a showtime");
        }
        
        // Remove all showtime seats for this seat
        showtimeSeatRepository.deleteBySeatId(seat.getId());
        
        // Delete the seat
        seatRepository.delete(seat);
        
        // Update screening room capacity
        updateScreeningRoomCapacity(seat.getScreeningRoom().getId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return seatRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateSeatStatus(Long id, String status) {
        Seat seat = seatRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Seat not found with id: " + id));
        
        // Validate status
        try {
            SeatStatus newStatus = SeatStatus.valueOf(status);
            
            // If marking seat as UNAVAILABLE, check if it's booked in any future showtime
            if (newStatus == SeatStatus.UNAVAILABLE) {
                boolean isBooked = showtimeSeatRepository.existsBySeatIdAndStatus(seat.getId(), SeatStatus.BOOKED);
                if (isBooked) {
                    throw new InvalidOperationException("Cannot mark seat as UNAVAILABLE when it has active bookings");
                }
            }
            
            // Update status
            seat.setStatus(newStatus);
            seatRepository.save(seat);
            
            // Update status in all future showtime seats
            updateFutureShowtimeSeatStatus(seat.getId(), newStatus);
            
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid seat status: " + status);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSeatAvailableForShowtime(Long seatId, Long showtimeId) {
        return showtimeSeatRepository.isSeatAvailableForShowtime(seatId, showtimeId);
    }

    @Override
    @Transactional(readOnly = true)
    public int countAvailableSeatsByScreeningRoomId(Long screeningRoomId) {
        return seatRepository.countByScreeningRoomIdAndStatus(screeningRoomId, SeatStatus.AVAILABLE);
    }

    @Override
    @Transactional(readOnly = true)
    public int countAvailableSeatsByShowtimeId(Long showtimeId) {
        return showtimeSeatRepository.countByShowtimeIdAndStatus(showtimeId, SeatStatus.AVAILABLE);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAvailableSeatTypesByScreeningRoomId(Long screeningRoomId) {
        return seatRepository.findDistinctSeatTypesByScreeningRoomId(screeningRoomId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seat> findByScreeningRoomIdAndSeatType(Long screeningRoomId, String seatType) {
        return seatRepository.findByScreeningRoomIdAndSeatType(screeningRoomId, seatType);
    }

    @Override
    @Transactional
    public void batchUpdateSeatStatus(List<Long> seatIds, String status) {
        if (seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("Seat IDs cannot be null or empty");
        }
        
        // Validate status
        try {
            SeatStatus newStatus = SeatStatus.valueOf(status);
            
            // If marking seats as UNAVAILABLE, check if any are booked in future showtimes
            if (newStatus == SeatStatus.UNAVAILABLE) {
                boolean anyBooked = showtimeSeatRepository.existsBySeatIdInAndStatus(seatIds, SeatStatus.BOOKED);
                if (anyBooked) {
                    throw new InvalidOperationException("Cannot mark seats as UNAVAILABLE when they have active bookings");
                }
            }
            
            // Update status for all seats
            List<Seat> seats = seatRepository.findAllById(seatIds);
            for (Seat seat : seats) {
                seat.setStatus(newStatus);
            }
            seatRepository.saveAll(seats);
            
            // Update status in all future showtime seats
            updateFutureShowtimeSeatStatus(seatIds, newStatus);
            
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid seat status: " + status);
        }
    }
    
    private void createShowtimeSeatsForNewSeat(Seat seat) {
        // Find all future showtimes for this room
        List<MovieShowtime> futureShowtimes = showtimeRepository.findByScreeningRoomIdAndStartTimeAfter(
            seat.getScreeningRoom().getId(), java.time.LocalDateTime.now());
            
        // Create a showtime seat for each future showtime
        futureShowtimes.forEach(showtime -> {
            ShowtimeSeat showtimeSeat = new ShowtimeSeat();
            showtimeSeat.setShowtime(showtime);
            showtimeSeat.setSeat(seat);
            showtimeSeat.setStatus(seat.getStatus());
            showtimeSeatRepository.save(showtimeSeat);
        });
    }
    
    private void updateFutureShowtimeSeatStatus(Long seatId, SeatStatus newStatus) {
        // Find all future showtime seats for this seat
        List<ShowtimeSeat> futureShowtimeSeats = showtimeSeatRepository.findBySeatIdAndShowtimeStartTimeAfter(
            seatId, java.time.LocalDateTime.now());
            
        // Update status for each future showtime seat
        futureShowtimeSeats.forEach(showtimeSeat -> {
            // Only update if the seat is not already booked
            if (showtimeSeat.getStatus() != SeatStatus.BOOKED) {
                showtimeSeat.setStatus(newStatus);
                showtimeSeatRepository.save(showtimeSeat);
            }
        });
    }
    
    private void updateFutureShowtimeSeatStatus(List<Long> seatIds, SeatStatus newStatus) {
        // Find all future showtime seats for these seats
        List<ShowtimeSeat> futureShowtimeSeats = showtimeSeatRepository
            .findBySeatIdInAndShowtimeStartTimeAfter(seatIds, java.time.LocalDateTime.now());
            
        // Update status for each future showtime seat
        futureShowtimeSeats.forEach(showtimeSeat -> {
            // Only update if the seat is not already booked
            if (showtimeSeat.getStatus() != SeatStatus.BOOKED) {
                showtimeSeat.setStatus(newStatus);
            }
        });
        
        showtimeSeatRepository.saveAll(futureShowtimeSeats);
    }
    
    private void updateScreeningRoomCapacity(Long screeningRoomId) {
        int seatCount = seatRepository.countByScreeningRoomId(screeningRoomId);
        screeningRoomRepository.updateCapacity(screeningRoomId, seatCount);
    }
}
