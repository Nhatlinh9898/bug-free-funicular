package com.ecommerce.commerce;

import com.ecommerce.utils.AIIdentityUtil;
import com.ecommerce.utils.FraudDetectionUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
public class PaymentUtil {
    
    @Autowired
    private AIIdentityUtil aiIdentityUtil;
    
    @Autowired
    private FraudDetectionUtil fraudDetectionUtil;
    
    public Map<String, Object> processPayment(String userId, BigDecimal amount, String paymentMethod) {
        Map<String, Object> result = new HashMap<>();
        
        // Verify user identity
        boolean identityVerified = aiIdentityUtil.verifyUser(userId);
        result.put("identity_verified", identityVerified);
        
        if (!identityVerified) {
            result.put("success", false);
            result.put("message", "Identity verification failed");
            return result;
        }
        
        // Detect fraud
        Map<String, Object> fraudResult = fraudDetectionUtil.detectPaymentFraud(userId, amount, paymentMethod);
        boolean isFraud = (boolean) fraudResult.get("is_fraud");
        result.put("fraud_detected", isFraud);
        
        if (isFraud) {
            result.put("success", false);
            result.put("message", "Potential fraud detected");
            return result;
        }
        
        // Process payment using AI optimization
        String optimizedMethod = aiIdentityUtil.optimizePaymentMethod(userId, amount, paymentMethod);
        result.put("optimized_method", optimizedMethod);
        
        // Calculate processing time
        double processingTime = aiIdentityUtil.estimatePaymentProcessingTime(amount, optimizedMethod);
        result.put("processing_time", processingTime);
        
        // Generate payment confirmation
        String confirmation = aiIdentityUtil.generatePaymentConfirmation(userId, amount, optimizedMethod);
        result.put("confirmation", confirmation);
        
        // Track payment
        aiIdentityUtil.trackPayment(userId, amount, optimizedMethod);
        
        result.put("success", true);
        result.put("message", "Payment processed successfully");
        
        return result;
    }
    
    public Map<String, Object> refundPayment(String paymentId, BigDecimal amount) {
        Map<String, Object> result = new HashMap<>();
        
        // Verify refund eligibility
        boolean eligible = aiIdentityUtil.verifyRefundEligibility(paymentId, amount);
        result.put("eligible", eligible);
        
        if (!eligible) {
            result.put("success", false);
            result.put("message", "Refund not eligible");
            return result;
        }
        
        // Process refund
        String refundConfirmation = aiIdentityUtil.processRefund(paymentId, amount);
        result.put("confirmation", refundConfirmation);
        
        // Track refund
        aiIdentityUtil.trackRefund(paymentId, amount);
        
        result.put("success", true);
        result.put("message", "Refund processed successfully");
        
        return result;
    }
    
    public Map<String, Object> analyzePaymentPattern(String userId) {
        Map<String, Object> result = new HashMap<>();
        
        // Get payment history
        Map<String, Object> paymentHistory = aiIdentityUtil.getPaymentHistory(userId);
        result.put("payment_history", paymentHistory);
        
        // Analyze spending patterns
        Map<String, Object> spendingPatterns = aiIdentityUtil.analyzeSpendingPatterns(userId);
        result.put("spending_patterns", spendingPatterns);
        
        // Predict future spending
        Map<String, Object> predictions = aiIdentityUtil.predictFutureSpending(userId);
        result.put("predictions", predictions);
        
        // Get risk assessment
        double riskScore = fraudDetectionUtil.getPaymentRiskScore(userId);
        result.put("risk_score", riskScore);
        
        return result;
    }
    
    public Map<String, Object> optimizePaymentMethod(String userId, BigDecimal amount, String currentMethod) {
        Map<String, Object> result = new HashMap<>();
        
        // Get optimized method
        String optimizedMethod = aiIdentityUtil.optimizePaymentMethod(userId, amount, currentMethod);
        result.put("optimized_method", optimizedMethod);
        
        // Get optimization reasons
        Map<String, Object> reasons = aiIdentityUtil.getOptimizationReasons(userId, amount, optimizedMethod);
        result.put("reasons", reasons);
        
        // Get estimated savings
        BigDecimal estimatedSavings = aiIdentityUtil.calculateEstimatedSavings(userId, amount, optimizedMethod);
        result.put("estimated_savings", estimatedSavings);
        
        return result;
    }
    
    public Map<String, Object> getPaymentStatus(String paymentId) {
        Map<String, Object> result = new HashMap<>();
        
        // Get payment details
        Map<String, Object> paymentDetails = aiIdentityUtil.getPaymentDetails(paymentId);
        result.putAll(paymentDetails);
        
        // Get verification status
        boolean verified = aiIdentityUtil.isPaymentVerified(paymentId);
        result.put("verified", verified);
        
        // Get fraud status
        boolean isFraud = fraudDetectionUtil.isPaymentFraud(paymentId);
        result.put("is_fraud", isFraud);
        
        return result;
    }
}
