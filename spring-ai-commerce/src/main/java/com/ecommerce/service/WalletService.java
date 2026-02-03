package com.ecommerce.service;

import com.ecommerce.model.Wallet;
import com.ecommerce.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WalletService {
    
    @Autowired
    private WalletRepository walletRepository;

    public Wallet createWallet(String userId) {
        Wallet wallet = new Wallet(userId);
        return walletRepository.save(wallet);
    }

    public Wallet getWallet(String userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
    }

    public Wallet deposit(String userId, double amount) {
        Wallet wallet = getWallet(userId);
        wallet.deposit(amount);
        return walletRepository.save(wallet);
    }

    public Wallet withdraw(String userId, double amount) {
        Wallet wallet = getWallet(userId);
        wallet.withdraw(amount);
        return walletRepository.save(wallet);
    }

    public Wallet transfer(String fromUserId, String toUserId, double amount) {
        Wallet fromWallet = getWallet(fromUserId);
        Wallet toWallet = getWallet(toUserId);
        
        fromWallet.transfer(toWallet, amount);
        walletRepository.save(fromWallet);
        return walletRepository.save(toWallet);
    }

    public Wallet pay(String userId, double amount, String orderId) {
        Wallet wallet = getWallet(userId);
        wallet.pay(amount, orderId);
        return walletRepository.save(wallet);
    }

    public List<Transaction> getTransactions(String userId, int page, int size) {
        Wallet wallet = getWallet(userId);
        return wallet.getTransactions(page, size);
    }

    public Map<String, Object> getWalletAnalytics(String userId) {
        Wallet wallet = getWallet(userId);
        Map<String, Object> analytics = new HashMap<>();
        
        analytics.put("balance", wallet.getBalance());
        analytics.put("totalTransactions", wallet.getTotalTransactions());
        analytics.put("averageTransaction", wallet.getAverageTransaction());
        analytics.put("spendingCategories", wallet.getSpendingCategories());
        analytics.put("incomeCategories", wallet.getIncomeCategories());
        
        return analytics;
    }
}
