package com.ecommerce.logistics_tests;

import com.ecommerce.logistics.DroneDeliveryAI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class DroneDeliveryTest {
    
    private DroneDeliveryAI droneDeliveryAI;
    
    @BeforeEach
    void setUp() {
        droneDeliveryAI = new DroneDeliveryAI();
    }
    
    @Test
    void testOptimizeDeliveryRoute() {
        Map<String, Object> deliveryRequest = new HashMap<>();
        deliveryRequest.put("deliveryId", "delivery-001");
        deliveryRequest.put("destination", "123 Main St");
        deliveryRequest.put("payload", "package");
        
        Map<String, Object> result = droneDeliveryAI.optimizeDeliveryRoute(deliveryRequest);
        
        assertNotNull(result);
        assertTrue(result.containsKey("deliveryId"));
        assertTrue(result.containsKey("status"));
        assertTrue(result.containsKey("route"));
        assertTrue(result.containsKey("drone"));
        assertTrue(result.containsKey("estimatedTime"));
    }
    
    @Test
    void testGetDeliveryStatus() {
        Map<String, Object> deliveryRequest = new HashMap<>();
        deliveryRequest.put("deliveryId", "delivery-001");
        deliveryRequest.put("destination", "123 Main St");
        deliveryRequest.put("payload", "package");
        
        droneDeliveryAI.optimizeDeliveryRoute(deliveryRequest);
        
        Map<String, Object> status = droneDeliveryAI.getDeliveryStatus("delivery-001");
        
        assertNotNull(status);
        assertTrue(status.containsKey("status"));
        assertTrue(status.containsKey("route"));
        assertTrue(status.containsKey("drone"));
        assertTrue(status.containsKey("estimatedTime"));
    }
    
    @Test
    void testMonitorDelivery() {
        Map<String, Object> deliveryRequest = new HashMap<>();
        deliveryRequest.put("deliveryId", "delivery-001");
        deliveryRequest.put("destination", "123 Main St");
        deliveryRequest.put("payload", "package");
        
        droneDeliveryAI.optimizeDeliveryRoute(deliveryRequest);
        
        Map<String, Object> status = droneDeliveryAI.monitorDelivery("delivery-001");
        
        assertNotNull(status);
        assertTrue(status.containsKey("status"));
        assertTrue(status.containsKey("position"));
        assertTrue(status.containsKey("batteryLevel"));
    }
    
    @Test
    void testHandleEmergency() {
        Map<String, Object> response = droneDeliveryAI.handleEmergency("delivery-001", "low_battery");
        
        assertNotNull(response);
        assertTrue(response.containsKey("action"));
        assertEquals("return_to_base", response.get("action"));
    }
    
    @Test
    void testCalculateOptimalRoute() {
        Map<String, Object> route = droneDeliveryAI.calculateOptimalRoute("123 Main St", "package");
        
        assertNotNull(route);
        assertTrue(route.containsKey("waypoints"));
        assertTrue(route.containsKey("altitude"));
        assertTrue(route.containsKey("speed"));
    }
    
    @Test
    void testSelectBestDrone() {
        Map<String, Object> route = new HashMap<>();
        route.put("waypoints", new String[]{"warehouse", "checkpoint1", "123 Main St"});
        route.put("altitude", 100.0);
        route.put("speed", 40.0);
        
        String drone = droneDeliveryAI.selectBestDrone(route);
        
        assertNotNull(drone);
        assertTrue(drone.startsWith("drone-"));
    }
    
    @Test
    void testCalculateEstimatedTime() {
        Map<String, Object> route = new HashMap<>();
        route.put("waypoints", new String[]{"warehouse", "checkpoint1", "123 Main St"});
        route.put("altitude", 100.0);
        route.put("speed", 40.0);
        
        double time = droneDeliveryAI.calculateEstimatedTime(route);
        
        assertTrue(time > 0);
    }
}
