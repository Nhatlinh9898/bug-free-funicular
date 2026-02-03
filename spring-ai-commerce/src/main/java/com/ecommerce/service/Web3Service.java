package com.ecommerce.service;

import com.ecommerce.commerce_ai.Web3AI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class Web3Service {
    
    @Autowired
    private Web3AI web3AI;
    
    public Object analyzeTransactionSecurity(Object transactionData) {
        // Analyze transaction security
        return web3AI.analyzeTransactionSecurity(transactionData);
    }
    
    public Object optimizeGasUsage(Object transactionData) {
        // Optimize gas usage
        return web3AI.optimizeGasUsage(transactionData);
    }
    
    public Object analyzeNetworkHealth(Object networkData) {
        // Analyze network health
        return web3AI.analyzeNetworkHealth(networkData);
    }
    
    public Object calculateSecurityScore(Object securityData) {
        // Calculate security score
        return web3AI.calculateSecurityScore(securityData);
    }
    
    public Object calculateGasOptimization(Object gasData) {
        // Calculate gas optimization
        return web3AI.calculateGasOptimization(gasData);
    }
    
    public Object getWeb3Analytics() {
        // Get Web3 analytics
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("transactionMetrics", web3AI.getTransactionMetrics());
        analytics.put("securityMetrics", web3AI.getSecurityMetrics());
        analytics.put("gasMetrics", web3AI.getGasMetrics());
        analytics.put("networkMetrics", web3AI.getNetworkMetrics());
        return analytics;
    }
    
    public Object updateWeb3Data(Object data) {
        // Update Web3 data
        web3AI.updateData(data);
        return "Data updated successfully";
    }
    
    public Object getWeb3Status() {
        // Get Web3 status
        return web3AI.getStatus();
    }
}
