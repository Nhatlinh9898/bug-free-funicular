package com.ecommerce.service;

import com.ecommerce.utils.AIIdentityUtil;
import com.ecommerce.utils.BlockchainUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Service
public class CertificateVerificationService {
    
    @Autowired
    private AIIdentityUtil aiIdentityUtil;
    
    @Autowired
    private BlockchainUtil blockchainUtil;
    
    public Map<String, Object> verifyCertificate(MultipartFile document, String metadata) {
        Map<String, Object> results = new HashMap<>();
        
        // Document authenticity
        boolean authentic = aiIdentityUtil.verifyDocumentAuthenticity(document);
        results.put("authentic", authentic);
        
        // Institution verification
        boolean validInstitution = aiIdentityUtil.verifyInstitution(document);
        results.put("valid_institution", validInstitution);
        
        // Blockchain verification
        String documentHash = blockchainUtil.generateBlockHash(document.toString(), "");
        boolean blockchainVerified = blockchainUtil.verifyChain(documentHash);
        results.put("blockchain_verified", blockchainVerified);
        
        // Overall status
        boolean verified = authentic && validInstitution && blockchainVerified;
        results.put("verified", verified);
        
        return results;
    }
    
    public Map<String, Object> verifyAuthenticity(MultipartFile document) {
        return aiIdentityUtil.verifyDocumentAuthenticity(document);
    }
    
    public Map<String, Object> verifyInstitution(MultipartFile document) {
        return aiIdentityUtil.verifyInstitution(document);
    }
    
    public Map<String, Object> getVerificationStatus(String certificateId) {
        return aiIdentityUtil.getCertificateStatus(certificateId);
    }
    
    public Map<String, Object> getVerificationHistory(String userId) {
        return aiIdentityUtil.getCertificateHistory(userId);
    }
    
    public Map<String, Object> getVerificationStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total_verifications", aiIdentityUtil.getTotalCertificateVerifications());
        stats.put("success_rate", aiIdentityUtil.getCertificateSuccessRate());
        stats.put("average_time", aiIdentityUtil.getCertificateAverageTime());
        return stats;
    }
    
    public Map<String, Object> verifyBatch(MultipartFile[] documents) {
        Map<String, Object> results = new HashMap<>();
        for (MultipartFile document : documents) {
            String documentId = blockchainUtil.generateDocumentId(document);
            Map<String, Object> verification = verifyCertificate(document, "");
            results.put(documentId, verification);
        }
        return results;
    }
}
