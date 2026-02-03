package com.embc.aiblockchain.util;

import com.embc.aiblockchain.validation.ValidCode;
import com.embc.aiblockchain.validation.ValidName;
import com.embc.aiblockchain.validation.ValidPhone;
import com.embc.aiblockchain.validation.ValidTaxCode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    @Test
    void phoneValidator_ValidPhone_ShouldPass() {
        ValidPhone.PhoneValidator validator = new ValidPhone.PhoneValidator();
        assertTrue(validator.isValid("0123456789", null));
        assertTrue(validator.isValid("+84123456789", null));
        assertTrue(validator.isValid("(+84) 123 456 789", null));
        assertTrue(validator.isValid("012-345-6789", null));
    }

    @Test
    void phoneValidator_InvalidPhone_ShouldFail() {
        ValidPhone.PhoneValidator validator = new ValidPhone.PhoneValidator();
        assertFalse(validator.isValid("abc", null));
        assertFalse(validator.isValid("123", null));
        assertFalse(validator.isValid("012345678901234567890", null));
    }

    @Test
    void nameValidator_ValidName_ShouldPass() {
        ValidName.NameValidator validator = new ValidName.NameValidator();
        assertTrue(validator.isValid("Nguyễn Văn A", null));
        assertTrue(validator.isValid("Công ty TNHH A & B", null));
        assertTrue(validator.isValid("Công ty TNHH A-B", null));
        assertTrue(validator.isValid("Công ty TNHH A.B", null));
    }

    @Test
    void nameValidator_InvalidName_ShouldFail() {
        ValidName.NameValidator validator = new ValidName.NameValidator();
        assertFalse(validator.isValid("", null));
        assertFalse(validator.isValid("Test@123", null));
        assertFalse(validator.isValid("Test#123", null));
    }

    @Test
    void codeValidator_ValidCode_ShouldPass() {
        ValidCode.CodeValidator validator = new ValidCode.CodeValidator();
        assertTrue(validator.isValid("CODE123", null));
        assertTrue(validator.isValid("CODE-123", null));
        assertTrue(validator.isValid("123-ABC-456", null));
    }

    @Test
    void codeValidator_InvalidCode_ShouldFail() {
        ValidCode.CodeValidator validator = new ValidCode.CodeValidator();
        assertFalse(validator.isValid("code123", null)); // lowercase not allowed
        assertFalse(validator.isValid("CODE 123", null)); // space not allowed
        assertFalse(validator.isValid("CODE@123", null)); // special char not allowed
    }

    @Test
    void taxCodeValidator_ValidTaxCode_ShouldPass() {
        ValidTaxCode.TaxCodeValidator validator = new ValidTaxCode.TaxCodeValidator();
        assertTrue(validator.isValid("1234567890", null));
        assertTrue(validator.isValid("123-45-67890", null));
        assertTrue(validator.isValid("12-34-567890", null));
    }

    @Test
    void taxCodeValidator_InvalidTaxCode_ShouldFail() {
        ValidTaxCode.TaxCodeValidator validator = new ValidTaxCode.TaxCodeValidator();
        assertFalse(validator.isValid("12345", null)); // too short
        assertFalse(validator.isValid("123456789012345678901", null)); // too long
        assertFalse(validator.isValid("123-AB-456", null)); // letters not allowed
    }

    @ParameterizedTest
    @ValueSource(strings = {"TNHH", "CTCP", "DNTN", "HKD", "HTX", "DOANH_NGHIEP_TU_NHAN", "KHAC"})
    void companyType_ValidValues_ShouldPass(String companyType) {
        AffiliatedCompanyRequest request = new AffiliatedCompanyRequest();
        request.setCompanyType(companyType);
        Set<ConstraintViolation<AffiliatedCompanyRequest>> violations = validator.validateProperty(request, "companyType");
        assertTrue(violations.isEmpty());
    }

    @Test
    void companyType_InvalidValue_ShouldFail() {
        AffiliatedCompanyRequest request = new AffiliatedCompanyRequest();
        request.setCompanyType("INVALID_TYPE");
        Set<ConstraintViolation<AffiliatedCompanyRequest>> violations = validator.validateProperty(request, "companyType");
        assertFalse(violations.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"CHINHANH", "CUA_HANG", "KHO", "VAN_PHONG", "KHAC"})
    void branchType_ValidValues_ShouldPass(String branchType) {
        BranchRequest request = new BranchRequest();
        request.setBranchType(branchType);
        Set<ConstraintViolation<BranchRequest>> violations = validator.validateProperty(request, "branchType");
        assertTrue(violations.isEmpty());
    }

    @Test
    void branchType_InvalidValue_ShouldFail() {
        BranchRequest request = new BranchRequest();
        request.setBranchType("INVALID_TYPE");
        Set<ConstraintViolation<BranchRequest>> violations = validator.validateProperty(request, "branchType");
        assertFalse(violations.isEmpty());
    }
}
