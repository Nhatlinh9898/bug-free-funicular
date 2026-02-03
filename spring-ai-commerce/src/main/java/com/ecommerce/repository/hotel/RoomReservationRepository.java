package com.ecommerce.repository.hotel;

import com.ecommerce.model.hotel.RoomReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RoomReservationRepository extends JpaRepository<RoomReservation, Long> {
    List<RoomReservation> findByReservationId(Long reservationId);
    List<RoomReservation> findByRoomId(Long roomId);
    
    @Query("SELECT rr FROM RoomReservation rr WHERE " +
           "rr.room.roomType.hotel.id = :hotelId AND " +
           "((rr.checkInDate BETWEEN :startDate AND :endDate) OR " +
           "(rr.checkOutDate BETWEEN :startDate AND :endDate) OR " +
           "(rr.checkInDate <= :startDate AND rr.checkOutDate >= :endDate))")
    List<RoomReservation> findReservationsInDateRange(
            @Param("hotelId") Long hotelId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    
    @Query("SELECT rr FROM RoomReservation rr WHERE " +
           "rr.room.id = :roomId AND " +
           "rr.status = 'RESERVED' AND " +
           "rr.checkInDate <= :date AND " +
           "rr.checkOutDate > :date")
    List<RoomReservation> findActiveReservationsForRoom(
            @Param("roomId") Long roomId,
            @Param("date") LocalDate date
    );
    
    @Query("SELECT rr FROM RoomReservation rr WHERE " +
           "rr.reservation.id = :reservationId AND " +
           "rr.status = 'RESERVED'")
    List<RoomReservation> findActiveRoomReservations(@Param("reservationId") Long reservationId);
    
    @Query("SELECT COUNT(rr) FROM RoomReservation rr WHERE " +
           "rr.room.roomType.hotel.id = :hotelId AND " +
           "rr.status = 'CHECKED_IN' AND " +
           "rr.checkInDate <= :date AND " +
           "rr.checkOutDate > :date")
    int countCheckedInRooms(
            @Param("hotelId") Long hotelId,
            @Param("date") LocalDate date
    );
    
    @Query("SELECT rr FROM RoomReservation rr WHERE " +
           "rr.room.roomType.hotel.id = :hotelId AND " +
           "rr.status = 'RESERVED' AND " +
           "rr.checkInDate = :date")
    List<RoomReservation> findCheckInsForDate(
            @Param("hotelId") Long hotelId,
            @Param("date") LocalDate date
    );
    
    @Query("SELECT rr FROM RoomReservation rr WHERE " +
           "rr.room.roomType.hotel.id = :hotelId AND " +
           "rr.status = 'RESERVED' AND " +
           "rr.checkOutDate = :date")
    List<RoomReservation> findCheckOutsForDate(
            @Param("hotelId") Long hotelId,
            @Param("date") LocalDate date
    );
}
