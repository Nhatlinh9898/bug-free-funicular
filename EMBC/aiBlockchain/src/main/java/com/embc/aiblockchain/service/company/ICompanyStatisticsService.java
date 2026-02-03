package com.embc.aiblockchain.service.company;

import com.embc.aiblockchain.dto.company.CompanyStatisticsResponse;

import java.time.LocalDate;
import java.util.Map;

public interface ICompanyStatisticsService {
    
    /**
     * Get overall statistics for all companies
     */
    CompanyStatisticsResponse getCompanyStatistics();
    
    /**
     * Get statistics for companies of a specific type
     */
    CompanyStatisticsResponse getCompanyStatisticsByType(String companyType);
    
    /**
     * Get company growth statistics over time
     * @param startDate Start date for the period
     * @param endDate End date for the period
     * @param groupBy Time period to group by (day, week, month, year)
     */
    Map<String, Object> getCompanyGrowthStatistics(LocalDate startDate, LocalDate endDate, String groupBy);
    
    /**
     * Get branch statistics by company type
     */
    Map<String, Object> getBranchStatisticsByCompanyType();
    
    /**
     * Get statistics for newly registered companies within a date range
     */
    Map<String, Object> getNewCompanyRegistrations(LocalDate startDate, LocalDate endDate);
    
    /**
     * Get statistics for company status changes
     */
    Map<String, Object> getCompanyStatusChanges(LocalDate startDate, LocalDate endDate);
}
