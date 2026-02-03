package com.ecommerce.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class ContractDTO {
    private String contractId;
    private String type;
    private String terms;
    private String status;
    private String creatorId;
    private String counterpartyId;
    private String startDate;
    private String endDate;
    private String executionDate;
    private double confidence;
    private List<String> validationIssues;
    private List<String> optimizationSuggestions;
    private List<String> auditResults;
    private Map<String, Object> metadata;
}
