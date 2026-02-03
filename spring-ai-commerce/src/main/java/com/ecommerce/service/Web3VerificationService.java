package com.ecommerce.service;

import com.ecommerce.utils.BlockchainUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class Web3VerificationService {
    
    @Autowired
    private BlockchainUtil blockchainUtil;
    
    public Map<String, Object> verifyWeb3(Map<String, Object> data) {
        Map<String, Object> results = new HashMap<>();
        
        // Transaction verification
        String txHash = (String) data.get("txHash");
        boolean txValid = blockchainUtil.verifyTransaction(txHash);
        results.put("transaction_valid", txValid);
        
        // Smart contract verification
        String contractAddress = (String) data.get("contractAddress");
        boolean contractValid = blockchainUtil.verifySmartContract(contractAddress);
        results.put("contract_valid", contractValid);
        
        // Token verification
        String tokenAddress = (String) data.get("tokenAddress");
        boolean tokenValid = blockchainUtil.verifyToken(tokenAddress);
        results.put("token_valid", tokenValid);
        
        // Overall status
        boolean verified = txValid && contractValid && tokenValid;
        results.put("verified", verified);
        
        return results;
    }
    
    public Map<String, Object> verifyTransaction(String txHash) {
        return blockchainUtil.getTransactionInfo(txHash);
    }
    
    public Map<String, Object> verifySmartContract(String contractAddress) {
        return blockchainUtil.getContractInfo(contractAddress);
    }
    
    public Map<String, Object> verifyToken(String tokenAddress) {
        return blockchainUtil.getTokenInfo(tokenAddress);
    }
    
    public Map<String, Object> getVerificationStatus(String address) {
        Map<String, Object> results = new HashMap<>();
        
        // Transaction status
        results.put("transaction_status", blockchainUtil.getTransactionStatus(address));
        
        // Contract status
        results.put("contract_status", blockchainUtil.getContractStatus(address));
        
        // Token status
        results.put("token_status", blockchainUtil.getTokenStatus(address));
        
        return results;
    }
    
    public Map<String, Object> getVerificationHistory(String address) {
        return blockchainUtil.getVerificationHistory(address);
    }
    
    public Map<String, Object> getVerificationStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total_transactions", blockchainUtil.getTotalTransactions());
        stats.put("total_contracts", blockchainUtil.getTotalContracts());
        stats.put("total_tokens", blockchainUtil.getTotalTokens());
        return stats;
    }
    
    public Map<String, Object> verifyBatch(List<Map<String, Object>> addresses) {
        Map<String, Object> results = new HashMap<>();
        for (Map<String, Object> addressData : addresses) {
            String address = (String) addressData.get("address");
            Map<String, Object> verification = verifyWeb3(addressData);
            results.put(address, verification);
        }
        return results;
    }
}
