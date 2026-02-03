package com.ecommerce.service.hotel;

import com.ecommerce.model.hotel.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RoomService {
    List<Room> findAllByHotelId(Long hotelId);
    List<Room> findAllByRoomTypeId(Long roomTypeId);
    Page<Room> findAllByHotelId(Long hotelId, Pageable pageable);
    List<Room> findAvailableRooms(Long hotelId, Long roomTypeId, LocalDate checkInDate, LocalDate checkOutDate);
    List<Room> findRoomsByFloor(Long hotelId, String floor);
    List<Room> findRoomsByStatus(Long hotelId, Room.RoomStatus status);
    Optional<Room> findByRoomNumber(Long hotelId, String roomNumber);
    Optional<Room> findById(Long id);
    Room save(Room room);
    Room update(Room room);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateRoomStatus(Long id, Room.RoomStatus status);
    void updateRoomMaintenance(Long id, boolean inMaintenance, String maintenanceNotes);
    boolean isRoomAvailable(Long roomId, LocalDate checkInDate, LocalDate checkOutDate);
    List<Room> findRoomsNeedingMaintenance();
    List<Room> findRoomsNeedingCleaning();
}
