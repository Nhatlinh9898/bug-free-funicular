package com.ecommerce.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class BusinessAnalysisDTO {
    private String businessId;
    private String name;
    private String country;
    private String industry;
    private double revenue;
    private double expenses;
    private double profit;
    private double growthRate;
    private double marketShare;
    private List<String> competitors;
    private List<String> targetMarkets;
    private double riskScore;
    private double opportunityScore;
    private Map<String, Object> analytics;
    private List<String> recommendations;
    private Map<String, Object> metadata;
}
