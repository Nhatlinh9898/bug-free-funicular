package com.ecommerce.repository.hotel;

import com.ecommerce.model.hotel.Room;
import com.ecommerce.model.hotel.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByRoomTypeId(Long roomTypeId);
    List<Room> findByRoomTypeHotelId(Long hotelId);
    
    @Query("SELECT r FROM Room r WHERE r.roomType.hotel.id = :hotelId AND r.status = 'AVAILABLE'")
    List<Room> findAvailableRoomsByHotelId(@Param("hotelId") Long hotelId);
    
    @Query("SELECT r FROM Room r WHERE " +
           "r.roomType.id = :roomTypeId AND " +
           "r.status = 'AVAILABLE' AND " +
           "NOT EXISTS (" +
           "   SELECT 1 FROM RoomReservation rr WHERE " +
           "   rr.room = r AND " +
           "   rr.status IN ('RESERVED', 'CHECKED_IN') AND " +
           "   rr.checkInDate < :checkOutDate AND " +
           "   rr.checkOutDate > :checkInDate" +
           ")")
    List<Room> findAvailableRoomsForTypeAndDates(
            @Param("roomTypeId") Long roomTypeId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate
    );
    
    @Query("SELECT r FROM Room r WHERE " +
           "r.roomType.hotel.id = :hotelId AND " +
           "r.status = 'AVAILABLE' AND " +
           "r.roomType.maxOccupancy >= :guests AND " +
           "NOT EXISTS (" +
           "   SELECT 1 FROM RoomReservation rr WHERE " +
           "   rr.room = r AND " +
           "   rr.status IN ('RESERVED', 'CHECKED_IN') AND " +
           "   rr.checkInDate < :checkOutDate AND " +
           "   rr.checkOutDate > :checkInDate" +
           ")")
    List<Room> findAvailableRooms(
            @Param("hotelId") Long hotelId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate,
            @Param("guests") int guests
    );
    
    @Query("SELECT r FROM Room r WHERE " +
           "r.roomType.hotel.id = :hotelId AND " +
           "r.roomType.id = :roomTypeId AND " +
           "r.status = 'AVAILABLE' AND " +
           "NOT EXISTS (" +
           "   SELECT 1 FROM RoomReservation rr WHERE " +
           "   rr.room = r AND " +
           "   rr.status IN ('RESERVED', 'CHECKED_IN') AND " +
           "   rr.checkInDate < :checkOutDate AND " +
           "   rr.checkOutDate > :checkInDate" +
           ") " +
           "ORDER BY r.roomNumber")
    List<Room> findAvailableRoomsForType(
            @Param("hotelId") Long hotelId,
            @Param("roomTypeId") Long roomTypeId,
            @Param("checkInDate") LocalDate checkInDate,
            @Param("checkOutDate") LocalDate checkOutDate
    );
}
