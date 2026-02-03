package com.ecommerce.service.movietheater;

import com.ecommerce.model.movietheater.ScreeningRoom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ScreeningRoomService {
    List<ScreeningRoom> findAll();
    Page<ScreeningRoom> findAll(Pageable pageable);
    List<ScreeningRoom> findByTheaterId(Long theaterId);
    Optional<ScreeningRoom> findById(Long id);
    ScreeningRoom save(ScreeningRoom screeningRoom);
    ScreeningRoom update(ScreeningRoom screeningRoom);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateRoomStatus(Long id, boolean isActive);
    int getTotalSeats(Long roomId);
    int getAvailableSeats(Long roomId);
    List<String> getAvailableSeatTypes(Long roomId);
    void addSeatToRoom(Long roomId, String seatNumber, String seatType, String rowLabel, int position);
    void removeSeatFromRoom(Long roomId, Long seatId);
    void updateSeatStatus(Long roomId, Long seatId, String status);
    List<ScreeningRoom> findRoomsByCapacity(int minCapacity, int maxCapacity);
    List<ScreeningRoom> findRoomsByType(String roomType);
}
