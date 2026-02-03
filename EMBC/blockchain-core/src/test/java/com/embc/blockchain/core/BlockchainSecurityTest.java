package com.embc.blockchain.core;

import com.embc.blockchain.core.dto.BlockDTO;
import com.embc.blockchain.core.dto.TransactionDTO;
import com.embc.blockchain.core.model.Block;
import com.embc.blockchain.core.model.Transaction;
import com.embc.blockchain.core.service.BlockchainService;
import com.embc.blockchain.security.SecurityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
public class BlockchainSecurityTest {
    
    @Autowired
    private BlockchainService blockchainService;
    
    @Autowired
    private SecurityService securityService;
    
    private BlockDTO blockDTO;
    private TransactionDTO transactionDTO;
    private PrivateKey privateKey;
    private PublicKey publicKey;
    
    @BeforeEach
    void setUp() throws NoSuchAlgorithmException {
        // Generate ECDSA key pair
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("EC");
        keyGen.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair keyPair = keyGen.generateKeyPair();
        privateKey = keyPair.getPrivate();
        publicKey = keyPair.getPublic();
        
        blockDTO = new BlockDTO();
        blockDTO.setPreviousHash("0");
        blockDTO.setData("Test Block");
        blockDTO.setHeight(1);
        blockDTO.setMinerAddress(publicKey.toString());
        
        transactionDTO = new TransactionDTO();
        transactionDTO.setFromAddress(publicKey.toString());
        transactionDTO.setToAddress("address1");
        transactionDTO.setAmount(BigDecimal.valueOf(100));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testBlockSignature() throws Exception {
        // Sign block
        BlockDTO signedBlock = securityService.signBlock(blockDTO, privateKey);
        assertNotNull(signedBlock);
        assertNotNull(signedBlock.getSignature());
        
        // Verify signature
        assertTrue(securityService.verifyBlockSignature(signedBlock));
        
        // Test with invalid signature
        BlockDTO invalidBlock = new BlockDTO();
        invalidBlock.setSignature("invalid_signature");
        assertFalse(securityService.verifyBlockSignature(invalidBlock));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testTransactionSignature() throws Exception {
        // Sign transaction
        TransactionDTO signedTx = securityService.signTransaction(transactionDTO, privateKey);
        assertNotNull(signedTx);
        assertNotNull(signedTx.getSignature());
        
        // Verify signature
        assertTrue(securityService.verifyTransactionSignature(signedTx));
        
        // Test with invalid signature
        TransactionDTO invalidTx = new TransactionDTO();
        invalidTx.setSignature("invalid_signature");
        assertFalse(securityService.verifyTransactionSignature(invalidTx));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testDoubleSpendingProtection() throws Exception {
        // Create and sign transaction
        TransactionDTO tx1 = securityService.signTransaction(transactionDTO, privateKey);
        blockchainService.addTransaction(tx1);
        
        // Try to create another transaction with same funds
        TransactionDTO tx2 = new TransactionDTO();
        tx2.setFromAddress(transactionDTO.getFromAddress());
        tx2.setToAddress("address2");
        tx2.setAmount(BigDecimal.valueOf(100));
        
        // This should fail due to double spending
        TransactionDTO signedTx2 = securityService.signTransaction(tx2, privateKey);
        assertFalse(securityService.verifyTransactionSignature(signedTx2));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testBlockChainIntegrity() throws Exception {
        // Create and sign block
        BlockDTO block = securityService.signBlock(blockDTO, privateKey);
        blockchainService.addBlock(block);
        
        // Try to modify block data
        BlockDTO modifiedBlock = new BlockDTO();
        modifiedBlock.setHash(block.getHash());
        modifiedBlock.setPreviousHash(block.getPreviousHash());
        modifiedBlock.setData("Modified Data");
        modifiedBlock.setSignature(block.getSignature());
        
        // This should fail due to integrity check
        assertFalse(securityService.verifyBlockIntegrity(modifiedBlock));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testTransactionIntegrity() throws Exception {
        // Create and sign transaction
        TransactionDTO tx = securityService.signTransaction(transactionDTO, privateKey);
        blockchainService.addTransaction(tx);
        
        // Try to modify transaction
        TransactionDTO modifiedTx = new TransactionDTO();
        modifiedTx.setId(tx.getId());
        modifiedTx.setFromAddress(tx.getFromAddress());
        modifiedTx.setToAddress(tx.getToAddress());
        modifiedTx.setAmount(BigDecimal.valueOf(150)); // Modified amount
        modifiedTx.setSignature(tx.getSignature());
        
        // This should fail due to integrity check
        assertFalse(securityService.verifyTransactionIntegrity(modifiedTx));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testSmartContractSecurity() throws Exception {
        // Test smart contract signature verification
        String contractCode = "// Smart contract code";
        String contractSignature = signData(contractCode, privateKey);
        
        assertTrue(securityService.verifySmartContractSignature(
            contractCode,
            contractSignature,
            publicKey.toString()
        ));
        
        // Test with invalid signature
        assertFalse(securityService.verifySmartContractSignature(
            contractCode,
            "invalid_signature",
            publicKey.toString()
        ));
    }
    
    private String signData(String data, PrivateKey privateKey) throws Exception {
        Signature signature = Signature.getInstance("ECDSA");
        signature.initSign(privateKey);
        signature.update(data.getBytes());
        byte[] signedBytes = signature.sign();
        
        StringBuilder hexString = new StringBuilder();
        for (byte b : signedBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    void testAccessControl() {
        // Test block access control
        BlockDTO block = blockchainService.addBlock(blockDTO);
        assertTrue(securityService.hasAccessToBlock(block.getHash(), publicKey.toString()));
        
        // Test transaction access control
        TransactionDTO tx = blockchainService.addTransaction(transactionDTO);
        assertTrue(securityService.hasAccessToTransaction(tx.getId(), publicKey.toString()));
    }
}
