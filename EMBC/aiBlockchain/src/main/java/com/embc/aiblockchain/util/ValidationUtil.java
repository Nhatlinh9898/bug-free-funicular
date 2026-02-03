package com.embc.aiblockchain.util;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class ValidationUtil {

    private ValidationUtil() {
        // Private constructor to prevent instantiation
    }

    public static final String PHONE_PATTERN = "^[0-9-+()\\s]{10,20}$";
    public static final String NAME_PATTERN = "^[\\p{L}0-9 .,'&-]+";
    public static final String CODE_PATTERN = "^[A-Z0-9-]+";
    public static final String TAX_CODE_PATTERN = "^[0-9-]+";

    public static class PhoneValidator implements ConstraintValidator<ValidPhone, String> {
        @Override
        public boolean isValid(String phone, ConstraintValidatorContext context) {
            if (phone == null) {
                return false;
            }
            return Pattern.matches(PHONE_PATTERN, phone);
        }
    }

    public static class NameValidator implements ConstraintValidator<ValidName, String> {
        @Override
        public boolean isValid(String name, ConstraintValidatorContext context) {
            if (name == null) {
                return false;
            }
            return Pattern.matches(NAME_PATTERN, name);
        }
    }

    public static class CodeValidator implements ConstraintValidator<ValidCode, String> {
        @Override
        public boolean isValid(String code, ConstraintValidatorContext context) {
            if (code == null) {
                return false;
            }
            return Pattern.matches(CODE_PATTERN, code);
        }
    }

    public static class TaxCodeValidator implements ConstraintValidator<ValidTaxCode, String> {
        @Override
        public boolean isValid(String taxCode, ConstraintValidatorContext context) {
            if (taxCode == null) {
                return false;
            }
            return Pattern.matches(TAX_CODE_PATTERN, taxCode);
        }
    }
}
