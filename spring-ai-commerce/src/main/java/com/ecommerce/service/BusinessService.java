package com.ecommerce.service;

import com.ecommerce.model.Business;
import com.ecommerce.repository.BusinessRepository;
import com.ecommerce.commerce_ai.BusinessAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BusinessService {
    
    @Autowired
    private BusinessRepository businessRepository;
    
    @Autowired
    private BusinessAI businessAI;

    public Business createBusiness(Business business) {
        return businessRepository.save(business);
    }

    public Business getBusiness(String businessId) {
        return businessRepository.findById(businessId)
                .orElseThrow(() -> new RuntimeException("Business not found"));
    }

    public Business updateBusiness(String businessId, Business business) {
        Business existingBusiness = getBusiness(businessId);
        existingBusiness.setName(business.getName());
        existingBusiness.setDescription(business.getDescription());
        existingBusiness.setCategory(business.getCategory());
        existingBusiness.setRevenue(business.getRevenue());
        existingBusiness.setExpenses(business.getExpenses());
        return businessRepository.save(existingBusiness);
    }

    public Map<String, Object> forecastRevenue(String businessId, int days) {
        return businessAI.forecastRevenue(businessId, days);
    }

    public Map<String, Object> optimizeBusiness() {
        return businessAI.optimizeBusiness();
    }

    public Map<String, Object> getBusinessAnalytics(String businessId) {
        Business business = getBusiness(businessId);
        Map<String, Object> analytics = new HashMap<>();
        
        analytics.put("revenue", business.getRevenue());
        analytics.put("expenses", business.getExpenses());
        analytics.put("profit", business.getProfit());
        analytics.put("growthRate", business.getGrowthRate());
        analytics.put("customerMetrics", business.getCustomerMetrics());
        analytics.put("marketShare", business.getMarketShare());
        
        return analytics;
    }

    public List<Business> getBusinessRecommendations(String businessId, int count) {
        return businessAI.getBusinessRecommendations(businessId, count);
    }

    public Map<String, Object> generateBusinessReport(String businessId, String type) {
        Business business = getBusiness(businessId);
        return businessAI.generateReport(business, type);
    }
}
