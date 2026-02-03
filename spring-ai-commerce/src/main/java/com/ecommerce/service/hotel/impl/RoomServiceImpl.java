package com.ecommerce.service.hotel.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.hotel.Room;
import com.ecommerce.model.hotel.RoomType;
import com.ecommerce.repository.hotel.RoomRepository;
import com.ecommerce.repository.hotel.RoomTypeRepository;
import com.ecommerce.service.hotel.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;

    @Autowired
    public RoomServiceImpl(RoomRepository roomRepository, 
                          RoomTypeRepository roomTypeRepository) {
        this.roomRepository = roomRepository;
        this.roomTypeRepository = roomTypeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> findAllByHotelId(Long hotelId) {
        return roomRepository.findByHotelId(hotelId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> findAllByRoomTypeId(Long roomTypeId) {
        return roomRepository.findByRoomTypeId(roomTypeId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Room> findAllByHotelId(Long hotelId, Pageable pageable) {
        return roomRepository.findByHotelId(hotelId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> findAvailableRooms(Long hotelId, Long roomTypeId, 
                                       LocalDate checkInDate, LocalDate checkOutDate) {
        // Validate dates
        if (checkInDate == null || checkOutDate == null || checkInDate.isAfter(checkOutDate) || 
            checkInDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid date range");
        }
        
        if (roomTypeId != null) {
            // Find available rooms of specific type
            return roomRepository.findAvailableRoomsByType(roomTypeId, checkInDate, checkOutDate);
        } else if (hotelId != null) {
            // Find all available rooms in the hotel
            return roomRepository.findAvailableRoomsByHotel(hotelId, checkInDate, checkOutDate);
        } else {
            throw new IllegalArgumentException("Either hotelId or roomTypeId must be provided");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> findRoomsByFloor(Long hotelId, String floor) {
        return roomRepository.findByHotelIdAndFloor(hotelId, floor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> findRoomsByStatus(Long hotelId, Room.RoomStatus status) {
        if (hotelId != null) {
            return roomRepository.findByHotelIdAndStatus(hotelId, status);
        } else {
            return roomRepository.findByStatus(status);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Room> findByRoomNumber(Long hotelId, String roomNumber) {
        if (hotelId != null) {
            return roomRepository.findByHotelIdAndRoomNumber(hotelId, roomNumber);
        } else {
            return roomRepository.findByRoomNumber(roomNumber);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Room> findById(Long id) {
        return roomRepository.findById(id);
    }

    @Override
    @Transactional
    public Room save(Room room) {
        // Validate room type exists
        if (room.getRoomType() == null || room.getRoomType().getId() == null) {
            throw new IllegalArgumentException("Room must be associated with a room type");
        }
        
        RoomType roomType = roomTypeRepository.findById(room.getRoomType().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Room type not found with id: " + room.getRoomType().getId()));
        
        room.setRoomType(roomType);
        
        // Set default values if not provided
        if (room.getStatus() == null) {
            room.setStatus(Room.RoomStatus.AVAILABLE);
        }
        if (room.getIsSmoking() == null) {
            room.setIsSmoking(false);
        }
        if (room.getIsAccessible() == null) {
            room.setIsAccessible(false);
        }
        if (room.getLastCleanedAt() == null) {
            room.setLastCleanedAt(LocalDateTime.now());
        }
        if (room.getNextMaintenanceDate() == null) {
            // Set next maintenance to 6 months from now by default
            room.setNextMaintenanceDate(LocalDate.now().plusMonths(6));
        }
        
        return roomRepository.save(room);
    }

    @Override
    @Transactional
    public Room update(Room room) {
        if (room.getId() == null) {
            throw new IllegalArgumentException("Room ID must not be null for update");
        }
        
        // Check if room exists
        Room existingRoom = roomRepository.findById(room.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + room.getId()));
        
        // Update fields that are allowed to be modified
        if (room.getRoomNumber() != null) {
            existingRoom.setRoomNumber(room.getRoomNumber());
        }
        if (room.getFloor() != null) {
            existingRoom.setFloor(room.getFloor());
        }
        if (room.getStatus() != null) {
            existingRoom.setStatus(room.getStatus());
        }
        if (room.getIsSmoking() != null) {
            existingRoom.setIsSmoking(room.getIsSmoking());
        }
        if (room.getIsAccessible() != null) {
            existingRoom.setIsAccessible(room.getIsAccessible());
        }
        if (room.getFeatures() != null) {
            existingRoom.setFeatures(room.getFeatures());
        }
        if (room.getLastCleanedAt() != null) {
            existingRoom.setLastCleanedAt(room.getLastCleanedAt());
        }
        if (room.getNextMaintenanceDate() != null) {
            existingRoom.setNextMaintenanceDate(room.getNextMaintenanceDate());
        }
        if (room.getInMaintenance() != null) {
            existingRoom.setInMaintenance(room.getInMaintenance());
        }
        if (room.getMaintenanceNotes() != null) {
            existingRoom.setMaintenanceNotes(room.getMaintenanceNotes());
        }
        
        // Update room type if changed
        if (room.getRoomType() != null && room.getRoomType().getId() != null && 
            !room.getRoomType().getId().equals(existingRoom.getRoomType().getId())) {
            
            RoomType newRoomType = roomTypeRepository.findById(room.getRoomType().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Room type not found with id: " + room.getRoomType().getId()));
            
            existingRoom.setRoomType(newRoomType);
        }
        
        return roomRepository.save(existingRoom);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Room not found with id: " + id);
        }
        roomRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return roomRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateRoomStatus(Long id, Room.RoomStatus status) {
        Room room = roomRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        
        room.setStatus(status);
        
        // Additional logic based on status
        if (status == Room.RoomStatus.CLEANING_NEEDED) {
            room.setLastCleanedAt(LocalDateTime.now());
        } else if (status == Room.RoomStatus.MAINTENANCE) {
            room.setInMaintenance(true);
        } else if (status == Room.RoomStatus.AVAILABLE) {
            room.setInMaintenance(false);
        }
        
        roomRepository.save(room);
    }

    @Override
    @Transactional
    public void updateRoomMaintenance(Long id, boolean inMaintenance, String maintenanceNotes) {
        Room room = roomRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        
        room.setInMaintenance(inMaintenance);
        room.setMaintenanceNotes(maintenanceNotes);
        
        // Update status based on maintenance
        if (inMaintenance) {
            room.setStatus(Room.RoomStatus.MAINTENANCE);
        } else {
            room.setStatus(Room.RoomStatus.AVAILABLE);
            room.setNextMaintenanceDate(LocalDate.now().plusMonths(6)); // Schedule next maintenance
        }
        
        roomRepository.save(room);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isRoomAvailable(Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate == null || checkOutDate == null || checkInDate.isAfter(checkOutDate)) {
            throw new IllegalArgumentException("Invalid date range");
        }
        
        return !roomRepository.isRoomBooked(roomId, checkInDate, checkOutDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> findRoomsNeedingMaintenance() {
        return roomRepository.findRoomsNeedingMaintenance(LocalDate.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Room> findRoomsNeedingCleaning() {
        return roomRepository.findByStatus(Room.RoomStatus.CLEANING_NEEDED);
    }
}
