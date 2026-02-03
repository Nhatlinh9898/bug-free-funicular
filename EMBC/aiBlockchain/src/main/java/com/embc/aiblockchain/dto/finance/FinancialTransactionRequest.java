package com.embc.aiblockchain.dto.finance;

import com.embc.aiblockchain.model.finance.FinancialTransaction;
import com.embc.aiblockchain.validator.finance.ValidFinanceTransaction;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@ValidFinanceTransaction
public class FinancialTransactionRequest {
    
    @Schema(description = "ID of the account", example = "1")
    @NotNull(message = "Account ID is required")
    private Long accountId;
    
    @Schema(description = "Transaction type", example = "REVENUE")
    @NotNull(message = "Transaction type is required")
    private FinancialTransaction.TransactionType transactionType;
    
    @Schema(description = "Transaction amount", example = "10000.00")
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be positive")
    private BigDecimal amount;
    
    @Schema(description = "Transaction date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate transactionDate;
    
    @Schema(description = "Posting date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate postingDate;
    
    @Schema(description = "Reference number", example = "INV123")
    @Size(max = 50, message = "Reference number must be less than 50 characters")
    private String referenceNumber;
    
    @Schema(description = "Description", example = "Sales revenue")
    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;
    
    @Schema(description = "Reconciled status", example = "false")
    private Boolean isReconciled;
}
