package com.embc.aiblockchain.service;

import com.embc.aiblockchain.dto.OrderDTO;
import com.embc.aiblockchain.dto.PaymentRequestDTO;
import com.embc.aiblockchain.dto.PaymentResponseDTO;
import com.embc.aiblockchain.exception.PaymentProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service for handling payment processing.
 * This is a simplified implementation that simulates payment processing.
 * In a real application, this would integrate with a payment gateway like Stripe, PayPal, etc.
 */
@Slf4j
@Service
public class PaymentService {

    /**
     * Process a payment for an order.
     *
     * @param order the order to process payment for
     * @param paymentRequest payment details
     * @return payment response with status and transaction details
     * @throws PaymentProcessingException if payment processing fails
     */
    @Transactional
    public PaymentResponseDTO processPayment(OrderDTO order, PaymentRequestDTO paymentRequest) {
        log.info("Processing payment for order #{}", order.getOrderNumber());
        
        // Validate payment request
        validatePaymentRequest(paymentRequest);
        
        try {
            // In a real application, this would call a payment gateway API
            // For demo purposes, we'll simulate a successful payment 90% of the time
            boolean isPaymentSuccessful = Math.random() < 0.9;
            
            if (isPaymentSuccessful) {
                String transactionId = generateTransactionId();
                log.info("Payment successful for order #{}. Transaction ID: {}", 
                        order.getOrderNumber(), transactionId);
                
                return PaymentResponseDTO.builder()
                        .success(true)
                        .transactionId(transactionId)
                        .amount(order.getTotal())
                        .currency("USD")
                        .timestamp(LocalDateTime.now())
                        .message("Payment processed successfully")
                        .build();
            } else {
                log.warn("Payment failed for order #{}", order.getOrderNumber());
                throw new PaymentProcessingException("Payment was declined by the payment processor");
            }
        } catch (Exception e) {
            log.error("Error processing payment for order #{}: {}", 
                    order.getOrderNumber(), e.getMessage(), e);
            throw new PaymentProcessingException("Error processing payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Process a refund for an order.
     *
     * @param order the order to refund
     * @param amount the amount to refund (can be partial)
     * @param reason the reason for the refund
     * @return payment response with refund status
     */
    @Transactional
    public PaymentResponseDTO processRefund(OrderDTO order, BigDecimal amount, String reason) {
        log.info("Processing refund for order #{}: {}", order.getOrderNumber(), reason);
        
        try {
            // In a real application, this would call a payment gateway API
            // For demo purposes, we'll simulate a successful refund
            String refundId = "RFND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            
            log.info("Refund processed for order #{}. Refund ID: {}", 
                    order.getOrderNumber(), refundId);
            
            return PaymentResponseDTO.builder()
                    .success(true)
                    .transactionId(refundId)
                    .amount(amount)
                    .currency("USD")
                    .timestamp(LocalDateTime.now())
                    .message("Refund processed successfully")
                    .build();
        } catch (Exception e) {
            log.error("Error processing refund for order #{}: {}", 
                    order.getOrderNumber(), e.getMessage(), e);
            throw new PaymentProcessingException("Error processing refund: " + e.getMessage(), e);
        }
    }
    
    /**
     * Validate payment request data.
     */
    private void validatePaymentRequest(PaymentRequestDTO paymentRequest) {
        if (paymentRequest == null) {
            throw new IllegalArgumentException("Payment request cannot be null");
        }
        
        if (paymentRequest.getPaymentMethod() == null || paymentRequest.getPaymentMethod().trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method is required");
        }
        
        if (paymentRequest.getPaymentToken() == null || paymentRequest.getPaymentToken().trim().isEmpty()) {
            throw new IllegalArgumentException("Payment token is required");
        }
    }
    
    /**
     * Generate a mock transaction ID.
     */
    private String generateTransactionId() {
        return "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }
    
    /**
     * Verify a payment transaction.
     * In a real application, this would verify the payment with the payment gateway.
     */
    public boolean verifyPayment(String transactionId) {
        log.info("Verifying payment with transaction ID: {}", transactionId);
        // In a real app, this would call the payment gateway's verification API
        return true; // Simplified for demo
    }
}
