package com.embc.aiblockchain.dto.finance;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

@Data
public class BatchTransactionRequest {
    
    @Schema(description = "Batch name", example = "Monthly Payroll")
    @NotBlank(message = "Batch name is required")
    @Size(max = 100, message = "Batch name must be less than 100 characters")
    private String batchName;
    
    @Schema(description = "Batch description", example = "Monthly payroll transactions for June")
    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;
    
    @Schema(description = "Transaction date for all transactions in batch", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @NotNull(message = "Transaction date is required")
    private LocalDate transactionDate;
    
    @Schema(description = "List of transactions in this batch")
    @NotNull(message = "Transactions list is required")
    @Size(min = 1, message = "At least one transaction is required")
    private List<FinancialTransactionRequest> transactions;
    
    @Schema(description = "Batch reference number", example = "BATCH123")
    @Size(max = 50, message = "Reference number must be less than 50 characters")
    private String referenceNumber;
    
    @Schema(description = "Batch posting date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate postingDate;
    
    @Schema(description = "Batch status", example = "PENDING")
    private BatchStatus status;
    
    public enum BatchStatus {
        PENDING, 
        PROCESSING, 
        COMPLETED, 
        FAILED, 
        CANCELLED
    }
}
