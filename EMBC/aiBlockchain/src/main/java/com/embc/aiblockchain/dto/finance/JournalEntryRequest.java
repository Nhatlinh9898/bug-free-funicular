package com.embc.aiblockchain.dto.finance;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

@Data
public class JournalEntryRequest {
    
    @Schema(description = "Journal entry date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @NotNull(message = "Entry date is required")
    private LocalDate entryDate;
    
    @Schema(description = "Journal entry description", example = "Monthly payroll processing")
    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;
    
    @Schema(description = "Reference number", example = "JE123")
    @Size(max = 50, message = "Reference number must be less than 50 characters")
    private String referenceNumber;
    
    @Schema(description = "List of journal entries", required = true)
    @NotNull(message = "Entries list is required")
    @Size(min = 2, message = "At least two entries are required")
    private List<JournalEntryLine> entries;
    
    @Data
    public static class JournalEntryLine {
        @Schema(description = "Account ID", example = "1")
        @NotNull(message = "Account ID is required")
        private Long accountId;
        
        @Schema(description = "Debit amount", example = "10000.00")
        @DecimalMin(value = "0.00", message = "Debit amount must be non-negative")
        private BigDecimal debitAmount;
        
        @Schema(description = "Credit amount", example = "10000.00")
        @DecimalMin(value = "0.00", message = "Credit amount must be non-negative")
        private BigDecimal creditAmount;
        
        @Schema(description = "Line description", example = "Payroll expense")
        @Size(max = 200, message = "Line description must be less than 200 characters")
        private String description;
        
        @Schema(description = "Reference document", example = "Payroll123")
        @Size(max = 100, message = "Reference document must be less than 100 characters")
        private String referenceDocument;
    }
}
