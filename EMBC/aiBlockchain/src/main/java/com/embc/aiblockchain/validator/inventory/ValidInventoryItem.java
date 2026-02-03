package com.embc.aiblockchain.validator.inventory;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Target({TYPE, ANNOTATION_TYPE})
@Retention(RUNTIME)
@Constraint(validatedBy = InventoryItemValidator.class)
@Documented
public @interface ValidInventoryItem {
    
    String message() default "Invalid inventory item data";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
