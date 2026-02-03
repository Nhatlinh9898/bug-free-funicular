package com.ecommerce.service.hotel.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.hotel.Hotel;
import com.ecommerce.repository.hotel.HotelRepository;
import com.ecommerce.service.hotel.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;

    @Autowired
    public HotelServiceImpl(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hotel> findAll() {
        return hotelRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Hotel> findAll(Pageable pageable) {
        return hotelRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hotel> findByCity(String city) {
        return hotelRepository.findByCityIgnoreCase(city);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hotel> searchHotels(String query) {
        return hotelRepository.searchByNameOrDescription(query);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hotel> findHotelsWithAvailableRooms(String city, LocalDate checkInDate, 
                                                  LocalDate checkOutDate, int guests) {
        // First find hotels in the city
        List<Hotel> hotels = city != null ? 
            hotelRepository.findByCityIgnoreCase(city) : 
            hotelRepository.findAll();
            
        // Filter hotels with available rooms for the given dates and guest count
        return hotels.stream()
            .filter(hotel -> hotelRepository.hasAvailableRooms(
                hotel.getId(), 
                checkInDate, 
                checkOutDate, 
                guests
            ))
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hotel> findByStarRatingGreaterThanEqual(Integer minRating) {
        return hotelRepository.findByStarRatingGreaterThanEqual(minRating);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hotel> findByAmenities(List<String> amenities) {
        if (amenities == null || amenities.isEmpty()) {
            return new ArrayList<>();
        }
        return hotelRepository.findByAmenities(amenities, (long) amenities.size());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Hotel> findById(Long id) {
        return hotelRepository.findById(id);
    }

    @Override
    @Transactional
    public Hotel save(Hotel hotel) {
        // Set creation timestamp
        if (hotel.getCreatedAt() == null) {
            hotel.setCreatedAt(LocalDate.now());
        }
        // Set default active status if not set
        if (hotel.getIsActive() == null) {
            hotel.setIsActive(true);
        }
        return hotelRepository.save(hotel);
    }

    @Override
    @Transactional
    public Hotel update(Hotel hotel) {
        if (hotel.getId() == null) {
            throw new IllegalArgumentException("Hotel ID must not be null for update");
        }
        
        // Check if hotel exists
        Hotel existingHotel = hotelRepository.findById(hotel.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + hotel.getId()));
        
        // Update fields that are allowed to be modified
        if (hotel.getName() != null) {
            existingHotel.setName(hotel.getName());
        }
        if (hotel.getDescription() != null) {
            existingHotel.setDescription(hotel.getDescription());
        }
        if (hotel.getAddress() != null) {
            existingHotel.setAddress(hotel.getAddress());
        }
        if (hotel.getCity() != null) {
            existingHotel.setCity(hotel.getCity());
        }
        if (hotel.getCountry() != null) {
            existingHotel.setCountry(hotel.getCountry());
        }
        if (hotel.getPostalCode() != null) {
            existingHotel.setPostalCode(hotel.getPostalCode());
        }
        if (hotel.getPhoneNumber() != null) {
            existingHotel.setPhoneNumber(hotel.getPhoneNumber());
        }
        if (hotel.getEmail() != null) {
            existingHotel.setEmail(hotel.getEmail());
        }
        if (hotel.getWebsite() != null) {
            existingHotel.setWebsite(hotel.getWebsite());
        }
        if (hotel.getStarRating() != null) {
            existingHotel.setStarRating(hotel.getStarRating());
        }
        if (hotel.getCheckInTime() != null) {
            existingHotel.setCheckInTime(hotel.getCheckInTime());
        }
        if (hotel.getCheckOutTime() != null) {
            existingHotel.setCheckOutTime(hotel.getCheckOutTime());
        }
        if (hotel.getPolicies() != null) {
            existingHotel.setPolicies(hotel.getPolicies());
        }
        if (hotel.getImages() != null) {
            existingHotel.setImages(hotel.getImages());
        }
        if (hotel.getLatitude() != null) {
            existingHotel.setLatitude(hotel.getLatitude());
        }
        if (hotel.getLongitude() != null) {
            existingHotel.setLongitude(hotel.getLongitude());
        }
        
        // Update timestamp
        existingHotel.setUpdatedAt(LocalDate.now());
        
        return hotelRepository.save(existingHotel);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!hotelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Hotel not found with id: " + id);
        }
        hotelRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return hotelRepository.existsById(id);
    }

    @Override
    @Transactional
    public void updateHotelStatus(Long id, boolean isActive) {
        Hotel hotel = hotelRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));
        hotel.setIsActive(isActive);
        hotelRepository.save(hotel);
    }

    @Override
    @Transactional
    public void addAmenity(Long hotelId, String amenity) {
        if (amenity == null || amenity.trim().isEmpty()) {
            throw new IllegalArgumentException("Amenity cannot be null or empty");
        }
        
        Hotel hotel = hotelRepository.findById(hotelId)
            .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + hotelId));
        
        Set<String> amenities = hotel.getAmenities();
        if (amenities == null) {
            amenities = new HashSet<>();
            hotel.setAmenities(amenities);
        }
        
        amenities.add(amenity.trim());
        hotelRepository.save(hotel);
    }

    @Override
    @Transactional
    public void removeAmenity(Long hotelId, String amenity) {
        if (amenity == null || amenity.trim().isEmpty()) {
            throw new IllegalArgumentException("Amenity cannot be null or empty");
        }
        
        Hotel hotel = hotelRepository.findById(hotelId)
            .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + hotelId));
        
        Set<String> amenities = hotel.getAmenities();
        if (amenities != null) {
            amenities.removeIf(a -> a.equalsIgnoreCase(amenity.trim()));
            hotelRepository.save(hotel);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getPopularAmenities() {
        return hotelRepository.findPopularAmenities();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hotel> findNearbyHotels(Double latitude, Double longitude, Double radiusInKm) {
        if (latitude == null || longitude == null || radiusInKm == null || radiusInKm <= 0) {
            throw new IllegalArgumentException("Invalid parameters for nearby search");
        }
        
        // Convert km to degrees (approximate)
        double latDelta = radiusInKm / 111.0;
        double lonDelta = radiusInKm / (111.0 * Math.cos(Math.toRadians(latitude)));
        
        double minLat = latitude - latDelta;
        double maxLat = latitude + latDelta;
        double minLon = longitude - lonDelta;
        double maxLon = longitude + lonDelta;
        
        return hotelRepository.findByLocationWithinBounds(minLat, maxLat, minLon, maxLon, latitude, longitude);
    }
}
