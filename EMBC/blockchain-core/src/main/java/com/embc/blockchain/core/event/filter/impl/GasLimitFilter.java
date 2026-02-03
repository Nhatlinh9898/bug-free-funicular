package com.embc.blockchain.core.event.filter.impl;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GasLimitFilter implements SmartContractEventFilter {
    
    private final long maxGasLimit = 10000000L; // Default max gas limit
    
    @Override
    public String getFilterId() {
        return "gas_limit";
    }
    
    public void setMaxGasLimit(long maxGasLimit) {
        if (maxGasLimit <= 0) {
            throw new IllegalArgumentException("Max gas limit must be positive");
        }
        this.maxGasLimit = maxGasLimit;
    }
    
    @Override
    public boolean shouldFilter(SmartContractEventDTO event) {
        String gasUsed = event.getParameter("gasUsed");
        if (gasUsed == null) {
            return false; // Don't filter if gasUsed is not present
        }
        
        try {
            long gas = Long.parseLong(gasUsed);
            return gas > maxGasLimit;
        } catch (NumberFormatException e) {
            return false; // Don't filter if gasUsed is invalid
        }
    }
    
    @Override
    public String getFilterDescription() {
        return "Gas limit filter (max: " + maxGasLimit + " gas)";
    }
}
