package com.embc.aiblockchain.validator.finance;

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
@Constraint(validatedBy = FinanceTransactionValidator.class)
@Documented
public @interface ValidFinanceTransaction {
    
    String message() default "Invalid financial transaction data";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
