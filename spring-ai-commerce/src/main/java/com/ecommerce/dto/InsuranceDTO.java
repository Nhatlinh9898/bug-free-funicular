package com.ecommerce.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class InsuranceDTO {
    private String insuranceId;
    private String userId;
    private String type;
    private double coverage;
    private String status;
    private double premium;
    private String startDate;
    private String endDate;
    private List<Map<String, Object>> terms;
    private List<Map<String, Object>> claims;
    private double riskScore;
    private List<String> recommendations;
    private Map<String, Object> metadata;
}
