package com.ecommerce.service.hotel;

import com.ecommerce.model.hotel.RoomType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RoomTypeService {
    List<RoomType> findAllByHotelId(Long hotelId);
    Page<RoomType> findAllByHotelId(Long hotelId, Pageable pageable);
    List<RoomType> findAvailableRoomTypes(Long hotelId, LocalDate checkInDate, LocalDate checkOutDate, int guests);
    List<RoomType> findByAmenities(List<String> amenities);
    List<RoomType> findByMaxOccupancyGreaterThanEqual(int minOccupancy);
    Optional<RoomType> findById(Long id);
    RoomType save(RoomType roomType);
    RoomType update(RoomType roomType);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateRoomTypeStatus(Long id, boolean isActive);
    void updateRoomTypeImages(Long id, List<String> images);
    void updateRoomTypeAmenities(Long id, List<String> amenities);
    double calculateTotalPrice(Long roomTypeId, LocalDate checkInDate, LocalDate checkOutDate, int roomCount);
    int getAvailableRoomCount(Long roomTypeId, LocalDate checkInDate, LocalDate checkOutDate);
}
