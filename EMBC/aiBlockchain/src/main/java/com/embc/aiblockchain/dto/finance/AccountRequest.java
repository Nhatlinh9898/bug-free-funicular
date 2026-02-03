package com.embc.aiblockchain.dto.finance;

import com.embc.aiblockchain.model.finance.Account;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AccountRequest {
    
    @Schema(description = "Unique account code", example = "1000")
    @NotBlank(message = "Account code is required")
    @Size(max = 20, message = "Account code must be less than 20 characters")
    private String accountCode;
    
    @Schema(description = "Account name", example = "Cash")
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be less than 100 characters")
    private String name;
    
    @Schema(description = "Account description", example = "Main cash account")
    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;
    
    @Schema(description = "Account type", example = "CURRENT_ASSET")
    @NotNull(message = "Account type is required")
    private Account.AccountType accountType;
    
    @Schema(description = "ID of parent account", example = "1")
    private Long parentId;
    
    @Schema(description = "Initial balance", example = "10000.00")
    @DecimalMin(value = "0.00", message = "Balance must be non-negative")
    private BigDecimal balance;
    
    @Schema(description = "Active status", example = "true")
    private Boolean isActive = true;
    
    @Schema(description = "Creation date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime createdAt;
    
    @Schema(description = "Last update date", example = "2025-06-06")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDateTime updatedAt;
}
