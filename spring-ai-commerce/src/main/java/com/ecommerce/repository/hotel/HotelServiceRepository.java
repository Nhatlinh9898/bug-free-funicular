package com.ecommerce.repository.hotel;

import com.ecommerce.model.hotel.HotelService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HotelServiceRepository extends JpaRepository<HotelService, Long> {
    List<HotelService> findByHotelId(Long hotelId);
    List<HotelService> findByReservationId(Long reservationId);
    List<HotelService> findByRoomReservationId(Long roomReservationId);
    
    @Query("SELECT hs FROM HotelService hs WHERE " +
           "hs.hotel.id = :hotelId AND " +
           "hs.requestedTime BETWEEN :startDate AND :endDate")
    List<HotelService> findByHotelAndDateRange(
            @Param("hotelId") Long hotelId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT hs FROM HotelService hs WHERE " +
           "hs.hotel.id = :hotelId AND " +
           "hs.status IN :statuses")
    List<HotelService> findByHotelAndStatusIn(
            @Param("hotelId") Long hotelId,
            @Param("statuses") List<HotelService.ServiceStatus> statuses
    );
    
    @Query("SELECT hs FROM HotelService hs WHERE " +
           "hs.hotel.id = :hotelId AND " +
           "hs.type = :serviceType AND " +
           "hs.status = 'REQUESTED'")
    List<HotelService> findRequestedServicesByType(
            @Param("hotelId") Long hotelId,
            @Param("serviceType") HotelService.ServiceType serviceType
    );
    
    @Query("SELECT hs FROM HotelService hs WHERE " +
           "hs.hotel.id = :hotelId AND " +
           "hs.roomReservation.room.roomNumber = :roomNumber AND " +
           "hs.status != 'COMPLETED'")
    List<HotelService> findActiveServicesForRoom(
            @Param("hotelId") Long hotelId,
            @Param("roomNumber") String roomNumber
    );
    
    @Query("SELECT hs FROM HotelService hs WHERE " +
           "hs.hotel.id = :hotelId AND " +
           "hs.requestedTime >= :startDate AND " +
           "hs.requestedTime < :endDate AND " +
           "hs.status = 'COMPLETED'")
    List<HotelService> findCompletedServicesForReport(
            @Param("hotelId") Long hotelId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
