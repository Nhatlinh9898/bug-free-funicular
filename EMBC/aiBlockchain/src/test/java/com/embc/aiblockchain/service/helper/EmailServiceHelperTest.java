package com.embc.aiblockchain.service.helper;

import com.embc.aiblockchain.config.properties.EmailProperties;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailServiceHelperTest {

    @Mock
    private EmailService emailService;

    @Mock
    private EmailProperties emailProperties;

    @Captor
    private ArgumentCaptor<String> toCaptor;

    @Captor
    private ArgumentCaptor<String> subjectCaptor;

    @Captor
    private ArgumentCaptor<String> templateNameCaptor;

    @Captor
    private ArgumentCaptor<Map<String, Object>> variablesCaptor;

    private EmailServiceHelper emailServiceHelper;

    @BeforeEach
    void setUp() {
        when(emailProperties.getBaseUrl()).thenReturn("http://localhost:8080");
        emailServiceHelper = new EmailServiceHelper(emailService, emailProperties);
    }

    @Test
    void sendActivationEmail_ShouldCallEmailServiceWithCorrectParameters() {
        // Given
        User user = new User();
        user.setEmail("test@example.com");
        user.setUsername("testuser");
        String activationKey = "test-activation-key";

        // When
        emailServiceHelper.sendActivationEmail(user, activationKey);

        // Then
        verify(emailService).sendEmailFromTemplate(
            eq(user.getEmail()),
            eq("Activate your account"),
            eq("activation-email"),
            any(Map.class)
        );
    }

    @Test
    void sendPasswordResetEmail_ShouldCallEmailServiceWithCorrectParameters() {
        // Given
        User user = new User();
        user.setEmail("test@example.com");
        user.setUsername("testuser");
        String resetToken = "test-reset-token";

        // When
        emailServiceHelper.sendPasswordResetEmail(user, resetToken);

        // Then
        verify(emailService).sendEmailFromTemplate(
            eq(user.getEmail()),
            eq("Reset your password"),
            eq("password-reset-email"),
            any(Map.class)
        );
    }

    @Test
    void sendPurchaseConfirmationEmail_ShouldCallEmailServiceWithCorrectParameters() {
        // Given
        User buyer = new User();
        buyer.setEmail("buyer@example.com");
        buyer.setUsername("buyer");
        String modelName = "Test Model";
        String transactionId = "tx-12345";
        String amount = "1.5";

        // When
        emailServiceHelper.sendPurchaseConfirmationEmail(buyer, modelName, transactionId, amount);

        // Then
        verify(emailService).sendEmailFromTemplate(
            eq(buyer.getEmail()),
            eq("Purchase Confirmation - " + modelName),
            eq("purchase-confirmation-email"),
            any(Map.class)
        );
    }

    @Test
    void sendNewSaleNotificationEmail_ShouldCallEmailServiceWithCorrectParameters() {
        // Given
        User owner = new User();
        owner.setEmail("owner@example.com");
        owner.setUsername("owner");
        String modelName = "Test Model";
        String buyerEmail = "buyer@example.com";
        String transactionId = "tx-12345";
        String amount = "1.5";
        String platformFee = "0.15";
        String amountAfterFees = "1.35";

        // When
        emailServiceHelper.sendNewSaleNotificationEmail(
            owner, modelName, buyerEmail, transactionId, amount, platformFee, amountAfterFees);

        // Then
        verify(emailService).sendEmailFromTemplate(
            eq(owner.getEmail()),
            eq("New Sale - " + modelName),
            eq("new-sale-notification-email"),
            any(Map.class)
        );
    }
}
