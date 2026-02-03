package com.embc.aiblockchain.dto.finance;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.Map;

@Data
public class ReconciliationSummaryResponse {
    
    @Schema(description = "Start date of summary period", example = "2025-06-01")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    
    @Schema(description = "End date of summary period", example = "2025-06-30")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    
    @Schema(description = "Total number of reconciliations")
    private Integer totalReconciliations;
    
    @Schema(description = "Number of completed reconciliations")
    private Integer completedReconciliations;
    
    @Schema(description = "Number of pending reconciliations")
    private Integer pendingReconciliations;
    
    @Schema(description = "Number of adjusted reconciliations")
    private Integer adjustedReconciliations;
    
    @Schema(description = "Number of cancelled reconciliations")
    private Integer cancelledReconciliations;
    
    @Schema(description = "Total adjustment amount", example = "10000.00")
    private BigDecimal totalAdjustmentAmount;
    
    @Schema(description = "Average adjustment amount", example = "5000.00")
    private BigDecimal averageAdjustmentAmount;
    
    @Schema(description = "Maximum adjustment amount", example = "10000.00")
    private BigDecimal maxAdjustmentAmount;
    
    @Schema(description = "Minimum adjustment amount", example = "1000.00")
    private BigDecimal minAdjustmentAmount;
    
    @Schema(description = "Reconciliation status distribution")
    private Map<String, Integer> statusDistribution;
    
    @Schema(description = "Reconciliation by account type")
    private Map<String, Integer> accountTypeDistribution;
    
    @Schema(description = "List of reconciliation issues")
    private List<ReconciliationIssue> issues;
    
    @Data
    public static class ReconciliationIssue {
        @Schema(description = "Issue ID", example = "1")
        private Long id;
        
        @Schema(description = "Account ID", example = "1")
        private Long accountId;
        
        @Schema(description = "Account name", example = "Cash Account")
        private String accountName;
        
        @Schema(description = "Issue type", example = "MISMATCH")
        private String issueType;
        
        @Schema(description = "Issue description", example = "Book balance does not match statement")
        private String description;
        
        @Schema(description = "Amount difference", example = "1000.00")
        private BigDecimal amountDifference;
        
        @Schema(description = "Status", example = "OPEN")
        private String status;
        
        @Schema(description = "Resolved date", example = "2025-06-06")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        private LocalDate resolvedDate;
    }
}
