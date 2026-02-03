package com.ecommerce.utils;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class EmailUtilTest {
    
    @Autowired
    private EmailUtil emailUtil;
    
    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_SUBJECT = "Test Subject";
    private static final String TEST_CONTENT = "Test Content";
    
    @Test
    public void testSendSimpleEmail() {
        boolean result = emailUtil.sendSimpleEmail(TEST_EMAIL, TEST_SUBJECT, TEST_CONTENT);
        assertTrue(result);
    }
    
    @Test
    public void testSendHtmlEmail() {
        boolean result = emailUtil.sendHtmlEmail(TEST_EMAIL, TEST_SUBJECT, TEST_CONTENT);
        assertTrue(result);
    }
    
    @Test
    public void testSendEmailWithAttachment() throws Exception {
        File attachment = new File("src/test/resources/test.pdf");
        boolean result = emailUtil.sendEmailWithAttachment(
            TEST_EMAIL,
            TEST_SUBJECT,
            TEST_CONTENT,
            attachment
        );
        assertTrue(result);
    }
    
    @Test
    public void testSendVerificationEmail() {
        String token = "test-token";
        boolean result = emailUtil.sendVerificationEmail(TEST_EMAIL, token);
        assertTrue(result);
    }
    
    @Test
    public void testSendPasswordResetEmail() {
        String token = "test-token";
        boolean result = emailUtil.sendPasswordResetEmail(TEST_EMAIL, token);
        assertTrue(result);
    }
    
    @Test
    public void testSendOrderConfirmationEmail() {
        String orderId = "123";
        double total = 100.0;
        boolean result = emailUtil.sendOrderConfirmationEmail(TEST_EMAIL, orderId, total);
        assertTrue(result);
    }
    
    @Test
    public void testSendInvoiceEmail() {
        String invoiceId = "INV123";
        double amount = 100.0;
        boolean result = emailUtil.sendInvoiceEmail(TEST_EMAIL, invoiceId, amount);
        assertTrue(result);
    }
    
    @Test
    public void testSendNotificationEmail() {
        String message = "Test notification";
        boolean result = emailUtil.sendNotificationEmail(TEST_EMAIL, message);
        assertTrue(result);
    }
    
    @Test
    public void testSendMarketingEmail() {
        String campaignName = "Summer Sale";
        boolean result = emailUtil.sendMarketingEmail(TEST_EMAIL, campaignName);
        assertTrue(result);
    }
}
