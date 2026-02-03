package com.ecommerce.service.hotel.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.hotel.Hotel;
import com.ecommerce.model.hotel.RoomType;
import com.ecommerce.repository.hotel.HotelRepository;
import com.ecommerce.repository.hotel.RoomTypeRepository;
import com.ecommerce.service.hotel.RoomTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@Transactional
public class RoomTypeServiceImpl implements RoomTypeService {

    private final RoomTypeRepository roomTypeRepository;
    private final HotelRepository hotelRepository;

    @Autowired
    public RoomTypeServiceImpl(RoomTypeRepository roomTypeRepository, 
                              HotelRepository hotelRepository) {
        this.roomTypeRepository = roomTypeRepository;
        this.hotelRepository = hotelRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomType> findAllByHotelId(Long hotelId) {
        return roomTypeRepository.findByHotelId(hotelId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RoomType> findAllByHotelId(Long hotelId, Pageable pageable) {
        return roomTypeRepository.findByHotelId(hotelId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomType> findAvailableRoomTypes(Long hotelId, LocalDate checkInDate, 
                                                LocalDate checkOutDate, int guests) {
        // Validate dates
        if (checkInDate == null || checkOutDate == null || checkInDate.isAfter(checkOutDate) || 
            checkInDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid date range");
        }
        
        // Get all room types for the hotel that can accommodate the number of guests
        List<RoomType> roomTypes = roomTypeRepository.findByHotelIdAndMaxOccupancyGreaterThanEqual(hotelId, guests);
        
        // Filter room types with available rooms
        return roomTypes.stream()
            .filter(roomType -> {
                int availableRooms = roomTypeRepository.countAvailableRooms(
                    roomType.getId(), checkInDate, checkOutDate);
                return availableRooms > 0;
            })
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomType> findByAmenities(List<String> amenities) {
        if (amenities == null || amenities.isEmpty()) {
            return new ArrayList<>();
        }
        return roomTypeRepository.findByAmenities(amenities, (long) amenities.size());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomType> findByMaxOccupancyGreaterThanEqual(int minOccupancy) {
        return roomTypeRepository.findByMaxOccupancyGreaterThanEqual(minOccupancy);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RoomType> findById(Long id) {
        return roomTypeRepository.findById(id);
    }

    @Override
    @Transactional
    public RoomType save(RoomType roomType) {
        // Validate hotel exists
        if (roomType.getHotel() == null || roomType.getHotel().getId() == null) {
            throw new IllegalArgumentException("Room type must be associated with a hotel");
        }
        
        Hotel hotel = hotelRepository.findById(roomType.getHotel().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + roomType.getHotel().getId()));
        
        roomType.setHotel(hotel);
        
        // Set default values if not provided
        if (roomType.getBasePrice() == null) {
            roomType.setBasePrice(0.0);
        }
        if (roomType.getMaxOccupancy() == null) {
            roomType.setMaxOccupancy(2); // Default to 2 people
        }
        if (roomType.getIsActive() == null) {
            roomType.setIsActive(true);
        }
        
        return roomTypeRepository.save(roomType);
    }

    @Override
    @Transactional
    public RoomType update(RoomType roomType) {
        if (roomType.getId() == null) {
            throw new IllegalArgumentException("Room type ID must not be null for update");
        }
        
        // Check if room type exists
        RoomType existingRoomType = roomTypeRepository.findById(roomType.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Room type not found with id: " + roomType.getId()));
        
        // Update fields that are allowed to be modified
        if (roomType.getName() != null) {
            existingRoomType.setName(roomType.getName());
        }
        if (roomType.getDescription() != null) {
            existingRoomType.setDescription(roomType.getDescription());
        }
        if (roomType.getBasePrice() != null) {
            existingRoomType.setBasePrice(roomType.getBasePrice());
        }
        if (roomType.getMaxOccupancy() != null) {
            existingRoomType.setMaxOccupancy(roomType.getMaxOccupancy());
        }
        if (roomType.getSize() != null) {
            existingRoomType.setSize(roomType.getSize());
        }
        if (roomType.getBedType() != null) {
            existingRoomType.setBedType(roomType.getBedType());
        }
        if (roomType.getViewType() != null) {
            existingRoomType.setViewType(roomType.getViewType());
        }
        if (roomType.getIsSmoking() != null) {
            existingRoomType.setIsSmoking(roomType.getIsSmoking());
        }
        if (roomType.getIsActive() != null) {
            existingRoomType.setIsActive(roomType.getIsActive());
        }
        
        return roomTypeRepository.save(existingRoomType);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!roomTypeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Room type not found with id: " + id);
        }
        roomTypeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return roomTypeRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateRoomTypeStatus(Long id, boolean isActive) {
        RoomType roomType = roomTypeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Room type not found with id: " + id));
        roomType.setIsActive(isActive);
        roomTypeRepository.save(roomType);
    }

    @Override
    @Transactional
    public void updateRoomTypeImages(Long id, List<String> images) {
        if (images == null) {
            throw new IllegalArgumentException("Images list cannot be null");
        }
        
        RoomType roomType = roomTypeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Room type not found with id: " + id));
        
        roomType.setImages(new ArrayList<>(images));
        roomTypeRepository.save(roomType);
    }

    @Override
    @Transactional
    public void updateRoomTypeAmenities(Long id, List<String> amenities) {
        if (amenities == null) {
            throw new IllegalArgumentException("Amenities list cannot be null");
        }
        
        RoomType roomType = roomTypeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Room type not found with id: " + id));
        
        roomType.setAmenities(new ArrayList<>(amenities));
        roomTypeRepository.save(roomType);
    }

    @Override
    @Transactional(readOnly = true)
    public double calculateTotalPrice(Long roomTypeId, LocalDate checkInDate, 
                                    LocalDate checkOutDate, int roomCount) {
        // Validate dates
        if (checkInDate == null || checkOutDate == null || checkInDate.isAfter(checkOutDate) || 
            checkInDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Invalid date range");
        }
        
        if (roomCount <= 0) {
            throw new IllegalArgumentException("Room count must be greater than zero");
        }
        
        RoomType roomType = roomTypeRepository.findById(roomTypeId)
            .orElseThrow(() -> new ResourceNotFoundException("Room type not found with id: " + roomTypeId));
        
        // Calculate number of nights
        long numberOfNights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        
        // Get base price per night
        double basePrice = roomType.getBasePrice();
        
        // Calculate total price (simple calculation, can be enhanced with seasonal rates, etc.)
        return basePrice * numberOfNights * roomCount;
    }

    @Override
    @Transactional(readOnly = true)
    public int getAvailableRoomCount(Long roomTypeId, LocalDate checkInDate, LocalDate checkOutDate) {
        // Validate dates
        if (checkInDate == null || checkOutDate == null || checkInDate.isAfter(checkOutDate)) {
            throw new IllegalArgumentException("Invalid date range");
        }
        
        // Get total rooms of this type
        RoomType roomType = roomTypeRepository.findById(roomTypeId)
            .orElseThrow(() -> new ResourceNotFoundException("Room type not found with id: " + roomTypeId));
        
        int totalRooms = roomType.getRooms().size();
        
        // Get number of booked rooms for the date range
        int bookedRooms = roomTypeRepository.countBookedRooms(roomTypeId, checkInDate, checkOutDate);
        
        // Return available rooms (total - booked)
        return Math.max(0, totalRooms - bookedRooms);
    }
}
