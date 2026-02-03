package com.embc.aiblockchain.validation;

import com.embc.aiblockchain.util.ValidationUtil;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidationUtil.CodeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCode {
    String message() default "Invalid code format. Use only uppercase letters, numbers and hyphens";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
