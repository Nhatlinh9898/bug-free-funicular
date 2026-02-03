package com.embc.blockchain.core.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Set;

@Data
@NoArgsConstructor
public class SmartContractDTO {
    private String address;
    private String code;
    private String abi;
    private String creatorAddress;
    private String signature;
    private String networkId;
    private String version;
    private String status;
    private Instant creationDate;
    private Instant lastModifiedDate;
    private Set<String> allowedAddresses;
    private Set<String> eventTopics;
    
    public SmartContractDTO(SmartContract contract) {
        this.address = contract.getAddress();
        this.code = contract.getCode();
        this.abi = contract.getAbi();
        this.creatorAddress = contract.getCreatorAddress();
        this.signature = contract.getSignature();
        this.networkId = contract.getNetworkId();
        this.version = contract.getVersion();
        this.status = contract.getStatus();
        this.creationDate = contract.getCreationDate();
        this.lastModifiedDate = contract.getLastModifiedDate();
        this.allowedAddresses = contract.getAllowedAddresses();
        this.eventTopics = contract.getEventTopics();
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
        if (creationDate == null) return false;
        if (lastModifiedDate == null) return false;
        if (allowedAddresses == null || allowedAddresses.isEmpty()) return false;
        
        return true;
    }
}
