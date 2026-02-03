package com.ecommerce.repository.restaurant;

import com.ecommerce.model.restaurant.Restaurant;
import com.ecommerce.model.restaurant.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TableRepository extends JpaRepository<Table, Long> {
    List<Table> findByRestaurantId(Long restaurantId);
    List<Table> findByRestaurantIdAndStatus(Long restaurantId, Table.TableStatus status);
    
    @Query("SELECT t FROM Table t WHERE t.restaurant.id = :restaurantId AND t.capacity >= :minCapacity")
    List<Table> findByRestaurantIdAndMinCapacity(
            @Param("restaurantId") Long restaurantId,
            @Param("minCapacity") int minCapacity
    );
    
    @Query("SELECT t FROM Table t WHERE t.restaurant.id = :restaurantId AND " +
           "t.status = 'AVAILABLE' AND " +
           "t.capacity >= :partySize AND " +
           "t.id NOT IN (" +
           "   SELECT r.table.id FROM Reservation r WHERE " +
           "   r.reservationTime BETWEEN :startTime AND :endTime AND " +
           "   r.status IN ('PENDING', 'CONFIRMED') " +
           ")")
    List<Table> findAvailableTablesForReservation(
            @Param("restaurantId") Long restaurantId,
            @Param("partySize") int partySize,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
