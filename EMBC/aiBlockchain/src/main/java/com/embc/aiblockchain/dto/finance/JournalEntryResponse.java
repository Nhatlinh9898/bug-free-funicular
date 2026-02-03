package com.embc.aiblockchain.dto.finance;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

@Data
public class JournalEntryResponse {
    
    @Schema(description = "Journal entry ID", example = "1")
    private Long id;
    
    @Schema(description = "Journal entry date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate entryDate;
    
    @Schema(description = "Journal entry description", example = "Monthly payroll processing")
    private String description;
    
    @Schema(description = "Reference number", example = "JE123")
    private String referenceNumber;
    
    @Schema(description = "Total debit amount", example = "100000.00")
    private BigDecimal totalDebit;
    
    @Schema(description = "Total credit amount", example = "100000.00")
    private BigDecimal totalCredit;
    
    @Schema(description = "Is posted", example = "true")
    private Boolean isPosted;
    
    @Schema(description = "Posting date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate postingDate;
    
    @Schema(description = "Created by user ID", example = "1")
    private Long createdBy;
    
    @Schema(description = "Created date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate createdDate;
    
    @Schema(description = "Last updated date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate lastUpdatedDate;
    
    @Schema(description = "List of journal entry lines")
    private List<JournalEntryLineResponse> lines;
    
    @Data
    public static class JournalEntryLineResponse {
        @Schema(description = "Line ID", example = "1")
        private Long id;
        
        @Schema(description = "Account ID", example = "1")
        private Long accountId;
        
        @Schema(description = "Account name", example = "Payroll Expense")
        private String accountName;
        
        @Schema(description = "Debit amount", example = "10000.00")
        private BigDecimal debitAmount;
        
        @Schema(description = "Credit amount", example = "10000.00")
        private BigDecimal creditAmount;
        
        @Schema(description = "Line description", example = "Payroll expense")
        private String description;
        
        @Schema(description = "Reference document", example = "Payroll123")
        private String referenceDocument;
    }
}
