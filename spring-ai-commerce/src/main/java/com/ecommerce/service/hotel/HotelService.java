package com.ecommerce.service.hotel;

import com.ecommerce.model.hotel.Hotel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface HotelService {
    List<Hotel> findAll();
    Page<Hotel> findAll(Pageable pageable);
    List<Hotel> findByCity(String city);
    List<Hotel> searchHotels(String query);
    List<Hotel> findHotelsWithAvailableRooms(String city, LocalDate checkInDate, LocalDate checkOutDate, int guests);
    List<Hotel> findByStarRatingGreaterThanEqual(Integer minRating);
    List<Hotel> findByAmenities(List<String> amenities);
    Optional<Hotel> findById(Long id);
    Hotel save(Hotel hotel);
    Hotel update(Hotel hotel);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateHotelStatus(Long id, boolean isActive);
    void addAmenity(Long hotelId, String amenity);
    void removeAmenity(Long hotelId, String amenity);
    List<String> getPopularAmenities();
    List<Hotel> findNearbyHotels(Double latitude, Double longitude, Double radiusInKm);
}
