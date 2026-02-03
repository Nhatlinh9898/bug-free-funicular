package com.embc.aiblockchain.dto.finance;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.math.BigDecimal;

@Data
public class AccountReconciliationResponse {
    
    @Schema(description = "Reconciliation ID", example = "1")
    private Long id;
    
    @Schema(description = "Account ID", example = "1")
    private Long accountId;
    
    @Schema(description = "Account name", example = "Cash Account")
    private String accountName;
    
    @Schema(description = "Reconciliation date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate reconciliationDate;
    
    @Schema(description = "Book balance", example = "10000.00")
    private BigDecimal bookBalance;
    
    @Schema(description = "Statement balance", example = "10000.00")
    private BigDecimal statementBalance;
    
    @Schema(description = "Difference", example = "0.00")
    private BigDecimal difference;
    
    @Schema(description = "Adjustment amount", example = "0.00")
    private BigDecimal adjustmentAmount;
    
    @Schema(description = "Adjustment reason", example = "Accounting error correction")
    private String adjustmentReason;
    
    @Schema(description = "Reconciliation notes", example = "Monthly reconciliation")
    private String notes;
    
    @Schema(description = "Status", example = "COMPLETED")
    private ReconciliationStatus status;
    
    @Schema(description = "Created by user ID", example = "1")
    private Long createdBy;
    
    @Schema(description = "Created date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate createdDate;
    
    @Schema(description = "Last updated date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate lastUpdatedDate;
    
    public enum ReconciliationStatus {
        PENDING, 
        COMPLETED, 
        ADJUSTED, 
        CANCELLED
    }
}
