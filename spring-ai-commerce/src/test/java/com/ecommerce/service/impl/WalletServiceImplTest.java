package com.ecommerce.service.impl;

import com.ecommerce.model.Wallet;
import com.ecommerce.repository.WalletRepository;
import com.ecommerce.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WalletServiceImplTest {
    
    @Mock
    private WalletRepository walletRepository;
    
    @InjectMocks
    private WalletServiceImpl walletService;
    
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
    public void testCreateWallet() {
        when(walletRepository.findByUserId(anyString())).thenReturn(Optional.empty());
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        
        Wallet createdWallet = walletService.createWallet(testWallet);
        
        assertNotNull(createdWallet);
        assertEquals(testWallet.getUserId(), createdWallet.getUserId());
        assertEquals(testWallet.getCurrency(), createdWallet.getCurrency());
    }
    
    @Test
    public void testGetWallet() {
        when(walletRepository.findById(anyString())).thenReturn(Optional.of(testWallet));
        
        Wallet retrievedWallet = walletService.getWallet("123");
        
        assertNotNull(retrievedWallet);
        assertEquals(testWallet.getId(), retrievedWallet.getId());
    }
    
    @Test
    public void testGetUserWallet() {
        when(walletRepository.findByUserId(anyString())).thenReturn(Optional.of(testWallet));
        
        Wallet userWallet = walletService.getUserWallet("user123");
        
        assertNotNull(userWallet);
        assertEquals(testWallet.getUserId(), userWallet.getUserId());
    }
    
    @Test
    public void testDeposit() {
        when(walletRepository.findById(anyString())).thenReturn(Optional.of(testWallet));
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        
        Wallet updatedWallet = walletService.deposit("123", 500.0);
        
        assertNotNull(updatedWallet);
        assertEquals(1500.0, updatedWallet.getBalance());
    }
    
    @Test
    public void testWithdraw() {
        when(walletRepository.findById(anyString())).thenReturn(Optional.of(testWallet));
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        
        Wallet updatedWallet = walletService.withdraw("123", 300.0);
        
        assertNotNull(updatedWallet);
        assertEquals(700.0, updatedWallet.getBalance());
    }
    
    @Test
    public void testTransfer() {
        Wallet toWallet = new Wallet();
        toWallet.setId("456");
        toWallet.setUserId("user456");
        toWallet.setBalance(500.0);
        
        when(walletRepository.findById(anyString())).thenReturn(Optional.of(testWallet));
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        
        Wallet fromWallet = walletService.transfer("123", "456", 200.0);
        
        assertNotNull(fromWallet);
        assertEquals(800.0, fromWallet.getBalance());
    }
    
    @Test
    public void testGetTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        
        when(walletRepository.getTransactions(anyString(), anyInt(), anyInt()))
            .thenReturn(transactions);
        
        List<Transaction> result = walletService.getTransactions("123", 0, 10);
        
        assertNotNull(result);
    }
}
