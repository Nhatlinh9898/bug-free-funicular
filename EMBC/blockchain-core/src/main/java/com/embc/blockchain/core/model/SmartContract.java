package com.embc.blockchain.core.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.security.PublicKey;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "smart_contracts")
@NoArgsConstructor
public class SmartContract {
    @Id
    private String address;
    
    @Column(nullable = false, length = 10000)
    private String code;
    
    @Column(nullable = false)
    private String abi;
    
    @Column(nullable = false)
    private String creatorAddress;
    
    @Column(nullable = false)
    private String signature;
    
    @Column(nullable = false)
    private String networkId;
    
    @Column(nullable = false)
    private String version;
    
    @Column(nullable = false)
    private String status;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant creationDate;
    
    @LastModifiedDate
    @Column(nullable = false)
    private Instant lastModifiedDate;
    
    @ElementCollection
    private Set<String> allowedAddresses = new HashSet<>();
    
    @ElementCollection
    private Set<String> eventTopics = new HashSet<>();
    
    public SmartContract(String code, String abi, String creatorAddress, String networkId) {
        this.address = generateAddress();
        this.code = code;
        this.abi = abi;
        this.creatorAddress = creatorAddress;
        this.networkId = networkId;
        this.version = "1.0";
        this.status = "active";
        this.creationDate = Instant.now();
        this.lastModifiedDate = Instant.now();
    }
    
    private String generateAddress() {
        // Simple address generation for demonstration
        return "contract_" + System.currentTimeMillis();
    }
    
    public void addAllowedAddress(String address) {
        allowedAddresses.add(address);
    }
    
    public void addEventTopic(String topic) {
        eventTopics.add(topic);
    }
    
    public boolean isAllowedAddress(String address) {
        return allowedAddresses.contains(address) || address.equals(creatorAddress);
    }
    
    public boolean hasEventTopic(String topic) {
        return eventTopics.contains(topic);
    }
    
    public boolean validate() {
        if (address == null || address.isEmpty()) return false;
        if (code == null || code.isEmpty()) return false;
        if (abi == null || abi.isEmpty()) return false;
        if (creatorAddress == null || creatorAddress.isEmpty()) return false;
        if (signature == null || signature.isEmpty()) return false;
        if (networkId == null || networkId.isEmpty()) return false;
        if (version == null || version.isEmpty()) return false;
        if (status == null || status.isEmpty()) return false;
        
        // Additional validation
        if (!status.equals("active") && !status.equals("inactive")) return false;
        if (allowedAddresses.isEmpty()) return false;
        
        return true;
    }
}
