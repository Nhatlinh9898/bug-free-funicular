package com.embc.blockchain.core.service;

import com.embc.blockchain.core.dto.SmartContractDTO;
import com.embc.blockchain.core.model.SmartContract;
import com.embc.blockchain.core.repository.SmartContractRepository;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SmartContractService {
    
    private final SmartContractRepository smartContractRepository;
    private final SecurityService securityService;
    private final MonitoringService monitoringService;
    
    @Transactional
    public SmartContractDTO deployContract(SmartContractDTO contractDTO, PrivateKey privateKey) {
        long startTime = System.currentTimeMillis();
        
        SmartContract contract = new SmartContract(
            contractDTO.getCode(),
            contractDTO.getAbi(),
            contractDTO.getCreatorAddress(),
            contractDTO.getNetworkId()
        );
        
        // Sign the contract
        String signature = securityService.signSmartContract(
            contract.getCode(),
            privateKey
        );
        contract.setSignature(signature);
        
        // Save to database
        SmartContract savedContract = smartContractRepository.save(contract);
        
        monitoringService.recordContractDeploymentTime(System.currentTimeMillis() - startTime);
        return convertToDTO(savedContract);
    }
    
    @Transactional
    public SmartContractDTO updateContract(String address, SmartContractDTO contractDTO, PrivateKey privateKey) {
        SmartContract contract = smartContractRepository.findByAddress(address)
            .orElseThrow(() -> new RuntimeException("Contract not found"));
        
        // Update fields
        contract.setCode(contractDTO.getCode());
        contract.setAbi(contractDTO.getAbi());
        contract.setVersion(contractDTO.getVersion());
        
        // Re-sign the contract
        String signature = securityService.signSmartContract(
            contract.getCode(),
            privateKey
        );
        contract.setSignature(signature);
        
        return convertToDTO(smartContractRepository.save(contract));
    }
    
    public SmartContractDTO getContract(String address) {
        SmartContract contract = smartContractRepository.findByAddress(address)
            .orElseThrow(() -> new RuntimeException("Contract not found"));
        return convertToDTO(contract);
    }
    
    public List<SmartContractDTO> getContractsByCreator(String creatorAddress) {
        return smartContractRepository.findByCreatorAddress(creatorAddress)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public List<SmartContractDTO> getContractsByNetwork(String networkId) {
        return smartContractRepository.findByNetworkId(networkId)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public boolean validateContract(String address) {
        SmartContract contract = smartContractRepository.findByAddress(address)
            .orElseThrow(() -> new RuntimeException("Contract not found"));
        
        return contract.validate() && 
               securityService.verifySmartContractSignature(
                   contract.getCode(),
                   contract.getSignature(),
                   contract.getCreatorAddress()
               );
    }
    
    public boolean isAllowedAddress(String contractAddress, String callerAddress) {
        SmartContract contract = smartContractRepository.findByAddress(contractAddress)
            .orElseThrow(() -> new RuntimeException("Contract not found"));
        
        return contract.isAllowedAddress(callerAddress);
    }
    
    public void addAllowedAddress(String contractAddress, String allowedAddress) {
        SmartContract contract = smartContractRepository.findByAddress(contractAddress)
            .orElseThrow(() -> new RuntimeException("Contract not found"));
        
        contract.addAllowedAddress(allowedAddress);
        smartContractRepository.save(contract);
    }
    
    public void addEventTopic(String contractAddress, String topic) {
        SmartContract contract = smartContractRepository.findByAddress(contractAddress)
            .orElseThrow(() -> new RuntimeException("Contract not found"));
        
        contract.addEventTopic(topic);
        smartContractRepository.save(contract);
    }
    
    private SmartContractDTO convertToDTO(SmartContract contract) {
        SmartContractDTO dto = new SmartContractDTO();
        dto.setAddress(contract.getAddress());
        dto.setCode(contract.getCode());
        dto.setAbi(contract.getAbi());
        dto.setCreatorAddress(contract.getCreatorAddress());
        dto.setSignature(contract.getSignature());
        dto.setNetworkId(contract.getNetworkId());
        dto.setVersion(contract.getVersion());
        dto.setStatus(contract.getStatus());
        dto.setCreationDate(contract.getCreationDate());
        dto.setLastModifiedDate(contract.getLastModifiedDate());
        dto.setAllowedAddresses(contract.getAllowedAddresses());
        dto.setEventTopics(contract.getEventTopics());
        return dto;
    }
}
