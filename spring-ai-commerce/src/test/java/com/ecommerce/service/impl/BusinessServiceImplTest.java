package com.ecommerce.service.impl;

import com.ecommerce.model.Business;
import com.ecommerce.repository.BusinessRepository;
import com.ecommerce.service.BusinessService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BusinessServiceImplTest {
    
    @Mock
    private BusinessRepository businessRepository;
    
    @InjectMocks
    private BusinessServiceImpl businessService;
    
    private Business testBusiness;
    
    @BeforeEach
    public void setUp() {
        testBusiness = new Business();
        testBusiness.setId("123");
        testBusiness.setName("Test Business");
        testBusiness.setCategory("Retail");
        testBusiness.setRevenue(10000.0);
        testBusiness.setExpenses(5000.0);
        testBusiness.setProfit(5000.0);
    }
    
    @Test
    public void testCreateBusiness() {
        when(businessRepository.findByName(anyString())).thenReturn(Optional.empty());
        when(businessRepository.save(any(Business.class))).thenReturn(testBusiness);
        
        Business createdBusiness = businessService.createBusiness(testBusiness);
        
        assertNotNull(createdBusiness);
        assertEquals(testBusiness.getName(), createdBusiness.getName());
        assertEquals(testBusiness.getCategory(), createdBusiness.getCategory());
    }
    
    @Test
    public void testGetBusiness() {
        when(businessRepository.findById(anyString())).thenReturn(Optional.of(testBusiness));
        
        Business retrievedBusiness = businessService.getBusiness("123");
        
        assertNotNull(retrievedBusiness);
        assertEquals(testBusiness.getId(), retrievedBusiness.getId());
    }
    
    @Test
    public void testGetAllBusinesses() {
        List<Business> businesses = new ArrayList<>();
        businesses.add(testBusiness);
        
        when(businessRepository.findAll()).thenReturn(businesses);
        
        List<Business> allBusinesses = businessService.getAllBusinesses();
        
        assertNotNull(allBusinesses);
        assertFalse(allBusinesses.isEmpty());
    }
    
    @Test
    public void testSearchBusinesses() {
        List<Business> businesses = new ArrayList<>();
        businesses.add(testBusiness);
        
        when(businessRepository.searchBusinesses(anyString())).thenReturn(businesses);
        
        List<Business> searchResults = businessService.searchBusinesses("test");
        
        assertNotNull(searchResults);
        assertFalse(searchResults.isEmpty());
    }
    
    @Test
    public void testUpdateBusiness() {
        Business updatedBusiness = new Business();
        updatedBusiness.setId("123");
        updatedBusiness.setName("Updated Business");
        
        when(businessRepository.findById(anyString())).thenReturn(Optional.of(testBusiness));
        when(businessRepository.save(any(Business.class))).thenReturn(updatedBusiness);
        
        Business result = businessService.updateBusiness("123", updatedBusiness);
        
        assertNotNull(result);
        assertEquals("Updated Business", result.getName());
    }
    
    @Test
    public void testDeleteBusiness() {
        when(businessRepository.findById(anyString())).thenReturn(Optional.of(testBusiness));
        
        businessService.deleteBusiness("123");
        
        verify(businessRepository, times(1)).delete(testBusiness);
    }
    
    @Test
    public void testAddRevenue() {
        when(businessRepository.findById(anyString())).thenReturn(Optional.of(testBusiness));
        when(businessRepository.save(any(Business.class))).thenReturn(testBusiness);
        
        Business updatedBusiness = businessService.addRevenue("123", 5000.0);
        
        assertNotNull(updatedBusiness);
        assertEquals(15000.0, updatedBusiness.getRevenue());
    }
    
    @Test
    public void testAddExpense() {
        when(businessRepository.findById(anyString())).thenReturn(Optional.of(testBusiness));
        when(businessRepository.save(any(Business.class))).thenReturn(testBusiness);
        
        Business updatedBusiness = businessService.addExpense("123", 2000.0);
        
        assertNotNull(updatedBusiness);
        assertEquals(7000.0, updatedBusiness.getExpenses());
    }
}
