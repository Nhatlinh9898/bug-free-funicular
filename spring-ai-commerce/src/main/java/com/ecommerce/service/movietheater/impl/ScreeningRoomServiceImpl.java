package com.ecommerce.service.movietheater.impl;

import com.ecommerce.exception.InvalidOperationException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.movietheater.*;
import com.ecommerce.repository.movietheater.*;
import com.ecommerce.service.movietheater.ScreeningRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ScreeningRoomServiceImpl implements ScreeningRoomService {

    private final ScreeningRoomRepository screeningRoomRepository;
    private final MovieTheaterRepository theaterRepository;
    private final SeatRepository seatRepository;
    private final MovieShowtimeRepository showtimeRepository;
    private final ShowtimeSeatRepository showtimeSeatRepository;

    @Autowired
    public ScreeningRoomServiceImpl(ScreeningRoomRepository screeningRoomRepository,
                                  MovieTheaterRepository theaterRepository,
                                  SeatRepository seatRepository,
                                  MovieShowtimeRepository showtimeRepository,
                                  ShowtimeSeatRepository showtimeSeatRepository) {
        this.screeningRoomRepository = screeningRoomRepository;
        this.theaterRepository = theaterRepository;
        this.seatRepository = seatRepository;
        this.showtimeRepository = showtimeRepository;
        this.showtimeSeatRepository = showtimeSeatRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScreeningRoom> findAll() {
        return screeningRoomRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ScreeningRoom> findAll(Pageable pageable) {
        return screeningRoomRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScreeningRoom> findByTheaterId(Long theaterId) {
        return screeningRoomRepository.findByTheaterId(theaterId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ScreeningRoom> findById(Long id) {
        return screeningRoomRepository.findById(id);
    }

    @Override
    @Transactional
    public ScreeningRoom save(ScreeningRoom screeningRoom) {
        // Validate required fields
        if (screeningRoom.getName() == null || screeningRoom.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Screening room name is required");
        }
        
        if (screeningRoom.getTheater() == null || screeningRoom.getTheater().getId() == null) {
            throw new IllegalArgumentException("Theater is required for screening room");
        }
        
        // Verify theater exists
        theaterRepository.findById(screeningRoom.getTheater().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Theater not found with id: " + screeningRoom.getTheater().getId()));
        
        // Set default values if not provided
        if (screeningRoom.getCapacity() == null) {
            screeningRoom.setCapacity(0); // Will be updated when seats are added
        }
        if (screeningRoom.getIsActive() == null) {
            screeningRoom.setIsActive(true);
        }
        if (screeningRoom.getRoomType() == null) {
            screeningRoom.setRoomType("STANDARD");
        }
        
        return screeningRoomRepository.save(screeningRoom);
    }

    @Override
    @Transactional
    public ScreeningRoom update(ScreeningRoom screeningRoom) {
        if (screeningRoom.getId() == null) {
            throw new IllegalArgumentException("Screening room ID must not be null for update");
        }
        
        // Check if screening room exists
        ScreeningRoom existingRoom = screeningRoomRepository.findById(screeningRoom.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Screening room not found with id: " + screeningRoom.getId()));
        
        // Update fields that are allowed to be modified
        if (screeningRoom.getName() != null && !screeningRoom.getName().trim().isEmpty()) {
            existingRoom.setName(screeningRoom.getName().trim());
        }
        if (screeningRoom.getDescription() != null) {
            existingRoom.setDescription(screeningRoom.getDescription());
        }
        if (screeningRoom.getRoomType() != null) {
            existingRoom.setRoomType(screeningRoom.getRoomType());
        }
        if (screeningRoom.getIsActive() != null) {
            existingRoom.setIsActive(screeningRoom.getIsActive());
        }
        
        // Don't allow updating capacity directly - it's calculated from seats
        // Don't allow updating theater - create a new room in the new theater instead
        
        return screeningRoomRepository.save(existingRoom);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!screeningRoomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Screening room not found with id: " + id);
        }
        
        // Check if there are any scheduled showtimes for this room
        boolean hasShowtimes = showtimeRepository.existsByScreeningRoomId(id);
        if (hasShowtimes) {
            throw new InvalidOperationException("Cannot delete screening room with scheduled showtimes");
        }
        
        // Remove all seats associated with this room
        seatRepository.deleteByScreeningRoomId(id);
        
        // Remove all showtime seats associated with this room's showtimes
        showtimeSeatRepository.deleteByScreeningRoomId(id);
        
        // Delete the screening room
        screeningRoomRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return screeningRoomRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateRoomStatus(Long id, boolean isActive) {
        ScreeningRoom room = screeningRoomRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Screening room not found with id: " + id));
        
        // If deactivating, check for upcoming showtimes
        if (!isActive) {
            boolean hasUpcomingShowtimes = showtimeRepository.existsByScreeningRoomIdAndStartTimeAfter(
                id, java.time.LocalDateTime.now());
                
            if (hasUpcomingShowtimes) {
                throw new InvalidOperationException("Cannot deactivate room with scheduled showtimes");
            }
        }
        
        room.setIsActive(isActive);
        screeningRoomRepository.save(room);
    }

    @Override
    @Transactional(readOnly = true)
    public int getTotalSeats(Long roomId) {
        if (!screeningRoomRepository.existsById(roomId)) {
            throw new ResourceNotFoundException("Screening room not found with id: " + roomId);
        }
        return seatRepository.countByScreeningRoomId(roomId);
    }

    @Override
    @Transactional(readOnly = true)
    public int getAvailableSeats(Long roomId) {
        if (!screeningRoomRepository.existsById(roomId)) {
            throw new ResourceNotFoundException("Screening room not found with id: " + roomId);
        }
        return seatRepository.countAvailableSeatsByScreeningRoomId(roomId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAvailableSeatTypes(Long roomId) {
        if (!screeningRoomRepository.existsById(roomId)) {
            throw new ResourceNotFoundException("Screening room not found with id: " + roomId);
        }
        return seatRepository.findDistinctSeatTypesByScreeningRoomId(roomId);
    }

    @Override
    @Transactional
    public void addSeatToRoom(Long roomId, String seatNumber, String seatType, String rowLabel, int position) {
        ScreeningRoom room = screeningRoomRepository.findById(roomId)
            .orElseThrow(() -> new ResourceNotFoundException("Screening room not found with id: " + roomId));
        
        // Check if seat number is already taken in this room
        boolean seatExists = seatRepository.existsByScreeningRoomIdAndSeatNumber(roomId, seatNumber);
        if (seatExists) {
            throw new InvalidOperationException("Seat number " + seatNumber + " already exists in this room");
        }
        
        // Create new seat
        Seat seat = new Seat();
        seat.setScreeningRoom(room);
        seat.setSeatNumber(seatNumber);
        seat.setSeatType(seatType != null ? seatType : "STANDARD");
        seat.setRowLabel(rowLabel != null ? rowLabel : String.valueOf(seatNumber.charAt(0)));
        seat.setPosition(position);
        seat.setStatus(SeatStatus.AVAILABLE);
        
        // Save the seat
        seatRepository.save(seat);
        
        // Update room capacity
        room.setCapacity(room.getCapacity() + 1);
        screeningRoomRepository.save(room);
        
        // Create showtime seats for all future showtimes in this room
        createShowtimeSeatsForNewSeat(seat);
    }

    @Override
    @Transactional
    public void removeSeatFromRoom(Long roomId, Long seatId) {
        Seat seat = seatRepository.findById(seatId)
            .orElseThrow(() -> new ResourceNotFoundException("Seat not found with id: " + seatId));
        
        if (!seat.getScreeningRoom().getId().equals(roomId)) {
            throw new InvalidOperationException("Seat does not belong to the specified room");
        }
        
        // Check if seat is booked in any showtime
        boolean isBooked = showtimeSeatRepository.existsBySeatIdAndStatusNot(seatId, SeatStatus.AVAILABLE);
        if (isBooked) {
            throw new InvalidOperationException("Cannot remove seat that is booked in a showtime");
        }
        
        // Remove showtime seats for this seat
        showtimeSeatRepository.deleteBySeatId(seatId);
        
        // Remove the seat
        seatRepository.delete(seat);
        
        // Update room capacity
        ScreeningRoom room = seat.getScreeningRoom();
        room.setCapacity(room.getCapacity() - 1);
        screeningRoomRepository.save(room);
    }

    @Override
    @Transactional
    public void updateSeatStatus(Long roomId, Long seatId, String status) {
        Seat seat = seatRepository.findById(seatId)
            .orElseThrow(() -> new ResourceNotFoundException("Seat not found with id: " + seatId));
        
        if (!seat.getScreeningRoom().getId().equals(roomId)) {
            throw new InvalidOperationException("Seat does not belong to the specified room");
        }
        
        // Validate status
        try {
            SeatStatus newStatus = SeatStatus.valueOf(status);
            
            // If marking seat as UNAVAILABLE, check if it's booked in any future showtime
            if (newStatus == SeatStatus.UNAVAILABLE) {
                boolean isBooked = showtimeSeatRepository.existsBySeatIdAndStatus(seatId, SeatStatus.BOOKED);
                if (isBooked) {
                    throw new InvalidOperationException("Cannot mark seat as UNAVAILABLE when it has active bookings");
                }
            }
            
            // Update status
            seat.setStatus(newStatus);
            seatRepository.save(seat);
            
            // Update status in all future showtime seats
            updateFutureShowtimeSeatStatus(seatId, newStatus);
            
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid seat status: " + status);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScreeningRoom> findRoomsByCapacity(int minCapacity, int maxCapacity) {
        if (minCapacity < 0 || maxCapacity < 0 || minCapacity > maxCapacity) {
            throw new IllegalArgumentException("Invalid capacity range");
        }
        return screeningRoomRepository.findByCapacityBetween(minCapacity, maxCapacity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScreeningRoom> findRoomsByType(String roomType) {
        if (roomType == null || roomType.trim().isEmpty()) {
            throw new IllegalArgumentException("Room type cannot be empty");
        }
        return screeningRoomRepository.findByRoomTypeIgnoreCase(roomType);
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
            showtimeSeat.setStatus(SeatStatus.AVAILABLE);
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
}
