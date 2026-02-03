package com.embc.blockchain.core.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "smart_contract_events")
@NoArgsConstructor
public class SmartContractEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String contractAddress;
    
    @Column(nullable = false)
    private String eventName;
    
    @Column(nullable = false)
    private String topic;
    
    @ElementCollection
    private Map<String, String> parameters = new HashMap<>();
    
    @Column(nullable = false)
    private String transactionHash;
    
    @Column(nullable = false)
    private String blockHash;
    
    @Column(nullable = false)
    private int blockNumber;
    
    @Column(nullable = false)
    private String networkId;
    
    @Column(nullable = false)
    private String status;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant creationDate;
    
    @LastModifiedDate
    @Column(nullable = false)
    private Instant lastModifiedDate;
    
    public SmartContractEvent(
        String contractAddress,
        String eventName,
        String topic,
        Map<String, String> parameters,
        String transactionHash,
        String blockHash,
        int blockNumber,
        String networkId
    ) {
        this.contractAddress = contractAddress;
        this.eventName = eventName;
        this.topic = topic;
        this.parameters = parameters;
        this.transactionHash = transactionHash;
        this.blockHash = blockHash;
        this.blockNumber = blockNumber;
        this.networkId = networkId;
        this.status = "active";
        this.creationDate = Instant.now();
        this.lastModifiedDate = Instant.now();
    }
    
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
        
        return true;
    }
}
