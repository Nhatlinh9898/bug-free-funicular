package com.ecommerce.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class MarketAnalysisDTO {
    private String analysisType;
    private String metric;
    private List<Map<String, Object>> data;
    private double confidence;
    private String startDate;
    private String endDate;
    private List<String> recommendations;
    private Map<String, Object> metadata;
}
