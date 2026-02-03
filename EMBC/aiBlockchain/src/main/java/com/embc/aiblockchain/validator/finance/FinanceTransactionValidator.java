package com.embc.aiblockchain.validator.finance;

import com.embc.aiblockchain.dto.finance.FinancialTransactionRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.math.BigDecimal;
import java.time.LocalDate;

public class FinanceTransactionValidator implements ConstraintValidator<ValidFinanceTransaction, FinancialTransactionRequest> {
    
    @Override
    public void initialize(ValidFinanceTransaction constraintAnnotation) {
        // Initialize constraint validator
    }
    
    @Override
    public boolean isValid(FinancialTransactionRequest value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // Let @NotNull handle null cases
        }
        
        // Validate transaction date vs posting date
        if (value.getTransactionDate() != null && value.getPostingDate() != null &&
            value.getTransactionDate().isAfter(value.getPostingDate())) {
            context.buildConstraintViolationWithTemplate("Transaction date cannot be after posting date")
                    .addConstraintViolation();
            return false;
        }
        
        // Validate transaction amount
        if (value.getAmount() != null && value.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            context.buildConstraintViolationWithTemplate("Transaction amount must be positive")
                    .addConstraintViolation();
            return false;
        }
        
        // Validate transaction type vs account type
        if (value.getTransactionType() != null && value.getAccountId() != null) {
            // This would typically check against the account type in the database
            // For now, we'll just validate that both values are present
            if (value.getTransactionType() == null || value.getAccountId() == null) {
                context.buildConstraintViolationWithTemplate("Transaction type and account ID are required")
                        .addConstraintViolation();
                return false;
            }
        }
        
        return true;
    }
}
