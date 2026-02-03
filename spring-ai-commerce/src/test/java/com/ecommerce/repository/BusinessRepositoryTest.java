package com.ecommerce.repository;

import com.ecommerce.model.Business;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
public class BusinessRepositoryTest {
    
    @Autowired
    private BusinessRepository businessRepository;
    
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
    public void testSaveBusiness() {
        Business savedBusiness = businessRepository.save(testBusiness);
        
        assertNotNull(savedBusiness);
        assertNotNull(savedBusiness.getId());
    }
    
    @Test
    public void testFindById() {
        Business savedBusiness = businessRepository.save(testBusiness);
        Optional<Business> foundBusiness = businessRepository.findById(savedBusiness.getId());
        
        assertTrue(foundBusiness.isPresent());
        assertEquals(savedBusiness.getId(), foundBusiness.get().getId());
    }
    
    @Test
    public void testFindByName() {
        Business savedBusiness = businessRepository.save(testBusiness);
        Optional<Business> foundBusiness = businessRepository.findByName(savedBusiness.getName());
        
        assertTrue(foundBusiness.isPresent());
        assertEquals(savedBusiness.getName(), foundBusiness.get().getName());
    }
    
    @Test
    public void testFindByCategory() {
        Business savedBusiness = businessRepository.save(testBusiness);
        List<Business> businesses = businessRepository.findByCategory(savedBusiness.getCategory());
        
        assertNotNull(businesses);
        assertFalse(businesses.isEmpty());
    }
    
    @Test
    public void testSearchBusinesses() {
        Business savedBusiness = businessRepository.save(testBusiness);
        List<Business> results = businessRepository.searchBusinesses("Test");
        
        assertNotNull(results);
        assertFalse(results.isEmpty());
    }
    
    @Test
    public void testDeleteById() {
        Business savedBusiness = businessRepository.save(testBusiness);
        businessRepository.deleteById(savedBusiness.getId());
        
        Optional<Business> foundBusiness = businessRepository.findById(savedBusiness.getId());
        assertFalse(foundBusiness.isPresent());
    }
    
    @Test
    public void testUpdateBusiness() {
        Business savedBusiness = businessRepository.save(testBusiness);
        savedBusiness.setRevenue(15000.0);
        Business updatedBusiness = businessRepository.save(savedBusiness);
        
        assertNotNull(updatedBusiness);
        assertEquals(15000.0, updatedBusiness.getRevenue());
    }
    
    @Test
    public void testGetAllBusinesses() {
        Business savedBusiness = businessRepository.save(testBusiness);
        List<Business> businesses = businessRepository.findAll();
        
        assertNotNull(businesses);
        assertFalse(businesses.isEmpty());
    }
}
