package com.ecommerce.repository.hotel;

import com.ecommerce.model.hotel.RoomRate;
import com.ecommerce.model.hotel.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRateRepository extends JpaRepository<RoomRate, Long> {
    List<RoomRate> findByRoomTypeId(Long roomTypeId);
    
    @Query("SELECT rr FROM RoomRate rr WHERE " +
           "rr.roomType.hotel.id = :hotelId AND " +
           "rr.date BETWEEN :startDate AND :endDate")
    List<RoomRate> findByHotelAndDateRange(
            @Param("hotelId") Long hotelId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT rr FROM RoomRate rr WHERE " +
           "rr.roomType.id = :roomTypeId AND " +
           "rr.date BETWEEN :startDate AND :endDate")
    List<RoomRate> findByRoomTypeAndDateRange(
            @Param("roomTypeId") Long roomTypeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT rr FROM RoomRate rr WHERE " +
           "rr.roomType.id = :roomTypeId AND " +
           "rr.date = :date")
    Optional<RoomRate> findByRoomTypeAndDate(
            @Param("roomTypeId") Long roomTypeId,
            @Param("date") LocalDate date
    );
    
    @Query("SELECT COALESCE(MIN(rr.rate), 0.0) FROM RoomRate rr WHERE " +
           "rr.roomType.hotel.id = :hotelId AND " +
           "rr.date BETWEEN :startDate AND :endDate")
    Double findMinRateInDateRange(
            @Param("hotelId") Long hotelId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT COALESCE(MAX(rr.rate), 0.0) FROM RoomRate rr WHERE " +
           "rr.roomType.hotel.id = :hotelId AND " +
           "rr.date BETWEEN :startDate AND :endDate")
    Double findMaxRateInDateRange(
            @Param("hotelId") Long hotelId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT COALESCE(AVG(rr.rate), 0.0) FROM RoomRate rr WHERE " +
           "rr.roomType.hotel.id = :hotelId AND " +
           "rr.date BETWEEN :startDate AND :endDate")
    Double findAverageRateInDateRange(
            @Param("hotelId") Long hotelId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
