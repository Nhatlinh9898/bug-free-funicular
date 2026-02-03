package com.ecommerce.integration;

import com.ecommerce.EcommerceApplication;
import com.ecommerce.dto.OrderDTO;
import com.ecommerce.model.Order;
import com.ecommerce.model.User;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = EcommerceApplication.class)
class OrderIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void testCreateOrder() throws Exception {
        // Create test user
        User testUser = new User();
        testUser.setId("test-user");
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");

        // Create test order
        Order order = new Order();
        order.setUserId("test-user");
        order.setShippingAddress("123 Test Street");
        order.setBillingAddress("123 Test Street");
        
        Map<String, Integer> items = new HashMap<>();
        items.put("product-1", 2);
        order.setItems(items);
        
        Map<String, Double> prices = new HashMap<>();
        prices.put("product-1", 100.0);
        order.setPrices(prices);
        
        Map<String, Integer> quantities = new HashMap<>();
        quantities.put("product-1", 2);
        order.setQuantities(quantities);
        
        order.setSubtotal(200.0);
        order.setTax(20.0);
        order.setShipping(10.0);
        order.setTotal(230.0);
        order.setPaymentMethod("CREDIT_CARD");
        order.setOrderStatus("PENDING");

        // Convert to DTO
        ObjectMapper mapper = new ObjectMapper();
        String orderJson = mapper.writeValueAsString(order);

        // Test create order
        MvcResult result = mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(orderJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("id").exists())
                .andExpect(jsonPath("userId").value("test-user"))
                .andExpect(jsonPath("total").value(230.0))
                .andReturn();

        // Verify order was created
        String orderId = mapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
        Order createdOrder = orderRepository.findById(orderId).orElse(null);
        assertNotNull(createdOrder);
        assertEquals("test-user", createdOrder.getUserId());
        assertEquals(230.0, createdOrder.getTotal(), 0.01);
    }

    @Test
    void testGetOrderById() throws Exception {
        // Create test order
        Order order = new Order();
        order.setUserId("test-user");
        order.setTotal(100.0);
        Order savedOrder = orderRepository.save(order);

        // Test get order
        mockMvc.perform(get("/api/orders/" + savedOrder.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("id").value(savedOrder.getId()))
                .andExpect(jsonPath("userId").value("test-user"))
                .andExpect(jsonPath("total").value(100.0));
    }

    @Test
    void testUpdateOrderStatus() throws Exception {
        // Create test order
        Order order = new Order();
        order.setUserId("test-user");
        order.setOrderStatus("PENDING");
        Order savedOrder = orderRepository.save(order);

        // Update order status
        String updateJson = "{\"orderStatus\": \"SHIPPED\"}");
        mockMvc.perform(patch("/api/orders/" + savedOrder.getId() + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateJson))
                .andExpect(status().isOk());

        // Verify status was updated
        Order updatedOrder = orderRepository.findById(savedOrder.getId()).orElse(null);
        assertNotNull(updatedOrder);
        assertEquals("SHIPPED", updatedOrder.getOrderStatus());
    }

    @Test
    void testCancelOrder() throws Exception {
        // Create test order
        Order order = new Order();
        order.setUserId("test-user");
        order.setOrderStatus("PENDING");
        Order savedOrder = orderRepository.save(order);

        // Cancel order
        mockMvc.perform(delete("/api/orders/" + savedOrder.getId()))
                .andExpect(status().isOk());

        // Verify order status
        Order cancelledOrder = orderRepository.findById(savedOrder.getId()).orElse(null);
        assertNotNull(cancelledOrder);
        assertEquals("CANCELLED", cancelledOrder.getOrderStatus());
    }

    @Test
    void testGetUserOrders() throws Exception {
        // Create test orders
        Order order1 = new Order();
        order1.setUserId("test-user");
        order1.setTotal(100.0);
        
        Order order2 = new Order();
        order2.setUserId("test-user");
        order2.setTotal(200.0);
        
        orderRepository.saveAll(List.of(order1, order2));

        // Test get user orders
        mockMvc.perform(get("/api/orders/user/test-user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(2)))
                .andExpect(jsonPath("$[0].userId", is("test-user")));
    }

    @Test
    void testOrderAnalytics() throws Exception {
        // Create test orders with different statuses
        Order order1 = new Order();
        order1.setUserId("test-user");
        order1.setOrderStatus("COMPLETED");
        order1.setTotal(100.0);
        
        Order order2 = new Order();
        order2.setUserId("test-user");
        order2.setOrderStatus("CANCELLED");
        order2.setTotal(50.0);
        
        orderRepository.saveAll(List.of(order1, order2));

        // Test analytics
        MvcResult result = mockMvc.perform(get("/api/orders/analytics"))
                .andExpect(status().isOk())
                .andReturn();

        Map<String, Object> analytics = mapper.readValue(result.getResponse().getContentAsString(), Map.class);
        assertEquals(2, analytics.get("totalOrders"));
        assertEquals(150.0, analytics.get("totalRevenue"));
        assertEquals(1, analytics.get("completedOrders"));
        assertEquals(1, analytics.get("cancelledOrders"));
    }

    @Test
    void testOrderTracking() throws Exception {
        // Create test order
        Order order = new Order();
        order.setUserId("test-user");
        order.setTrackingNumber("TRACK123");
        Order savedOrder = orderRepository.save(order);

        // Test tracking
        mockMvc.perform(get("/api/orders/tracking/TRACK123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("trackingNumber", is("TRACK123")));
    }

    @Test
    void testOrderRecommendations() throws Exception {
        // Create test order
        Order order = new Order();
        order.setUserId("test-user");
        order.setItems(Map.of("product-1", 2));
        Order savedOrder = orderRepository.save(order);

        // Test recommendations
        MvcResult result = mockMvc.perform(get("/api/orders/" + savedOrder.getId() + "/recommendations"))
                .andExpect(status().isOk())
                .andReturn();

        Map<String, Object> recommendations = mapper.readValue(result.getResponse().getContentAsString(), Map.class);
        assertTrue(recommendations.containsKey("recommendedProducts"));
        assertTrue(recommendations.containsKey("upsellScores"));
    }

    @Test
    void testOrderBlockchainIntegration() throws Exception {
        // Create test order
        Order order = new Order();
        order.setUserId("test-user");
        order.setBlockchainId("BLOCK123");
        Order savedOrder = orderRepository.save(order);

        // Test blockchain status
        mockMvc.perform(get("/api/orders/" + savedOrder.getId() + "/blockchain"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("blockchainId", is("BLOCK123")));
    }
}
