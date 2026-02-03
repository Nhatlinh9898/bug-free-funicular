package com.embc.aiblockchain.dto.finance;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.math.BigDecimal;

@Data
public class AccountReconciliationRequest {
    
    @Schema(description = "Account ID to reconcile", example = "1")
    @NotNull(message = "Account ID is required")
    private Long accountId;
    
    @Schema(description = "Reconciliation date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @NotNull(message = "Reconciliation date is required")
    private LocalDate reconciliationDate;
    
    @Schema(description = "Expected balance", example = "10000.00")
    @NotNull(message = "Expected balance is required")
    @DecimalMin(value = "0.00", message = "Expected balance must be non-negative")
    private BigDecimal expectedBalance;
    
    @Schema(description = "Reconciliation notes", example = "Monthly reconciliation")
    @Size(max = 500, message = "Notes must be less than 500 characters")
    private String notes;
    
    @Schema(description = "Adjustment amount if needed", example = "100.00")
    @DecimalMin(value = "-1000000.00", message = "Adjustment amount must be within limits")
    @DecimalMax(value = "1000000.00", message = "Adjustment amount must be within limits")
    private BigDecimal adjustmentAmount;
    
    @Schema(description = "Reason for adjustment", example = "Accounting error correction")
    @Size(max = 200, message = "Adjustment reason must be less than 200 characters")
    private String adjustmentReason;
}
