package com.embc.blockchain.core.event;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.model.SmartContractEvent;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SmartContractEventUtils {
    
    public static SmartContractEventDTO createEventDTO(
            String contractAddress,
            String eventName,
            String topic,
            Map<String, String> parameters,
            String transactionHash,
            String blockHash,
            int blockNumber,
            String networkId
    ) {
        SmartContractEventDTO event = new SmartContractEventDTO();
        event.setContractAddress(contractAddress);
        event.setEventName(eventName);
        event.setTopic(topic);
        event.setParameters(parameters);
        event.setTransactionHash(transactionHash);
        event.setBlockHash(blockHash);
        event.setBlockNumber(blockNumber);
        event.setNetworkId(networkId);
        event.setCreationDate(Instant.now());
        event.setStatus("active");
        
        validateEvent(event);
        return event;
    }
    
    public static SmartContractEvent createEvent(
            String contractAddress,
            String eventName,
            String topic,
            Map<String, String> parameters,
            String transactionHash,
            String blockHash,
            int blockNumber,
            String networkId
    ) {
        SmartContractEvent event = new SmartContractEvent(
            contractAddress,
            eventName,
            topic,
            parameters,
            transactionHash,
            blockHash,
            blockNumber,
            networkId
        );
        
        validateEvent(event);
        return event;
    }
    
    public static void validateEvent(SmartContractEventDTO event) {
        if (event == null) {
            throw new IllegalArgumentException("Event cannot be null");
        }
        
        if (!StringUtils.hasText(event.getContractAddress())) {
            throw new IllegalArgumentException("Contract address is required");
        }
        
        if (!StringUtils.hasText(event.getEventName())) {
            throw new IllegalArgumentException("Event name is required");
        }
        
        if (!StringUtils.hasText(event.getTopic())) {
            throw new IllegalArgumentException("Topic is required");
        }
        
        if (event.getParameters() == null || event.getParameters().isEmpty()) {
            throw new IllegalArgumentException("Parameters are required");
        }
        
        if (!StringUtils.hasText(event.getTransactionHash())) {
            throw new IllegalArgumentException("Transaction hash is required");
        }
        
        if (!StringUtils.hasText(event.getBlockHash())) {
            throw new IllegalArgumentException("Block hash is required");
        }
        
        if (event.getBlockNumber() < 0) {
            throw new IllegalArgumentException("Block number must be non-negative");
        }
        
        if (!StringUtils.hasText(event.getNetworkId())) {
            throw new IllegalArgumentException("Network ID is required");
        }
    }
    
    public static Map<String, String> createDefaultParameters() {
        Map<String, String> params = new HashMap<>();
        params.put("timestamp", String.valueOf(Instant.now().toEpochMilli()));
        params.put("eventId", UUID.randomUUID().toString());
        return params;
    }
    
    public static String generateEventId() {
        return UUID.randomUUID().toString();
    }
    
    public static String generateEventSignature(SmartContractEventDTO event) {
        StringBuilder sb = new StringBuilder();
        sb.append(event.getContractAddress())
            .append(event.getEventName())
            .append(event.getTopic())
            .append(event.getTransactionHash())
            .append(event.getBlockHash())
            .append(event.getBlockNumber())
            .append(event.getNetworkId());
        
        return sb.toString();
    }
    
    public static boolean isDuplicateEvent(SmartContractEventDTO event1, SmartContractEventDTO event2) {
        if (event1 == null || event2 == null) {
            return false;
        }
        
        return event1.getContractAddress().equals(event2.getContractAddress()) &&
               event1.getEventName().equals(event2.getEventName()) &&
               event1.getTopic().equals(event2.getTopic()) &&
               event1.getTransactionHash().equals(event2.getTransactionHash()) &&
               event1.getBlockHash().equals(event2.getBlockHash()) &&
               event1.getBlockNumber() == event2.getBlockNumber();
    }
}
