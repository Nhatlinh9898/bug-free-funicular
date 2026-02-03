package com.embc.blockchain.core.event.filter;

import com.embc.blockchain.core.dto.SmartContractEventDTO;

public interface SmartContractEventFilter {
    
    String getFilterId();
    
    boolean shouldFilter(SmartContractEventDTO event);
    
    default String getFilterDescription() {
        return "Event filter for " + getFilterId();
    }
}
