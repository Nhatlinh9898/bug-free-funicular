package com.embc.aiblockchain.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.spring5.SpringTemplateEngine;

import javax.mail.internet.MimeMessage;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender javaMailSender;

    @Mock
    private SpringTemplateEngine templateEngine;

    @Mock
    private MimeMessage mimeMessage;

    @Captor
    private ArgumentCaptor<MimeMessage> messageCaptor;

    private EmailService emailService;

    @BeforeEach
    void setUp() {
        when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);
        emailService = new EmailService(javaMailSender, templateEngine);
    }

    @Test
    void sendEmail_ShouldSendEmailSuccessfully() throws Exception {
        // Given
        String to = "test@example.com";
        String subject = "Test Subject";
        String content = "Test Content";

        // When
        emailService.sendEmail(to, subject, content, false);

        // Then
        verify(javaMailSender).send(messageCaptor.capture());
        // Additional assertions can be added if needed
    }

    @Test
    void sendEmailFromTemplate_ShouldProcessTemplateAndSendEmail() {
        // Given
        String to = "test@example.com";
        String subject = "Test Template";
        String templateName = "test-template";
        Map<String, Object> variables = Map.of("key", "value");

        when(templateEngine.process(eq("email/" + templateName), any())).thenReturn("Processed Template");

        // When
        emailService.sendEmailFromTemplate(to, subject, templateName, variables);

        // Then
        verify(templateEngine).process(eq("email/" + templateName), any());
        verify(javaMailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendActivationEmail_ShouldSendWithCorrectParameters() {
        // Given
        String to = "user@example.com";
        String name = "Test User";
        String baseUrl = "http://localhost:8080";
        String key = "activation-key";

        when(templateEngine.process(eq("email/activation-email"), any())).thenReturn("Processed Template");

        // When
        emailService.sendActivationEmail(to, name, baseUrl, key);

        // Then
        verify(templateEngine).process(eq("email/activation-email"), any());
        verify(javaMailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendPasswordResetEmail_ShouldSendWithCorrectParameters() {
        // Given
        String to = "user@example.com";
        String name = "Test User";
        String baseUrl = "http://localhost:8080";
        String token = "reset-token";

        when(templateEngine.process(eq("email/password-reset-email"), any())).thenReturn("Processed Template");

        // When
        emailService.sendPasswordResetEmail(to, name, baseUrl, token);
        // Then
        verify(templateEngine).process(eq("email/password-reset-email"), any());
        verify(javaMailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendPurchaseConfirmationEmail_ShouldSendWithCorrectParameters() {
        // Given
        String to = "buyer@example.com";
        String buyerName = "Buyer Name";
        String modelName = "Test Model";
        String transactionId = "tx-12345";
        String amount = "1.5";

        when(templateEngine.process(eq("email/purchase-confirmation-email"), any())).thenReturn("Processed Template");

        // When
        emailService.sendPurchaseConfirmationEmail(to, buyerName, modelName, transactionId, amount);
        // Then
        verify(templateEngine).process(eq("email/purchase-confirmation-email"), any());
        verify(javaMailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendNewSaleNotificationEmail_ShouldSendWithCorrectParameters() {
        // Given
        String to = "seller@example.com";
        String ownerName = "Seller Name";
        String modelName = "Test Model";
        String buyerEmail = "buyer@example.com";
        String transactionId = "tx-12345";
        String amount = "1.5";
        String platformFee = "0.15";
        String amountAfterFees = "1.35";

        when(templateEngine.process(eq("email/new-sale-notification-email"), any())).thenReturn("Processed Template");

        // When
        emailService.sendNewSaleNotificationEmail(to, ownerName, modelName, buyerEmail, transactionId, amount, platformFee, amountAfterFees);
        // Then
        verify(templateEngine).process(eq("email/new-sale-notification-email"), any());
        verify(javaMailSender).send(any(MimeMessage.class));
    }
}
