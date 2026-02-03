package com.ecommerce.service.impl;

import com.ecommerce.model.Business;
import com.ecommerce.dto.BusinessDTO;
import com.ecommerce.repository.BusinessRepository;
import com.ecommerce.service.BusinessService;
import com.ecommerce.exceptions.ResourceNotFoundException;
import com.ecommerce.exceptions.InvalidRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BusinessServiceImpl implements BusinessService {
    
    @Autowired
    private BusinessRepository businessRepository;
    
    @Override
    public BusinessDTO createBusiness(BusinessDTO businessDTO) {
        if (businessRepository.findByName(businessDTO.getName()).isPresent()) {
            throw new InvalidRequestException("Business name already exists");
        }
        
        Business business = new Business();
        business.setName(businessDTO.getName());
        business.setDescription(businessDTO.getDescription());
        business.setCategory(businessDTO.getCategory());
        business.setIndustry(businessDTO.getIndustry());
        business.setRevenue(0.0);
        business.setExpenses(0.0);
        business.setProfit(0.0);
        business.setActive(true);
        
        Business savedBusiness = businessRepository.save(business);
        return convertToDTO(savedBusiness);
    }
    
    @Override
    public BusinessDTO getBusiness(String id) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business", id));
        return convertToDTO(business);
    }
    
    @Override
    public List<BusinessDTO> getAllBusinesses() {
        return businessRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<BusinessDTO> searchBusinesses(String query) {
        return businessRepository.searchBusinesses(query)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public BusinessDTO updateBusiness(String id, BusinessDTO businessDTO) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business", id));
        
        business.setName(businessDTO.getName());
        business.setDescription(businessDTO.getDescription());
        business.setCategory(businessDTO.getCategory());
        business.setIndustry(businessDTO.getIndustry());
        business.setRevenue(businessDTO.getRevenue());
        business.setExpenses(businessDTO.getExpenses());
        business.setProfit(businessDTO.getProfit());
        
        Business updatedBusiness = businessRepository.save(business);
        return convertToDTO(updatedBusiness);
    }
    
    @Override
    public void deleteBusiness(String id) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business", id));
        businessRepository.delete(business);
    }
    
    @Override
    public BusinessDTO addRevenue(String id, double amount) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business", id));
        
        business.updateRevenue(amount);
        Business updatedBusiness = businessRepository.save(business);
        return convertToDTO(updatedBusiness);
    }
    
    @Override
    public BusinessDTO addExpense(String id, double amount) {
        Business business = businessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business", id));
        
        business.updateExpenses(amount);
        Business updatedBusiness = businessRepository.save(business);
        return convertToDTO(updatedBusiness);
    }
    
    private BusinessDTO convertToDTO(Business business) {
        BusinessDTO businessDTO = new BusinessDTO();
        businessDTO.setId(business.getId());
        businessDTO.setName(business.getName());
        businessDTO.setDescription(business.getDescription());
        businessDTO.setCategory(business.getCategory());
        businessDTO.setIndustry(business.getIndustry());
        businessDTO.setRevenue(business.getRevenue());
        businessDTO.setExpenses(business.getExpenses());
        businessDTO.setProfit(business.getProfit());
        businessDTO.setGrowthRate(business.getGrowthRate());
        businessDTO.setMarketGrowthRate(business.getMarketGrowthRate());
        return businessDTO;
    }
}
