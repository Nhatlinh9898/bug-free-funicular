package com.embc.aiblockchain.service.helper;

import com.embc.aiblockchain.config.properties.EmailProperties;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper class for sending common email templates.
 */
@Component
public class EmailServiceHelper {

    private final EmailService emailService;
    private final EmailProperties emailProperties;

    @Autowired
    public EmailServiceHelper(EmailService emailService, EmailProperties emailProperties) {
        this.emailService = emailService;
        this.emailProperties = emailProperties;
    }

    /**
     * Sends an account activation email.
     *
     * @param user the user to send the activation email to
     * @param activationKey the activation key
     */
    public void sendActivationEmail(User user, String activationKey) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", user.getName() != null ? user.getName() : user.getUsername());
        variables.put("baseUrl", emailProperties.getBaseUrl());
        variables.put("key", activationKey);
        
        emailService.sendEmailFromTemplate(
            user.getEmail(),
            "Activate your account",
            "activation-email",
            variables
        );
    }

    /**
     * Sends a password reset email.
     *
     * @param user the user to send the password reset email to
     * @param resetToken the password reset token
     */
    public void sendPasswordResetEmail(User user, String resetToken) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", user.getName() != null ? user.getName() : user.getUsername());
        variables.put("baseUrl", emailProperties.getBaseUrl());
        variables.put("token", resetToken);
        
        emailService.sendEmailFromTemplate(
            user.getEmail(),
            "Reset your password",
            "password-reset-email",
            variables
        );
    }

    /**
     * Sends a purchase confirmation email to the buyer.
     *
     * @param buyer the buyer user
     * @param modelName the name of the purchased model
     * @param transactionId the transaction ID
     * @param amount the purchase amount
     */
    public void sendPurchaseConfirmationEmail(User buyer, String modelName, String transactionId, String amount) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", buyer.getName() != null ? buyer.getName() : buyer.getUsername());
        variables.put("modelName", modelName);
        variables.put("transactionId", transactionId);
        variables.put("amount", amount);
        variables.put("baseUrl", emailProperties.getBaseUrl());
        
        emailService.sendEmailFromTemplate(
            buyer.getEmail(),
            "Purchase Confirmation - " + modelName,
            "purchase-confirmation-email",
            variables
        );
    }

    /**
     * Sends a new sale notification email to the model owner.
     *
     * @param owner the model owner
     * @param modelName the name of the sold model
     * @param buyerEmail the buyer's email
     * @param transactionId the transaction ID
     * @param amount the sale amount
     * @param platformFee the platform fee
     * @param amountAfterFees the amount after deducting fees
     */
    public void sendNewSaleNotificationEmail(User owner, String modelName, String buyerEmail,
                                           String transactionId, String amount, 
                                           String platformFee, String amountAfterFees) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", owner.getName() != null ? owner.getName() : owner.getUsername());
        variables.put("modelName", modelName);
        variables.put("buyerEmail", buyerEmail);
        variables.put("transactionId", transactionId);
        variables.put("amount", amount);
        variables.put("platformFee", platformFee);
        variables.put("amountAfterFees", amountAfterFees);
        variables.put("baseUrl", emailProperties.getBaseUrl());
        
        emailService.sendEmailFromTemplate(
            owner.getEmail(),
            "New Sale - " + modelName,
            "new-sale-notification-email",
            variables
        );
    }
}
