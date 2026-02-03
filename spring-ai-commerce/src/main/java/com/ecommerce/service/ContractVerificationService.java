package com.ecommerce.service;

import com.ecommerce.utils.AIIdentityUtil;
import com.ecommerce.utils.BlockchainUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Service
public class ContractVerificationService {
    
    @Autowired
    private AIIdentityUtil aiIdentityUtil;
    
    @Autowired
    private BlockchainUtil blockchainUtil;
    
    public Map<String, Object> verifyContract(MultipartFile document, String metadata) {
        Map<String, Object> results = new HashMap<>();
        
        // Document authenticity
        boolean authentic = aiIdentityUtil.verifyDocumentAuthenticity(document);
        results.put("authentic", authentic);
        
        // Terms verification
        boolean validTerms = aiIdentityUtil.verifyContractTerms(document);
        results.put("valid_terms", validTerms);
        
        // Compliance verification
        boolean compliant = aiIdentityUtil.verifyContractCompliance(document);
        results.put("compliant", compliant);
        
        // Blockchain verification
        String contractHash = blockchainUtil.generateBlockHash(document.toString(), "");
        boolean blockchainVerified = blockchainUtil.verifySmartContract(contractHash);
        results.put("blockchain_verified", blockchainVerified);
        
        // Overall status
        boolean verified = authentic && validTerms && compliant && blockchainVerified;
        results.put("verified", verified);
        
        return results;
    }
    
    public Map<String, Object> verifyAuthenticity(MultipartFile document) {
        return aiIdentityUtil.verifyDocumentAuthenticity(document);
    }
    
    public Map<String, Object> verifyTerms(MultipartFile document) {
        return aiIdentityUtil.verifyContractTerms(document);
    }
    
    public Map<String, Object> verifyCompliance(MultipartFile document) {
        return aiIdentityUtil.verifyContractCompliance(document);
    }
    
    public Map<String, Object> getVerificationStatus(String contractId) {
        return aiIdentityUtil.getContractStatus(contractId);
    }
    
    public Map<String, Object> getVerificationHistory(String contractId) {
        return aiIdentityUtil.getContractHistory(contractId);
    }
    
    public Map<String, Object> getVerificationStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total_verifications", aiIdentityUtil.getTotalContractVerifications());
        stats.put("success_rate", aiIdentityUtil.getContractSuccessRate());
        stats.put("average_time", aiIdentityUtil.getContractAverageTime());
        return stats;
    }
    
    public Map<String, Object> verifyBatch(MultipartFile[] documents) {
        Map<String, Object> results = new HashMap<>();
        for (MultipartFile document : documents) {
            String contractId = blockchainUtil.generateContractId(document);
            Map<String, Object> verification = verifyContract(document, "");
            results.put(contractId, verification);
        }
        return results;
    }
}
