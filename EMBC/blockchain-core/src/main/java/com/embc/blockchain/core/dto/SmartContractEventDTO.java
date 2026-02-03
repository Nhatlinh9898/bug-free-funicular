package com.embc.blockchain.core.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Data
@NoArgsConstructor
public class SmartContractEventDTO {
    private Long id;
    private String contractAddress;
    private String eventName;
    private String topic;
    private Map<String, String> parameters = new HashMap<>();
    private String transactionHash;
    private String blockHash;
    private int blockNumber;
    private String networkId;
    private String status;
    private Instant creationDate;
    private Instant lastModifiedDate;
    
    public void addParameter(String key, String value) {
        parameters.put(key, value);
    }
    
    public String getParameter(String key) {
        return parameters.get(key);
    }
    
    public boolean validate() {
        if (contractAddress == null || contractAddress.isEmpty()) return false;
        if (eventName == null || eventName.isEmpty()) return false;
        if (topic == null || topic.isEmpty()) return false;
        if (parameters == null || parameters.isEmpty()) return false;
        if (transactionHash == null || transactionHash.isEmpty()) return false;
        if (blockHash == null || blockHash.isEmpty()) return false;
        if (blockNumber < 0) return false;
        if (networkId == null || networkId.isEmpty()) return false;
        if (status == null || status.isEmpty()) return false;
        if (creationDate == null) return false;
        if (lastModifiedDate == null) return false;
        
        return true;
    }
}
