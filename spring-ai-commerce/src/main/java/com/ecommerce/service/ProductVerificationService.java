package com.ecommerce.service;

import com.ecommerce.utils.AIIdentityUtil;
import com.ecommerce.utils.BlockchainUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Service
public class ProductVerificationService {
    
    @Autowired
    private AIIdentityUtil aiIdentityUtil;
    
    @Autowired
    private BlockchainUtil blockchainUtil;
    
    public Map<String, Object> verifyProduct(MultipartFile image, String metadata) {
        Map<String, Object> results = new HashMap<>();
        
        // Authenticity verification
        boolean authentic = aiIdentityUtil.verifyProductAuthenticity(image);
        results.put("authentic", authentic);
        
        // Origin verification
        String origin = aiIdentityUtil.verifyProductOrigin(image);
        results.put("origin", origin);
        
        // Quality verification
        double qualityScore = aiIdentityUtil.verifyProductQuality(image);
        results.put("quality_score", qualityScore);
        
        // Blockchain verification
        String productHash = blockchainUtil.generateBlockHash(image.toString(), "");
        boolean blockchainVerified = blockchainUtil.verifyChain(productHash);
        results.put("blockchain_verified", blockchainVerified);
        
        // Overall status
        boolean verified = authentic && blockchainVerified;
        results.put("verified", verified);
        
        return results;
    }
    
    public Map<String, Object> verifyAuthenticity(MultipartFile image) {
        return aiIdentityUtil.verifyProductAuthenticity(image);
    }
    
    public Map<String, Object> verifyOrigin(MultipartFile image) {
        return aiIdentityUtil.verifyProductOrigin(image);
    }
    
    public Map<String, Object> verifyQuality(MultipartFile image) {
        return aiIdentityUtil.verifyProductQuality(image);
    }
    
    public Map<String, Object> getVerificationStatus(String productId) {
        return aiIdentityUtil.getProductStatus(productId);
    }
    
    public Map<String, Object> getVerificationHistory(String productId) {
        return aiIdentityUtil.getProductHistory(productId);
    }
    
    public Map<String, Object> getVerificationStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total_verifications", aiIdentityUtil.getTotalProductVerifications());
        stats.put("success_rate", aiIdentityUtil.getProductSuccessRate());
        stats.put("average_time", aiIdentityUtil.getProductAverageTime());
        return stats;
    }
    
    public Map<String, Object> verifyBatch(MultipartFile[] images) {
        Map<String, Object> results = new HashMap<>();
        for (MultipartFile image : images) {
            String productId = blockchainUtil.generateProductId(image);
            Map<String, Object> verification = verifyProduct(image, "");
            results.put(productId, verification);
        }
        return results;
    }
}
