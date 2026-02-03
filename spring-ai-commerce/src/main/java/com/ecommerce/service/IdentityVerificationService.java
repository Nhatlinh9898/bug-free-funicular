package com.ecommerce.service;

import com.ecommerce.utils.AIIdentityUtil;
import com.ecommerce.utils.BlockchainUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Service
public class IdentityVerificationService {
    
    @Autowired
    private AIIdentityUtil aiIdentityUtil;
    
    @Autowired
    private BlockchainUtil blockchainUtil;
    
    public Map<String, Object> verifyIdentity(MultipartFile document, MultipartFile faceImage, String metadata) {
        Map<String, Object> results = new HashMap<>();
        
        // Document verification
        boolean documentValid = aiIdentityUtil.verifyDocument(document);
        results.put("document_valid", documentValid);
        
        // Face verification
        boolean faceMatch = aiIdentityUtil.verifyFace(faceImage);
        results.put("face_match", faceMatch);
        
        // Liveness detection
        boolean isLive = aiIdentityUtil.detectLiveness(faceImage);
        results.put("is_live", isLive);
        
        // Blockchain verification
        String documentHash = blockchainUtil.generateBlockHash(document.toString(), "");
        String faceHash = blockchainUtil.generateBlockHash(faceImage.toString(), "");
        results.put("document_hash", documentHash);
        results.put("face_hash", faceHash);
        
        // Overall status
        boolean verified = documentValid && faceMatch && isLive;
        results.put("verified", verified);
        
        return results;
    }
    
    public Map<String, Object> verifyLiveness(MultipartFile video) {
        return aiIdentityUtil.detectLiveness(video);
    }
    
    public Map<String, Object> verifyDocument(MultipartFile document) {
        return aiIdentityUtil.verifyDocument(document);
    }
    
    public Map<String, Object> verifyFace(MultipartFile image) {
        return aiIdentityUtil.verifyFace(image);
    }
    
    public Map<String, Object> getVerificationStatus(String userId) {
        return aiIdentityUtil.getVerificationStatus(userId);
    }
    
    public Map<String, Object> getVerificationHistory(String userId) {
        return aiIdentityUtil.getVerificationHistory(userId);
    }
    
    public Map<String, Object> getVerificationStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total_verifications", aiIdentityUtil.getTotalVerifications());
        stats.put("success_rate", aiIdentityUtil.getSuccessRate());
        stats.put("average_time", aiIdentityUtil.getAverageTime());
        return stats;
    }
}
