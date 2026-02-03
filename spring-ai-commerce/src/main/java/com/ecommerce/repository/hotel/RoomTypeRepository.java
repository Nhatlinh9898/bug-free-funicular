package com.ecommerce.repository.hotel;

import com.ecommerce.model.hotel.Hotel;
import com.ecommerce.model.hotel.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {
    List<RoomType> findByHotelId(Long hotelId);
    
    @Query("SELECT rt FROM RoomType rt WHERE rt.hotel.id = :hotelId AND rt.availableRooms > 0")
    List<RoomType> findAvailableByHotelId(@Param("hotelId") Long hotelId);
    
    @Query("SELECT DISTINCT rt FROM RoomType rt " +
           "LEFT JOIN rt.rooms r " +
           "LEFT JOIN r.reservations rr ON " +
           "(rr.checkInDate < :checkOutDate AND rr.checkOutDate > :checkInDate) " +
           "WHERE rt.hotel.id = :hotelId AND " +
           "rt.maxOccupancy >= :guests AND " +
           "(r IS NULL OR rr IS NULL OR rr.status IN ('CANCELLED', 'CHECKED_OUT'))")
    List<RoomType> findAvailableRoomTypes(
            @Param("hotelId") Long hotelId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate,
            @Param("guests") int guests
    );
    
    @Query("SELECT COALESCE(SUM(rt.availableRooms), 0) FROM RoomType rt WHERE rt.hotel.id = :hotelId")
    int countTotalAvailableRooms(@Param("hotelId") Long hotelId);
    
    @Query("SELECT DISTINCT rt FROM RoomType rt " +
           "LEFT JOIN rt.rooms r " +
           "LEFT JOIN r.reservations rr ON " +
           "(rr.checkInDate < :checkOutDate AND rr.checkOutDate > :checkInDate) " +
           "WHERE rt.hotel.id = :hotelId AND " +
           "rt.maxOccupancy >= :guests AND " +
           "rt.basePricePerNight BETWEEN :minPrice AND :maxPrice AND " +
           "(:amenities IS NULL OR EXISTS (SELECT 1 FROM rt.amenities a WHERE a IN :amenities)) AND " +
           "(r IS NULL OR rr IS NULL OR rr.status IN ('CANCELLED', 'CHECKED_OUT'))")
    List<RoomType> searchAvailableRoomTypes(
            @Param("hotelId") Long hotelId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate,
            @Param("guests") int guests,
            @Param("minPrice") double minPrice,
            @Param("maxPrice") double maxPrice,
            @Param("amenities") List<String> amenities
    );
}
