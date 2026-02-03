package com.ecommerce.service;

import com.ecommerce.utils.AIIdentityUtil;
import com.ecommerce.utils.BlockchainUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TransactionVerificationService {
    
    @Autowired
    private AIIdentityUtil aiIdentityUtil;
    
    @Autowired
    private BlockchainUtil blockchainUtil;
    
    public Map<String, Object> verifyTransaction(Map<String, Object> transaction) {
        Map<String, Object> results = new HashMap<>();
        
        // Fraud detection
        boolean isFraud = aiIdentityUtil.detectFraud(transaction);
        results.put("is_fraud", isFraud);
        
        // Risk assessment
        double riskScore = aiIdentityUtil.assessRisk(transaction);
        results.put("risk_score", riskScore);
        
        // Blockchain verification
        String transactionHash = blockchainUtil.generateTransactionHash(transaction);
        boolean blockchainVerified = blockchainUtil.verifyTransaction(transactionHash);
        results.put("blockchain_verified", blockchainVerified);
        
        // Overall status
        boolean verified = !isFraud && blockchainVerified;
        results.put("verified", verified);
        
        return results;
    }
    
    public Map<String, Object> detectFraud(Map<String, Object> transaction) {
        return aiIdentityUtil.detectFraud(transaction);
    }
    
    public Map<String, Object> assessRisk(Map<String, Object> transaction) {
        return aiIdentityUtil.assessRisk(transaction);
    }
    
    public Map<String, Object> getVerificationStatus(String transactionId) {
        return aiIdentityUtil.getTransactionStatus(transactionId);
    }
    
    public Map<String, Object> getVerificationHistory(String userId) {
        return aiIdentityUtil.getTransactionHistory(userId);
    }
    
    public Map<String, Object> getVerificationStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total_verifications", aiIdentityUtil.getTotalTransactionVerifications());
        stats.put("success_rate", aiIdentityUtil.getTransactionSuccessRate());
        stats.put("average_time", aiIdentityUtil.getTransactionAverageTime());
        return stats;
    }
    
    public Map<String, Object> verifyBatch(List<Map<String, Object>> transactions) {
        Map<String, Object> results = new HashMap<>();
        for (Map<String, Object> transaction : transactions) {
            String transactionId = blockchainUtil.generateTransactionId(transaction);
            Map<String, Object> verification = verifyTransaction(transaction);
            results.put(transactionId, verification);
        }
        return results;
    }
}
