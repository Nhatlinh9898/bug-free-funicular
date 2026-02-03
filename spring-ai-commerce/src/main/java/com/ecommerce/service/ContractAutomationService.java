package com.ecommerce.service;

import com.ecommerce.commerce_ai.ContractAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ContractAutomationService {
    
    @Autowired
    private ContractAI contractAI;
    
    public Object createContract(String type, String terms) {
        return contractAI.createContract(type, terms);
    }
    
    public Object getContract(String contractId) {
        return contractAI.getContract(contractId);
    }
    
    public Object executeContract(String contractId) {
        return contractAI.executeContract(contractId);
    }
    
    public Object validateContract(String terms) {
        return contractAI.validateContract(terms);
    }
    
    public Object optimizeContract(String terms) {
        return contractAI.optimizeContract(terms);
    }
    
    public Object getContractAnalytics(String contractId) {
        return contractAI.getContractAnalytics(contractId);
    }
    
    public Object generateContract(String type, String terms) {
        return contractAI.generateContract(type, terms);
    }
    
    public Object auditContract(String contractId) {
        return contractAI.auditContract(contractId);
    }
    
    public Object monitorContract(String contractId) {
        return contractAI.monitorContract(contractId);
    }
}
