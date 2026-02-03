package com.embc.aiblockchain.validator.inventory;

import com.embc.aiblockchain.dto.inventory.InventoryItemRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.math.BigDecimal;

public class InventoryItemValidator implements ConstraintValidator<ValidInventoryItem, InventoryItemRequest> {
    
    @Override
    public void initialize(ValidInventoryItem constraintAnnotation) {
        // Initialize constraint validator
    }
    
    @Override
    public boolean isValid(InventoryItemRequest value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // Let @NotNull handle null cases
        }
        
        // Validate SKU format
        if (!isValidSKU(value.getSku())) {
            context.buildConstraintViolationWithTemplate("SKU must start with 'SKU' followed by numbers")
                    .addConstraintViolation();
            return false;
        }
        
        // Validate minimum quantity vs reorder level
        if (value.getMinimumQuantity() != null && value.getReorderLevel() != null &&
            value.getMinimumQuantity() > value.getReorderLevel()) {
            context.buildConstraintViolationWithTemplate("Minimum quantity cannot be greater than reorder level")
                    .addConstraintViolation();
            return false;
        }
        
        // Validate unit price vs total value
        if (value.getUnitPrice() != null && value.getTotalValue() != null && value.getQuantity() != null &&
            !value.getTotalValue().equals(value.getUnitPrice().multiply(BigDecimal.valueOf(value.getQuantity())))) {
            context.buildConstraintViolationWithTemplate("Total value must equal unit price multiplied by quantity")
                    .addConstraintViolation();
            return false;
        }
        
        return true;
    }
    
    private boolean isValidSKU(String sku) {
        return sku != null && sku.startsWith("SKU") && sku.substring(3).matches("\\d+");
    }
}
