package com.ecommerce.repository.hotel;

import com.ecommerce.model.hotel.HotelReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HotelReservationRepository extends JpaRepository<HotelReservation, Long> {
    List<HotelReservation> findByUserId(Long userId);
    List<HotelReservation> findByHotelId(Long hotelId);
    
    @Query("SELECT hr FROM HotelReservation hr WHERE " +
           "hr.hotel.id = :hotelId AND " +
           "((hr.checkInDate BETWEEN :startDate AND :endDate) OR " +
           "(hr.checkOutDate BETWEEN :startDate AND :endDate) OR " +
           "(hr.checkInDate <= :startDate AND hr.checkOutDate >= :endDate))")
    List<HotelReservation> findReservationsInDateRange(
            @Param("hotelId") Long hotelId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT hr FROM HotelReservation hr WHERE " +
           "hr.hotel.id = :hotelId AND " +
           "hr.status = 'CONFIRMED' AND " +
           "hr.checkInDate = :date")
    List<HotelReservation> findArrivalsForDate(
            @Param("hotelId") Long hotelId,
            @Param("date") LocalDate date
    );
    
    @Query("SELECT hr FROM HotelReservation hr WHERE " +
           "hr.hotel.id = :hotelId AND " +
           "hr.status = 'CONFIRMED' AND " +
           "hr.checkOutDate = :date")
    List<HotelReservation> findDeparturesForDate(
            @Param("hotelId") Long hotelId,
            @Param("date") LocalDate date
    );
    
    @Query("SELECT hr FROM HotelReservation hr WHERE " +
           "hr.hotel.id = :hotelId AND " +
           "hr.status = 'CONFIRMED' AND " +
           "hr.checkInDate <= :date AND " +
           "hr.checkOutDate >= :date")
    List<HotelReservation> findCurrentGuests(
            @Param("hotelId") Long hotelId,
            @Param("date") LocalDate date
    );
    
    @Query("SELECT COUNT(hr) > 0 FROM HotelReservation hr " +
           "JOIN hr.roomReservations rr " +
           "WHERE rr.room.id = :roomId AND " +
           "hr.status IN ('CONFIRMED', 'CHECKED_IN') AND " +
           "hr.checkInDate < :checkOutDate AND " +
           "hr.checkOutDate > :checkInDate")
    boolean isRoomBooked(
            @Param("roomId") Long roomId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate
    );
}
