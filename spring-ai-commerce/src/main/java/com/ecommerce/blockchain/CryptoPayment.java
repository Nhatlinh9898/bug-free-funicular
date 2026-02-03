package com.ecommerce.blockchain;

import com.ecommerce.utils.CryptoUtils;
import com.ecommerce.utils.PaymentUtil;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.*;

@Component
@Data
public class CryptoPayment {
    
    @Autowired
    private PaymentUtil paymentUtil;
    
    @Autowired
    private Blockchain blockchain;
    
    private final Map<String, String> supportedCurrencies = new HashMap<>();
    private final Map<String, BigDecimal> exchangeRates = new HashMap<>();
    private final Map<String, String> walletAddresses = new HashMap<>();
    
    public CryptoPayment() {
        // Initialize supported cryptocurrencies
        supportedCurrencies.put("BTC", "Bitcoin");
        supportedCurrencies.put("ETH", "Ethereum");
        supportedCurrencies.put("USDT", "Tether");
        supportedCurrencies.put("BNB", "Binance Coin");
        
        // Initialize exchange rates (example values)
        exchangeRates.put("BTC", new BigDecimal("20000")); // BTC to USD
        exchangeRates.put("ETH", new BigDecimal("1500")); // ETH to USD
        exchangeRates.put("USDT", new BigDecimal("1")); // USDT to USD
        exchangeRates.put("BNB", new BigDecimal("300")); // BNB to USD
    }
    
    // Process cryptocurrency payment
    public Map<String, Object> processPayment(String cryptoCurrency, BigDecimal amount, String walletAddress) {
        if (!supportedCurrencies.containsKey(cryptoCurrency)) {
            throw new IllegalArgumentException("Unsupported cryptocurrency: " + cryptoCurrency);
        }
        
        // Convert to USD
        BigDecimal usdAmount = convertToUSD(cryptoCurrency, amount);
        
        // Create transaction
        Transaction transaction = new Transaction(
            walletAddress,
            getMerchantAddress(),
            usdAmount,
            "Crypto payment for " + cryptoCurrency
        );
        
        // Sign transaction
        transaction.signTransaction(getMerchantPrivateKey());
        
        // Add to blockchain
        blockchain.addTransaction(transaction);
        
        // Mine the block
        blockchain.minePendingTransactions(getMinerAddress());
        
        // Create response
        Map<String, Object> response = new HashMap<>();
        response.put("transactionId", transaction.getId());
        response.put("status", "COMPLETED");
        response.put("amount", amount);
        response.put("currency", cryptoCurrency);
        response.put("timestamp", Instant.now());
        
        return response;
    }
    
    // Process refund
    public Map<String, Object> processRefund(String transactionId, String cryptoCurrency, BigDecimal amount, String walletAddress) {
        if (!supportedCurrencies.containsKey(cryptoCurrency)) {
            throw new IllegalArgumentException("Unsupported cryptocurrency: " + cryptoCurrency);
        }
        
        // Convert to USD
        BigDecimal usdAmount = convertToUSD(cryptoCurrency, amount);
        
        // Create refund transaction
        Transaction transaction = new Transaction(
            getMerchantAddress(),
            walletAddress,
            usdAmount,
            "Refund for " + transactionId
        );
        
        // Sign transaction
        transaction.signTransaction(getMerchantPrivateKey());
        
        // Add to blockchain
        blockchain.addTransaction(transaction);
        
        // Mine the block
        blockchain.minePendingTransactions(getMinerAddress());
        
        // Create response
        Map<String, Object> response = new HashMap<>();
        response.put("transactionId", transaction.getId());
        response.put("status", "COMPLETED");
        response.put("amount", amount);
        response.put("currency", cryptoCurrency);
        response.put("timestamp", Instant.now());
        
        return response;
    }
    
    // Convert cryptocurrency to USD
    public BigDecimal convertToUSD(String cryptoCurrency, BigDecimal amount) {
        BigDecimal rate = exchangeRates.get(cryptoCurrency);
        if (rate == null) {
            throw new IllegalArgumentException("No exchange rate for " + cryptoCurrency);
        }
        return amount.multiply(rate);
    }
    
    // Convert USD to cryptocurrency
    public BigDecimal convertFromUSD(String cryptoCurrency, BigDecimal usdAmount) {
        BigDecimal rate = exchangeRates.get(cryptoCurrency);
        if (rate == null) {
            throw new IllegalArgumentException("No exchange rate for " + cryptoCurrency);
        }
        return usdAmount.divide(rate, 8, BigDecimal.ROUND_HALF_UP);
    }
    
    // Get merchant address
    private String getMerchantAddress() {
        return walletAddresses.get("merchant");
    }
    
    // Get miner address
    private String getMinerAddress() {
        return walletAddresses.get("miner");
    }
    
    // Get merchant private key
    private String getMerchantPrivateKey() {
        return "merchant_private_key"; // In production, this should be securely stored
    }
    
    // Generate wallet address
    public String generateWalletAddress(String userId) {
        String address = "WAL-" + userId + "-" + System.currentTimeMillis();
        walletAddresses.put(userId, address);
        return address;
    }
    
    // Validate wallet address
    public boolean validateWalletAddress(String address) {
        return walletAddresses.containsValue(address);
    }
    
    // Get wallet balance
    public BigDecimal getWalletBalance(String address) {
        return blockchain.calculateBalance(address);
    }
    
    // Get transaction history
    public List<Transaction> getTransactionHistory(String address) {
        return blockchain.getTransactionsByAddress(address);
    }
    
    // Get exchange rate
    public BigDecimal getExchangeRate(String cryptoCurrency) {
        return exchangeRates.getOrDefault(cryptoCurrency, BigDecimal.ZERO);
    }
    
    // Update exchange rates
    public void updateExchangeRates(Map<String, BigDecimal> newRates) {
        exchangeRates.putAll(newRates);
    }
    
    // Get supported cryptocurrencies
    public Set<String> getSupportedCurrencies() {
        return supportedCurrencies.keySet();
    }
    
    // Get cryptocurrency info
    public String getCryptoInfo(String cryptoCurrency) {
        return supportedCurrencies.getOrDefault(cryptoCurrency, "Unknown");
    }
    
    // Generate payment QR code
    public String generateQRCode(String address, BigDecimal amount, String cryptoCurrency) {
        StringBuilder qrData = new StringBuilder();
        qrData.append("crypto:").append(cryptoCurrency);
        qrData.append("?address=").append(address);
        qrData.append("&amount=").append(amount);
        return qrData.toString();
    }
    
    // Verify payment signature
    public boolean verifyPaymentSignature(String transactionId, String signature) {
        Transaction transaction = blockchain.getTransactionsByAddress("merchant")
            .stream()
            .filter(tx -> tx.getId().equals(transactionId))
            .findFirst()
            .orElse(null);
        
        if (transaction == null) return false;
        return transaction.isValid();
    }
    
    // Get payment status
    public String getPaymentStatus(String transactionId) {
        Transaction transaction = blockchain.getTransactionsByAddress("merchant")
            .stream()
            .filter(tx -> tx.getId().equals(transactionId))
            .findFirst()
            .orElse(null);
        
        if (transaction == null) return "NOT_FOUND";
        return transaction.isValid() ? "VALID" : "INVALID";
    }
    
    // Get transaction details
    public Transaction getTransactionDetails(String transactionId) {
        return blockchain.getTransactionsByAddress("merchant")
            .stream()
            .filter(tx -> tx.getId().equals(transactionId))
            .findFirst()
            .orElse(null);
    }
    
    // Get block details
    public Block getBlockDetails(String blockHash) {
        return blockchain.getChain()
            .stream()
            .filter(block -> block.getHash().equals(blockHash))
            .findFirst()
            .orElse(null);
    }
}
