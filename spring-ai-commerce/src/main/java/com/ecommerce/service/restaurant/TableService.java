package com.ecommerce.service.restaurant;

import com.ecommerce.model.restaurant.Table;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TableService {
    List<Table> findAllByRestaurantId(Long restaurantId);
    Page<Table> findAllByRestaurantId(Long restaurantId, Pageable pageable);
    List<Table> findAvailableTables(Long restaurantId, LocalDateTime startTime, LocalDateTime endTime, int partySize);
    List<Table> findByRestaurantIdAndCapacityGreaterThanEqual(Long restaurantId, int minCapacity);
    Optional<Table> findById(Long id);
    Table save(Table table);
    Table update(Table table);
    void deleteById(Long id);
    boolean existsById(Long id);
    void updateTableStatus(Long id, Table.TableStatus status);
    boolean isTableAvailable(Long tableId, LocalDateTime startTime, LocalDateTime endTime);
}
