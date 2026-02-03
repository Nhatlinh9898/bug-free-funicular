package com.embc.blockchain.core.event.filter.impl;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ContractInteractionFilter implements SmartContractEventFilter {
    
    private final Set<String> allowedContracts = new HashSet<>();
    private final Set<String> allowedFunctions = new HashSet<>();
    
    @Override
    public String getFilterId() {
        return "contract_interaction";
    }
    
    public void addAllowedContract(String contractAddress) {
        if (contractAddress == null || contractAddress.isEmpty()) {
            throw new IllegalArgumentException("Contract address cannot be empty");
        }
        allowedContracts.add(contractAddress);
    }
    
    public void removeAllowedContract(String contractAddress) {
        allowedContracts.remove(contractAddress);
    }
    
    public void addAllowedFunction(String functionName) {
        if (functionName == null || functionName.isEmpty()) {
            throw new IllegalArgumentException("Function name cannot be empty");
        }
        allowedFunctions.add(functionName);
    }
    
    public void removeAllowedFunction(String functionName) {
        allowedFunctions.remove(functionName);
    }
    
    @Override
    public boolean shouldFilter(SmartContractEventDTO event) {
        String contractAddress = event.getParameter("contractAddress");
        String functionName = event.getParameter("functionName");
        
        if (contractAddress == null || functionName == null) {
            return false; // Don't filter if required parameters are missing
        }
        
        return !allowedContracts.contains(contractAddress) ||
               !allowedFunctions.contains(functionName);
    }
    
    @Override
    public String getFilterDescription() {
        return "Contract interaction filter (" +
               allowedContracts.size() + " contracts, " +
               allowedFunctions.size() + " functions)";
    }
    
    public Set<String> getAllowedContracts() {
        return new HashSet<>(allowedContracts);
    }
    
    public Set<String> getAllowedFunctions() {
        return new HashSet<>(allowedFunctions);
    }
}
