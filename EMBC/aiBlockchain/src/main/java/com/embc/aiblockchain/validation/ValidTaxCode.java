package com.embc.aiblockchain.validation;

import com.embc.aiblockchain.util.ValidationUtil;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidationUtil.TaxCodeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTaxCode {
    String message() default "Invalid tax code format. Use only numbers and hyphens";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
