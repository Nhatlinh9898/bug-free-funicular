package com.ecommerce.service.impl;

import com.ecommerce.model.Wallet;
import com.ecommerce.dto.WalletDTO;
import com.ecommerce.dto.TransactionDTO;
import com.ecommerce.repository.WalletRepository;
import com.ecommerce.service.WalletService;
import com.ecommerce.exceptions.ResourceNotFoundException;
import com.ecommerce.exceptions.InvalidRequestException;
import com.ecommerce.exceptions.InsufficientBalanceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class WalletServiceImpl implements WalletService {
    
    @Autowired
    private WalletRepository walletRepository;
    
    @Override
    public WalletDTO createWallet(WalletDTO walletDTO) {
        if (walletRepository.findByUserId(walletDTO.getUserId()).isPresent()) {
            throw new InvalidRequestException("Wallet already exists for user");
        }
        
        Wallet wallet = new Wallet();
        wallet.setUserId(walletDTO.getUserId());
        wallet.setBalance(0.0);
        wallet.setCurrency(walletDTO.getCurrency());
        wallet.setEnabled(true);
        
        Wallet savedWallet = walletRepository.save(wallet);
        return convertToDTO(savedWallet);
    }
    
    @Override
    public WalletDTO getWallet(String id) {
        Wallet wallet = walletRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", id));
        return convertToDTO(wallet);
    }
    
    @Override
    public WalletDTO getUserWallet(String userId) {
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", userId));
        return convertToDTO(wallet);
    }
    
    @Override
    public WalletDTO deposit(String walletId, double amount) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", walletId));
        
        wallet.deposit(amount);
        Wallet updatedWallet = walletRepository.save(wallet);
        return convertToDTO(updatedWallet);
    }
    
    @Override
    public WalletDTO withdraw(String walletId, double amount) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", walletId));
        
        if (wallet.getBalance() < amount) {
            throw new InsufficientBalanceException(amount, wallet.getBalance());
        }
        
        wallet.withdraw(amount);
        Wallet updatedWallet = walletRepository.save(wallet);
        return convertToDTO(updatedWallet);
    }
    
    @Override
    public WalletDTO transfer(String fromWalletId, String toWalletId, double amount) {
        Wallet fromWallet = walletRepository.findById(fromWalletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", fromWalletId));
        
        Wallet toWallet = walletRepository.findById(toWalletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", toWalletId));
        
        if (fromWallet.getBalance() < amount) {
            throw new InsufficientBalanceException(amount, fromWallet.getBalance());
        }
        
        fromWallet.transfer(toWallet, amount);
        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);
        
        return convertToDTO(fromWallet);
    }
    
    @Override
    public List<TransactionDTO> getTransactions(String walletId, int page, int size) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet", walletId));
        
        return wallet.getTransactions(page, size)
                .stream()
                .map(this::convertToTransactionDTO)
                .collect(Collectors.toList());
    }
    
    private WalletDTO convertToDTO(Wallet wallet) {
        WalletDTO walletDTO = new WalletDTO();
        walletDTO.setId(wallet.getId());
        walletDTO.setUserId(wallet.getUserId());
        walletDTO.setBalance(wallet.getBalance());
        walletDTO.setCurrency(wallet.getCurrency());
        walletDTO.setEnabled(wallet.isEnabled());
        walletDTO.setFrozen(wallet.isFrozen());
        walletDTO.setMonthlySpending(wallet.getMonthlySpending());
        walletDTO.setMonthlyIncome(wallet.getMonthlyIncome());
        return walletDTO;
    }
    
    private TransactionDTO convertToTransactionDTO(Transaction transaction) {
        TransactionDTO dto = new TransactionDTO();
        dto.setType(transaction.getType());
        dto.setAmount(transaction.getAmount());
        dto.setReference(transaction.getReference());
        dto.setTimestamp(transaction.getTimestamp());
        return dto;
    }
}
