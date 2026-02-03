package com.embc.blockchain.core;

import com.embc.blockchain.core.dto.SmartContractDTO;
import com.embc.blockchain.core.model.SmartContract;
import com.embc.blockchain.core.repository.SmartContractRepository;
import com.embc.blockchain.core.service.SmartContractService;
import com.embc.blockchain.monitoring.MonitoringService;
import com.embc.blockchain.security.SecurityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
class SmartContractServiceTest {
    
    @Mock
    private SmartContractRepository smartContractRepository;
    
    @Mock
    private SecurityService securityService;
    
    @Mock
    private MonitoringService monitoringService;
    
    @InjectMocks
    private SmartContractService smartContractService;
    
    private SmartContractDTO contractDTO;
    private PrivateKey privateKey;
    
    @BeforeEach
    void setUp() throws NoSuchAlgorithmException {
        // Generate ECDSA key pair
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("EC");
        keyGen.initialize(256);
        privateKey = keyGen.generateKeyPair().getPrivate();
        
        contractDTO = new SmartContractDTO();
        contractDTO.setCode("// Smart contract code");
        contractDTO.setAbi("[\"function test()\"]");
        contractDTO.setCreatorAddress("creator1");
        contractDTO.setNetworkId("mainnet");
        contractDTO.setVersion("1.0");
        contractDTO.setStatus("active");
        contractDTO.setCreationDate(Instant.now());
        contractDTO.setLastModifiedDate(Instant.now());
        
        Set<String> allowedAddresses = new HashSet<>();
        allowedAddresses.add("address1");
        allowedAddresses.add("address2");
        contractDTO.setAllowedAddresses(allowedAddresses);
        
        Set<String> eventTopics = new HashSet<>();
        eventTopics.add("topic1");
        eventTopics.add("topic2");
        contractDTO.setEventTopics(eventTopics);
    }
    
    @Test
    void testDeployContract() throws Exception {
        // Mock security service
        when(securityService.signSmartContract(anyString(), any())).thenReturn("signature");
        
        // Mock repository
        SmartContract savedContract = new SmartContract(
            contractDTO.getCode(),
            contractDTO.getAbi(),
            contractDTO.getCreatorAddress(),
            contractDTO.getNetworkId()
        );
        savedContract.setAddress("contract_123");
        savedContract.setSignature("signature");
        
        when(smartContractRepository.save(any(SmartContract.class))).thenReturn(savedContract);
        
        // Test deployment
        SmartContractDTO result = smartContractService.deployContract(contractDTO, privateKey);
        
        assertNotNull(result);
        assertNotNull(result.getAddress());
        assertNotNull(result.getSignature());
        assertEquals("contract_123", result.getAddress());
        assertEquals("signature", result.getSignature());
        
        verify(smartContractRepository, times(1)).save(any(SmartContract.class));
        verify(monitoringService, times(1)).recordContractDeploymentTime(anyLong());
    }
    
    @Test
    void testUpdateContract() throws Exception {
        // Create existing contract
        SmartContract existingContract = new SmartContract(
            "old_code",
            "[\"function old()\"]",
            "creator1",
            "mainnet"
        );
        existingContract.setAddress("contract_123");
        existingContract.setSignature("old_signature");
        
        // Mock repository
        when(smartContractRepository.findByAddress("contract_123"))
            .thenReturn(Optional.of(existingContract));
        
        // Mock security service
        when(securityService.signSmartContract(anyString(), any()))
            .thenReturn("new_signature");
        
        // Update contract
        SmartContractDTO updatedContract = new SmartContractDTO();
        updatedContract.setCode("// New code");
        updatedContract.setAbi("[\"function new()\"]");
        updatedContract.setVersion("2.0");
        
        // Test update
        SmartContractDTO result = smartContractService.updateContract(
            "contract_123",
            updatedContract,
            privateKey
        );
        
        assertNotNull(result);
        assertEquals("// New code", result.getCode());
        assertEquals("[\"function new()\"]", result.getAbi());
        assertEquals("2.0", result.getVersion());
        assertEquals("new_signature", result.getSignature());
        
        verify(smartContractRepository, times(1)).save(any(SmartContract.class));
    }
    
    @Test
    void testGetContract() {
        // Create contract
        SmartContract contract = new SmartContract(
            "code",
            "[\"function test()\"]",
            "creator1",
            "mainnet"
        );
        contract.setAddress("contract_123");
        contract.setSignature("signature");
        
        // Mock repository
        when(smartContractRepository.findByAddress("contract_123"))
            .thenReturn(Optional.of(contract));
        
        // Test get contract
        SmartContractDTO result = smartContractService.getContract("contract_123");
        
        assertNotNull(result);
        assertEquals("contract_123", result.getAddress());
        assertEquals("code", result.getCode());
        assertEquals("[\"function test()\"]", result.getAbi());
        assertEquals("signature", result.getSignature());
    }
    
    @Test
    void testValidateContract() {
        // Create contract
        SmartContract contract = new SmartContract(
            "code",
            "[\"function test()\"]",
            "creator1",
            "mainnet"
        );
        contract.setAddress("contract_123");
        contract.setSignature("signature");
        
        // Mock repository
        when(smartContractRepository.findByAddress("contract_123"))
            .thenReturn(Optional.of(contract));
        
        // Mock security service
        when(securityService.verifySmartContractSignature(
            anyString(),
            anyString(),
            anyString()
        )).thenReturn(true);
        
        // Test validation
        boolean result = smartContractService.validateContract("contract_123");
        assertTrue(result);
    }
    
    @Test
    void testAllowedAddress() {
        // Create contract
        SmartContract contract = new SmartContract(
            "code",
            "[\"function test()\"]",
            "creator1",
            "mainnet"
        );
        contract.setAddress("contract_123");
        contract.addAllowedAddress("address1");
        
        // Mock repository
        when(smartContractRepository.findByAddress("contract_123"))
            .thenReturn(Optional.of(contract));
        
        // Test allowed address
        boolean result = smartContractService.isAllowedAddress("contract_123", "address1");
        assertTrue(result);
        
        // Test non-allowed address
        boolean result2 = smartContractService.isAllowedAddress("contract_123", "address2");
        assertFalse(result2);
    }
    
    @Test
    void testAddAllowedAddress() {
        // Create contract
        SmartContract contract = new SmartContract(
            "code",
            "[\"function test()\"]",
            "creator1",
            "mainnet"
        );
        contract.setAddress("contract_123");
        
        // Mock repository
        when(smartContractRepository.findByAddress("contract_123"))
            .thenReturn(Optional.of(contract));
        
        // Add allowed address
        smartContractService.addAllowedAddress("contract_123", "address1");
        
        verify(smartContractRepository, times(1)).save(any(SmartContract.class));
    }
    
    @Test
    void testAddEventTopic() {
        // Create contract
        SmartContract contract = new SmartContract(
            "code",
            "[\"function test()\"]",
            "creator1",
            "mainnet"
        );
        contract.setAddress("contract_123");
        
        // Mock repository
        when(smartContractRepository.findByAddress("contract_123"))
            .thenReturn(Optional.of(contract));
        
        // Add event topic
        smartContractService.addEventTopic("contract_123", "topic1");
        
        verify(smartContractRepository, times(1)).save(any(SmartContract.class));
    }
}
