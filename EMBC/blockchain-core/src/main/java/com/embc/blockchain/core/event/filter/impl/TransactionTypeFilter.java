package com.embc.blockchain.core.event.filter.impl;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class TransactionTypeFilter implements SmartContractEventFilter {
    
    private final Set<String> allowedTypes = new HashSet<>();
    
    @Override
    public String getFilterId() {
        return "transaction_type";
    }
    
    public void addAllowedType(String type) {
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("Transaction type cannot be empty");
        }
        allowedTypes.add(type);
    }
    
    public void removeAllowedType(String type) {
        allowedTypes.remove(type);
    }
    
    public void setAllowedTypes(Set<String> types) {
        if (types == null) {
            throw new IllegalArgumentException("Types cannot be null");
        }
        allowedTypes.clear();
        allowedTypes.addAll(types);
    }
    
    @Override
    public boolean shouldFilter(SmartContractEventDTO event) {
        String eventType = event.getParameter("type");
        if (eventType == null) {
            return false; // Don't filter if type is not present
        }
        
        return !allowedTypes.contains(eventType);
    }
    
    @Override
    public String getFilterDescription() {
        return "Transaction type filter (allowed types: " + 
               String.join(", ", allowedTypes) + ")";
    }
    
    public Set<String> getAllowedTypes() {
        return new HashSet<>(allowedTypes);
    }
}
