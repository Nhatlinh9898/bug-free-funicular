package com.ecommerce.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ValidationUtilTest {
    
    @Test
    public void testValidateEmail() {
        assertTrue(ValidationUtil.isValidEmail("test@example.com"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));
        assertFalse(ValidationUtil.isValidEmail(null));
        assertFalse(ValidationUtil.isValidEmail("");
    }
    
    @Test
    public void testValidatePassword() {
        assertTrue(ValidationUtil.isValidPassword("Password123!"));
        assertFalse(ValidationUtil.isValidPassword("short"));
        assertFalse(ValidationUtil.isValidPassword("noSpecialChars123"));
        assertFalse(ValidationUtil.isValidPassword("NOPASSWORD"));
        assertFalse(ValidationUtil.isValidPassword(null));
        assertFalse(ValidationUtil.isValidPassword("");
    }
    
    @Test
    public void testValidatePhoneNumber() {
        assertTrue(ValidationUtil.isValidPhoneNumber("+1234567890"));
        assertTrue(ValidationUtil.isValidPhoneNumber("(123) 456-7890"));
        assertFalse(ValidationUtil.isValidPhoneNumber("invalid"));
        assertFalse(ValidationUtil.isValidPhoneNumber(null));
        assertFalse(ValidationUtil.isValidPhoneNumber("");
    }
    
    @Test
    public void testValidateAddress() {
        assertTrue(ValidationUtil.isValidAddress("123 Test St, Test City, Test State, 12345"));
        assertFalse(ValidationUtil.isValidAddress(""));
        assertFalse(ValidationUtil.isValidAddress(null));
    }
    
    @Test
    public void testValidatePostalCode() {
        assertTrue(ValidationUtil.isValidPostalCode("12345"));
        assertTrue(ValidationUtil.isValidPostalCode("12345-6789"));
        assertFalse(ValidationUtil.isValidPostalCode("123"));
        assertFalse(ValidationUtil.isValidPostalCode(null));
        assertFalse(ValidationUtil.isValidPostalCode("");
    }
    
    @Test
    public void testValidateCreditCard() {
        assertTrue(ValidationUtil.isValidCreditCard("4111111111111111"));
        assertTrue(ValidationUtil.isValidCreditCard("5555555555554444"));
        assertFalse(ValidationUtil.isValidCreditCard("1234567890123456"));
        assertFalse(ValidationUtil.isValidCreditCard(null));
        assertFalse(ValidationUtil.isValidCreditCard("");
    }
    
    @Test
    public void testValidateDate() {
        assertTrue(ValidationUtil.isValidDate("2025-05-28"));
        assertFalse(ValidationUtil.isValidDate("invalid-date"));
        assertFalse(ValidationUtil.isValidDate(null));
        assertFalse(ValidationUtil.isValidDate("");
    }
    
    @Test
    public void testValidatePrice() {
        assertTrue(ValidationUtil.isValidPrice(100.0));
        assertTrue(ValidationUtil.isValidPrice(0.0));
        assertFalse(ValidationUtil.isValidPrice(-100.0));
        assertFalse(ValidationUtil.isValidPrice(Double.MAX_VALUE));
    }
    
    @Test
    public void testValidateStock() {
        assertTrue(ValidationUtil.isValidStock(100));
        assertTrue(ValidationUtil.isValidStock(0));
        assertFalse(ValidationUtil.isValidStock(-1));
        assertFalse(ValidationUtil.isValidStock(Integer.MAX_VALUE));
    }
    
    @Test
    public void testValidateSKU() {
        assertTrue(ValidationUtil.isValidSKU("SKU123"));
        assertFalse(ValidationUtil.isValidSKU(""));
        assertFalse(ValidationUtil.isValidSKU(null));
    }
}
