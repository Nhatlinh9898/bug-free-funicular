package com.embc.aiblockchain.repository;

import com.embc.aiblockchain.model.Order;
import com.embc.aiblockchain.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    /**
     * Find all order items for a specific order
     */
    List<OrderItem> findByOrder(Order order);
    
    /**
     * Find all order items for a specific order ID
     */
    List<OrderItem> findByOrderId(Long orderId);
    
    /**
     * Find all order items for a specific product
     */
    List<OrderItem> findByProductId(Long productId);
    
    /**
     * Count how many times a product has been ordered
     */
    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.product.id = :productId")
    int countOrderedQuantityByProductId(@Param("productId") Long productId);
    
    /**
     * Find top selling products
     */
    @Query("SELECT oi.product.id, SUM(oi.quantity) as totalQuantity " +
           "FROM OrderItem oi " +
           "GROUP BY oi.product.id " +
           "ORDER BY totalQuantity DESC")
    List<Object[]> findTopSellingProducts(org.springframework.data.domain.Pageable pageable);
    
    /**
     * Get sales statistics by product
     */
    @Query("SELECT oi.product.id, SUM(oi.quantity) as totalQuantity, SUM(oi.totalPrice) as totalRevenue " +
           "FROM OrderItem oi " +
           "WHERE oi.order.paymentStatus = 'PAID' " +
           "GROUP BY oi.product.id")
    List<Object[]> getSalesStatisticsByProduct();
    
    /**
     * Find order items by order IDs (for batch processing)
     */
    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id IN :orderIds")
    List<OrderItem> findByOrderIds(@Param("orderIds") List<Long> orderIds);
    
    /**
     * Check if a product has been ordered
     */
    boolean existsByProductId(Long productId);
    
    /**
     * Find order items with product details for a specific order
     */
    @Query("SELECT oi FROM OrderItem oi LEFT JOIN FETCH oi.product WHERE oi.order.id = :orderId")
    List<OrderItem> findByOrderIdWithProduct(@Param("orderId") Long orderId);
}
