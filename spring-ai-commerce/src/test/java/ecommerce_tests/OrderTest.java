package ecommerce_tests;

import com.ecommerce.controller.OrderController;
import com.ecommerce.service.OrderService;
import com.ecommerce.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class OrderTest {
    
    @Mock
    private OrderService orderService;
    
    @InjectMocks
    private OrderController orderController;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testCreateOrder() {
        Order order = new Order();
        order.setUserId("123");
        
        when(orderService.createOrder(order)).thenReturn(order);
        
        ResponseEntity<?> response = orderController.createOrder(order);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(order, response.getBody());
    }
    
    @Test
    void testGetOrder() {
        String orderId = "123";
        Order order = new Order();
        order.setId(orderId);
        
        when(orderService.getOrder(orderId)).thenReturn(order);
        
        ResponseEntity<?> response = orderController.getOrder(orderId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(order, response.getBody());
    }
    
    @Test
    void testUpdateOrder() {
        String orderId = "123";
        Order order = new Order();
        order.setId(orderId);
        order.setStatus("SHIPPED");
        
        when(orderService.updateOrder(orderId, order)).thenReturn(order);
        
        ResponseEntity<?> response = orderController.updateOrder(orderId, order);
        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(order, response.getBody());
    }
    
    @Test
    void testCancelOrder() {
        String orderId = "123";
        
        doNothing().when(orderService).cancelOrder(orderId);
        
        ResponseEntity<?> response = orderController.cancelOrder(orderId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetUserOrders() {
        String userId = "123";
        
        when(orderService.getUserOrders(userId)).thenReturn(new ArrayList<>());
        
        ResponseEntity<?> response = orderController.getUserOrders(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetOrderAnalytics() {
        String orderId = "123";
        
        when(orderService.getOrderAnalytics(orderId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = orderController.getOrderAnalytics(orderId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetOrderTracking() {
        String orderId = "123";
        
        when(orderService.getOrderTracking(orderId)).thenReturn(new HashMap<>());
        
        ResponseEntity<?> response = orderController.getOrderTracking(orderId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
}
