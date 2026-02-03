package com.ecommerce.repository.restaurant;

import com.ecommerce.model.restaurant.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);
    List<Order> findByRestaurantId(Long restaurantId);
    List<Order> findByRestaurantIdAndStatusIn(Long restaurantId, List<Order.OrderStatus> statuses);
    
    @Query("SELECT o FROM Order o WHERE o.restaurant.id = :restaurantId AND o.orderTime BETWEEN :startDate AND :endDate")
    List<Order> findByRestaurantAndDateRange(
            @Param("restaurantId") Long restaurantId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT o FROM Order o WHERE o.user.id = :userId AND o.orderTime BETWEEN :startDate AND :endDate")
    List<Order> findByUserAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT o FROM Order o WHERE o.restaurant.id = :restaurantId AND o.status = :status")
    Page<Order> findByRestaurantAndStatus(
            @Param("restaurantId") Long restaurantId,
            @Param("status") Order.OrderStatus status,
            Pageable pageable
    );
    
    @Query("SELECT o FROM Order o WHERE o.restaurant.id = :restaurantId AND " +
           "o.orderTime >= :startDate AND o.orderTime < :endDate")
    List<Order> findDailySalesReport(
            @Param("restaurantId") Long restaurantId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT o FROM Order o WHERE o.restaurant.id = :restaurantId AND " +
           "o.orderTime >= :startDate AND o.orderTime < :endDate AND " +
           "o.status = 'COMPLETED'")
    List<Order> findCompletedOrdersForReport(
            @Param("restaurantId") Long restaurantId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
