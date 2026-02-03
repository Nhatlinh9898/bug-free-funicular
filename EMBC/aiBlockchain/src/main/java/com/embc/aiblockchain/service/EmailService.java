package com.embc.aiblockchain.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import com.embc.aiblockchain.dto.OrderDTO;
import java.util.Map;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Service for sending emails.
 */
@Service
public class EmailService {

    private final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;

    @Autowired
    public EmailService(JavaMailSender javaMailSender, TemplateEngine templateEngine) {
        this.javaMailSender = javaMailSender;
        this.templateEngine = templateEngine;
    }

    /**
     * Send a simple email.
     *
     * @param to      the recipient email address
     * @param subject the email subject
     * @param content the email content (can be HTML)
     * @param isHtml  whether the content is HTML
     */
    @Async
    public void sendEmail(String to, String subject, String content, boolean isHtml) {
        log.debug("Sending email to {} with subject '{}' and content={}", to, subject, content);

        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        try {
            MimeMessageHelper message = new MimeMessageHelper(mimeMessage, false, StandardCharsets.UTF_8.name());
            message.setTo(to);
            message.setFrom("noreply@aiblockchain.com");
            message.setSubject(subject);
            message.setText(content, isHtml);
            javaMailSender.send(mimeMessage);
            log.debug("Sent email to {}", to);
        } catch (MessagingException e) {
            log.warn("Email could not be sent to {}: {}", to, e.getMessage());
        }
    }

    /**
     * Send an email using a Thymeleaf template.
     *
     * @param to           the recipient email address
     * @param subject      the email subject
     * @param templateName the name of the Thymeleaf template (without .html)
     * @param variables    the variables to be used in the template
     */
    @Async
    public void sendEmailFromTemplate(String to, String subject, String templateName, Map<String, Object> variables) {
        Context context = new Context();
        context.setVariables(variables);
        String content = templateEngine.process("email/" + templateName, context);
        sendEmail(to, subject, content, true);
    }

    /**
     * Send an activation email.
     *
     * @param to      the recipient email address
     * @param name    the recipient's name
     * @param baseUrl the base URL of the application
     * @param key     the activation key
     */
    @Async
    public void sendActivationEmail(String to, String name, String baseUrl, String key) {
        log.debug("Sending activation email to '{}'", to);
        Map<String, Object> variables = Map.of(
                "name", name,
                "baseUrl", baseUrl,
                "key", key
        );
        sendEmailFromTemplate(to, "Activate your account", "activation-email", variables);
    }

    /**
     * Send a password reset email.
     *
     * @param to      the recipient email address
     * @param name    the recipient's name
     * @param baseUrl the base URL of the application
     * @param token   the password reset token
     */
    @Async
    public void sendPasswordResetEmail(String to, String name, String baseUrl, String token) {
        log.debug("Sending password reset email to '{}'", to);
        Map<String, Object> variables = Map.of(
                "name", name,
                "baseUrl", baseUrl,
                "token", token
        );
        sendEmailFromTemplate(to, "Reset your password", "password-reset-email", variables);
    }

    /**
     * Send an email notification for a new model purchase.
     *
     * @param to            the recipient email address
     * @param buyerName     the buyer's name
     * @param modelName     the name of the purchased model
     * @param transactionId the transaction ID
     * @param amount        the purchase amount
     */
    @Async
    public void sendPurchaseConfirmationEmail(String to, String buyerName, String modelName, String transactionId, String amount) {
        log.debug("Sending purchase confirmation email to '{}'", to);
        Map<String, Object> variables = Map.of(
                "name", buyerName,
                "modelName", modelName,
                "transactionId", transactionId,
                "amount", amount
        );
        sendEmailFromTemplate(to, "Purchase Confirmation - " + modelName, "purchase-confirmation-email", variables);
    }

    /**
     * Send an email notification to the model owner about a new sale.
     *
     * @param to               the recipient email address
     * @param ownerName        the owner's name
     * @param modelName        the name of the sold model
     * @param buyerEmail       the buyer's email
     * @param transactionId    the transaction ID
     * @param amount           the sale amount
     * @param platformFee      the platform fee
     * @param amountAfterFees  the amount after deducting fees
     */
    @Async
    public void sendNewSaleNotificationEmail(String to, String ownerName, String modelName, String buyerEmail,
                                           String transactionId, String amount, String platformFee, String amountAfterFees) {
        log.debug("Sending new sale notification email to '{}'", to);
        Map<String, Object> variables = Map.of(
                "name", ownerName,
                "modelName", modelName,
                "buyerEmail", buyerEmail,
                "transactionId", transactionId,
                "amount", amount,
                "platformFee", platformFee,
                "amountAfterFees", amountAfterFees
        );
        sendEmailFromTemplate(to, "New Sale - " + modelName, "new-sale-notification-email", variables);
    }
    
    /**
     * Send an order confirmation email to the customer.
     *
     * @param to           the customer's email address
     * @param customerName the customer's name
     * @param order        the order details
     */
    @Async
    public void sendOrderConfirmationEmail(String to, String customerName, OrderDTO order) {
        log.debug("Sending order confirmation email to '{}' for order #{}", to, order.getOrderNumber());
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy HH:mm");
        String orderDate = order.getCreatedAt().format(formatter);
        String estimatedDeliveryDate = order.getCreatedAt().plusDays(3).format(
            DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy", Locale.ENGLISH)
        );
        
        Map<String, Object> variables = Map.of(
            "customerName", customerName,
            "orderNumber", order.getOrderNumber(),
            "orderDate", orderDate,
            "estimatedDeliveryDate", estimatedDeliveryDate,
            "shippingAddress", order.getShippingAddress(),
            "billingAddress", order.getBillingAddress(),
            "paymentMethod", order.getPaymentMethod(),
            "subtotal", String.format("$%.2f", order.getSubtotal()),
            "shippingCost", String.format("$%.2f", order.getShippingCost()),
            "taxAmount", String.format("$%.2f", order.getTaxAmount()),
            "total", String.format("$%.2f", order.getTotal()),
            "items", order.getItems()
        );
        
        sendEmailFromTemplate(to, "Order Confirmation #" + order.getOrderNumber(), "order-confirmation-email", variables);
    }
    
    /**
     * Send an order status update email to the customer.
     *
     * @param to           the customer's email address
     * @param customerName the customer's name
     * @param orderNumber  the order number
     * @param status       the new order status
     * @param message      an optional message to include in the email
     */
    @Async
    public void sendOrderStatusUpdateEmail(String to, String customerName, String orderNumber, 
                                         String status, String message) {
        log.debug("Sending order status update email to '{}' for order #{}", to, orderNumber);
        
        Map<String, Object> variables = Map.of(
            "customerName", customerName,
            "orderNumber", orderNumber,
            "status", status,
            "message", message != null ? message : ""
        );
        
        sendEmailFromTemplate(to, "Order Update: " + status + " - #" + orderNumber, 
            "order-status-update-email", variables);
    }
    
    /**
     * Send a shipping confirmation email to the customer.
     *
     * @param to             the customer's email address
     * @param customerName   the customer's name
     * @param orderNumber    the order number
     * @param trackingNumber the tracking number
     * @param carrier        the shipping carrier
     * @param trackingUrl    the tracking URL (optional)
     * @param estimatedDeliveryDate the estimated delivery date (optional)
     */
    @Async
    public void sendShippingConfirmationEmail(String to, String customerName, String orderNumber,
                                            String trackingNumber, String carrier, 
                                            String trackingUrl, String estimatedDeliveryDate) {
        log.debug("Sending shipping confirmation email to '{}' for order #{}", to, orderNumber);
        
        Map<String, Object> variables = Map.of(
            "customerName", customerName,
            "orderNumber", orderNumber,
            "trackingNumber", trackingNumber,
            "carrier", carrier,
            "trackingUrl", trackingUrl != null ? trackingUrl : "#",
            "estimatedDeliveryDate", estimatedDeliveryDate != null ? estimatedDeliveryDate : ""
        );
        
        sendEmailFromTemplate(to, "Your Order #" + orderNumber + " Has Shipped!", 
            "shipping-confirmation-email", variables);
    }
}
