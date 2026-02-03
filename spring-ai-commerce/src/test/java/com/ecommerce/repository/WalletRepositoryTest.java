package com.ecommerce.repository;

import com.ecommerce.model.Wallet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
public class WalletRepositoryTest {
    
    @Autowired
    private WalletRepository walletRepository;
    
    private Wallet testWallet;
    
    @BeforeEach
    public void setUp() {
        testWallet = new Wallet();
        testWallet.setId("123");
        testWallet.setUserId("user123");
        testWallet.setBalance(1000.0);
        testWallet.setCurrency("USD");
    }
    
    @Test
    public void testSaveWallet() {
        Wallet savedWallet = walletRepository.save(testWallet);
        
        assertNotNull(savedWallet);
        assertNotNull(savedWallet.getId());
    }
    
    @Test
    public void testFindById() {
        Wallet savedWallet = walletRepository.save(testWallet);
        Optional<Wallet> foundWallet = walletRepository.findById(savedWallet.getId());
        
        assertTrue(foundWallet.isPresent());
        assertEquals(savedWallet.getId(), foundWallet.get().getId());
    }
    
    @Test
    public void testFindByUserId() {
        Wallet savedWallet = walletRepository.save(testWallet);
        Optional<Wallet> foundWallet = walletRepository.findByUserId(savedWallet.getUserId());
        
        assertTrue(foundWallet.isPresent());
        assertEquals(savedWallet.getUserId(), foundWallet.get().getUserId());
    }
    
    @Test
    public void testFindByCurrency() {
        Wallet savedWallet = walletRepository.save(testWallet);
        List<Wallet> wallets = walletRepository.findByCurrency(savedWallet.getCurrency());
        
        assertNotNull(wallets);
        assertFalse(wallets.isEmpty());
    }
    
    @Test
    public void testDeleteById() {
        Wallet savedWallet = walletRepository.save(testWallet);
        walletRepository.deleteById(savedWallet.getId());
        
        Optional<Wallet> foundWallet = walletRepository.findById(savedWallet.getId());
        assertFalse(foundWallet.isPresent());
    }
    
    @Test
    public void testUpdateWallet() {
        Wallet savedWallet = walletRepository.save(testWallet);
        savedWallet.setBalance(1500.0);
        Wallet updatedWallet = walletRepository.save(savedWallet);
        
        assertNotNull(updatedWallet);
        assertEquals(1500.0, updatedWallet.getBalance());
    }
    
    @Test
    public void testGetTransactions() {
        Wallet savedWallet = walletRepository.save(testWallet);
        List<Transaction> transactions = walletRepository.getTransactions(savedWallet.getId(), 0, 10);
        
        assertNotNull(transactions);
    }
}
