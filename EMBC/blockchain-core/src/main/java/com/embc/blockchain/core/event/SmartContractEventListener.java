package com.embc.blockchain.core.event;

import com.embc.blockchain.core.dto.SmartContractEventDTO;

public interface SmartContractEventListener {
    
    String getTopic();
    
    void onEvent(SmartContractEventDTO event);
    
    default boolean canHandle(SmartContractEventDTO event) {
        return event.getTopic().equals(getTopic());
    }
}
