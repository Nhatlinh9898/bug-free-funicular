package com.ecommerce.blockchain;

import com.ecommerce.model.Order;
import com.ecommerce.model.Wallet;
import com.ecommerce.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.Date;

@Component
public class BlockchainIntegration {
    
    @Autowired
    private Blockchain blockchain;
    
    @Autowired
    private WalletService walletService;
    
    // Process order payment using blockchain
    public String processOrderPayment(Order order, String walletAddress) {
        if (order == null || walletAddress == null) {
            throw new IllegalArgumentException("Order and wallet address are required");
        }
        
        BigDecimal totalAmount = PaymentUtil.calculateOrderTotal(order);
        
        // Create transaction
        Transaction transaction = new Transaction(
            walletAddress,
            "merchant",
            totalAmount,
            "Order payment for order: " + order.getId()
        );
        
        // Add transaction to blockchain
        blockchain.addTransaction(transaction);
        
        // Mine the block
        blockchain.minePendingTransactions("miner_address");
        
        // Update wallet balance
        Wallet wallet = walletService.findByUserId(order.getUserId());
        if (wallet != null) {
            wallet.setBalance(wallet.getBalance().subtract(totalAmount));
            walletService.save(wallet);
        }
        
        return transaction.getId();
    }
    
    // Process refund using blockchain
    public String processRefund(Order order, String walletAddress) {
        if (order == null || walletAddress == null) {
            throw new IllegalArgumentException("Order and wallet address are required");
        }
        
        BigDecimal refundAmount = PaymentUtil.calculateOrderTotal(order);
        
        // Create refund transaction
        Transaction transaction = new Transaction(
            "merchant",
            walletAddress,
            refundAmount,
            "Refund for order: " + order.getId()
        );
        
        // Add transaction to blockchain
        blockchain.addTransaction(transaction);
        
        // Mine the block
        blockchain.minePendingTransactions("miner_address");
        
        // Update wallet balance
        Wallet wallet = walletService.findByUserId(order.getUserId());
        if (wallet != null) {
            wallet.setBalance(wallet.getBalance().add(refundAmount));
            walletService.save(wallet);
        }
        
        return transaction.getId();
    }
    
    // Verify payment using blockchain
    public boolean verifyPayment(String transactionId) {
        if (transactionId == null) {
            return false;
        }
        
        // Get transaction from blockchain
        Transaction transaction = blockchain.getTransactionsByAddress("merchant")
            .stream()
            .filter(tx -> tx.getId().equals(transactionId))
            .findFirst()
            .orElse(null);
        
        if (transaction == null) {
            return false;
        }
        
        // Verify transaction
        return transaction.isValid();
    }
    
    // Get payment history
    public List<Transaction> getPaymentHistory(String walletAddress) {
        if (walletAddress == null) {
            return new ArrayList<>();
        }
        
        return blockchain.getTransactionsByAddress(walletAddress);
    }
    
    // Get wallet balance from blockchain
    public BigDecimal getWalletBalance(String walletAddress) {
        if (walletAddress == null) {
            return BigDecimal.ZERO;
        }
        
        return blockchain.calculateBalance(walletAddress);
    }
    
    // Generate blockchain address
    public String generateAddress(String userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }
        
        // Generate unique address
        String address = "WAL-" + userId + "-" + System.currentTimeMillis();
        
        // Create initial transaction (genesis)
        Transaction genesisTx = new Transaction(
            "network",
            address,
            new BigDecimal("100.00"),
            "Initial wallet balance"
        );
        
        blockchain.addTransaction(genesisTx);
        blockchain.minePendingTransactions("miner_address");
        
        return address;
    }
    
    // Transfer funds between wallets
    public String transferFunds(String fromAddress, String toAddress, BigDecimal amount) {
        if (fromAddress == null || toAddress == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid transfer parameters");
        }
        
        // Create transfer transaction
        Transaction transaction = new Transaction(
            fromAddress,
            toAddress,
            amount,
            "Wallet transfer"
        );
        
        // Add transaction to blockchain
        blockchain.addTransaction(transaction);
        
        // Mine the block
        blockchain.minePendingTransactions("miner_address");
        
        return transaction.getId();
    }
    
    // Get transaction details
    public Transaction getTransactionDetails(String transactionId) {
        if (transactionId == null) {
            return null;
        }
        
        return blockchain.getTransactionsByAddress("merchant")
            .stream()
            .filter(tx -> tx.getId().equals(transactionId))
            .findFirst()
            .orElse(null);
    }
    
    // Get block details
    public Block getBlockDetails(String blockHash) {
        if (blockHash == null) {
            return null;
        }
        
        return blockchain.getChain()
            .stream()
            .filter(block -> block.getHash().equals(blockHash))
            .findFirst()
            .orElse(null);
    }
}
