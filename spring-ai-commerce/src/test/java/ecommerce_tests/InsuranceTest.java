package ecommerce_tests;

import com.ecommerce.controller.InsuranceController;
import com.ecommerce.service.InsuranceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class InsuranceTest {
    
    @Mock
    private InsuranceService insuranceService;
    
    @InjectMocks
    private InsuranceController insuranceController;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testCreateInsurance() {
        String userId = "123";
        String type = "health";
        double coverage = 100000.0;
        
        when(insuranceService.createInsurance(userId, type, coverage)).thenReturn(new HashMap<>());
        ResponseEntity<?> response = insuranceController.createInsurance(userId, type, coverage);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetInsurance() {
        String insuranceId = "123";
        
        when(insuranceService.getInsurance(insuranceId)).thenReturn(new HashMap<>());
        ResponseEntity<?> response = insuranceController.getInsurance(insuranceId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testCreateClaim() {
        String insuranceId = "123";
        String description = "Test claim";
        double amount = 5000.0;
        
        when(insuranceService.createClaim(insuranceId, description, amount)).thenReturn(new HashMap<>());
        ResponseEntity<?> response = insuranceController.createClaim(insuranceId, description, amount);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetUserClaims() {
        String userId = "123";
        
        when(insuranceService.getUserClaims(userId)).thenReturn(new ArrayList<>());
        ResponseEntity<?> response = insuranceController.getUserClaims(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testPredictRisk() {
        String userId = "123";
        String type = "health";
        
        when(insuranceService.predictRisk(userId, type)).thenReturn(new HashMap<>());
        ResponseEntity<?> response = insuranceController.predictRisk(userId, type);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testCalculatePremium() {
        String userId = "123";
        
        when(insuranceService.calculatePremium(userId)).thenReturn(new HashMap<>());
        ResponseEntity<?> response = insuranceController.calculatePremium(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testOptimizeCoverage() {
        String userId = "123";
        
        when(insuranceService.optimizeCoverage(userId)).thenReturn(new HashMap<>());
        ResponseEntity<?> response = insuranceController.optimizeCoverage(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
    
    @Test
    void testGetInsuranceAnalytics() {
        String userId = "123";
        
        when(insuranceService.getInsuranceAnalytics(userId)).thenReturn(new HashMap<>());
        ResponseEntity<?> response = insuranceController.getInsuranceAnalytics(userId);
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }
}
