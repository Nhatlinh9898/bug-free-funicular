package com.ecommerce.repository.restaurant;

import com.ecommerce.model.restaurant.MenuItem;
import com.ecommerce.model.restaurant.Order;
import com.ecommerce.model.restaurant.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);
    List<OrderItem> findByMenuItemId(Long menuItemId);
    
    @Query("SELECT oi FROM OrderItem oi JOIN oi.order o WHERE o.restaurant.id = :restaurantId")
    List<OrderItem> findByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    @Query("SELECT oi FROM OrderItem oi JOIN oi.order o WHERE " +
           "o.restaurant.id = :restaurantId AND o.orderTime BETWEEN :startDate AND :endDate")
    List<OrderItem> findByRestaurantAndDateRange(
            @Param("restaurantId") Long restaurantId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT oi.menuItem, SUM(oi.quantity) as totalQuantity, SUM(oi.totalPrice) as totalRevenue " +
           "FROM OrderItem oi JOIN oi.order o " +
           "WHERE o.restaurant.id = :restaurantId AND o.status = 'COMPLETED' " +
           "GROUP BY oi.menuItem " +
           "ORDER BY totalQuantity DESC")
    List<Object[]> findTopSellingItems(@Param("restaurantId") Long restaurantId);
    
    @Query("SELECT oi FROM OrderItem oi JOIN oi.order o WHERE " +
           "o.restaurant.id = :restaurantId AND oi.status = :status")
    List<OrderItem> findByRestaurantAndStatus(
            @Param("restaurantId") Long restaurantId,
            @Param("status") OrderItem.OrderItemStatus status
    );
    
    @Query("SELECT oi FROM OrderItem oi JOIN oi.order o WHERE " +
           "o.restaurant.id = :restaurantId AND " +
           "o.orderTime >= :startDate AND o.orderTime < :endDate AND " +
           "o.status = 'COMPLETED'")
    List<OrderItem> findCompletedOrderItemsForReport(
            @Param("restaurantId") Long restaurantId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
