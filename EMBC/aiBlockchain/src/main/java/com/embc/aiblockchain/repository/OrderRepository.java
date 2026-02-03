package com.embc.aiblockchain.repository;

import com.embc.aiblockchain.model.Order;
import com.embc.aiblockchain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Find orders by user ID with pagination
     */
    Page<Order> findByUserId(Long userId, Pageable pageable);
    
    /**
     * Find orders by status with pagination
     */
    Page<Order> findByStatus(Order.OrderStatus status, Pageable pageable);
    
    /**
     * Find orders by payment status with pagination
     */
    Page<Order> findByPaymentStatus(Order.PaymentStatus paymentStatus, Pageable pageable);
    
    /**
     * Find orders by user ID and status with pagination
     */
    Page<Order> findByUserIdAndStatus(Long userId, Order.OrderStatus status, Pageable pageable);
    
    /**
     * Find orders by user ID and payment status with pagination
     */
    Page<Order> findByUserIdAndPaymentStatus(Long userId, Order.PaymentStatus paymentStatus, Pageable pageable);
    
    /**
     * Find orders by date range with pagination
     */
    Page<Order> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * Find orders by user ID and date range with pagination
     */
    Page<Order> findByUserIdAndCreatedAtBetween(Long userId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    /**
     * Find an order by order number
     */
    Optional<Order> findByOrderNumber(String orderNumber);
    
    /**
     * Find an order by ID and user ID
     */
    Optional<Order> findByIdAndUserId(Long id, Long userId);
    
    /**
     * Check if an order exists with the given order number
     */
    boolean existsByOrderNumber(String orderNumber);
    
    /**
     * Count orders by status
     */
    long countByStatus(Order.OrderStatus status);
    
    /**
     * Count orders by payment status
     */
    long countByPaymentStatus(Order.PaymentStatus paymentStatus);
    
    /**
     * Get total sales amount
     */
    @Query("SELECT COALESCE(SUM(o.total), 0) FROM Order o WHERE o.paymentStatus = 'PAID'")
    BigDecimal getTotalSales();
    
    /**
     * Get monthly sales data
     */
    @Query("SELECT YEAR(o.createdAt) as year, MONTH(o.createdAt) as month, COUNT(o) as count, SUM(o.total) as total " +
           "FROM Order o WHERE o.paymentStatus = 'PAID' AND o.createdAt >= :startDate AND o.createdAt < :endDate " +
           "GROUP BY YEAR(o.createdAt), MONTH(o.createdAt) " +
           "ORDER BY year, month")
    List<Object[]> getMonthlySales(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * Find all orders with items and products (for admin)
     */
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.items oi " +
           "LEFT JOIN FETCH oi.product " +
           "WHERE o.id = :orderId")
    Optional<Order> findByIdWithItemsAndProducts(@Param("orderId") Long orderId);
    
    /**
     * Find user's order with items and products
     */
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.items oi " +
           "LEFT JOIN FETCH oi.product " +
           "WHERE o.id = :orderId AND o.user.id = :userId")
    Optional<Order> findByIdAndUserIdWithItemsAndProducts(
        @Param("orderId") Long orderId, 
        @Param("userId") Long userId);
    
    /**
     * Find orders that need status updates (e.g., for processing, shipping, etc.)
     */
    List<Order> findByStatusAndUpdatedAtBefore(
        Order.OrderStatus status, 
        LocalDateTime updatedBefore);
}
