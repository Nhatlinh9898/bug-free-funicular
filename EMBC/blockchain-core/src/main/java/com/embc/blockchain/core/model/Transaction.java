package com.embc.blockchain.core.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.*;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SignatureException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "transactions")
@NoArgsConstructor
public class Transaction {
    @Id
    private String id;
    
    @Column(nullable = false)
    private String fromAddress;
    
    @Column(nullable = false)
    private String toAddress;
    
    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal amount;
    
    @Column(nullable = false)
    private String assetType;
    
    @Column(nullable = false)
    private String signature;
    
    @Column(nullable = false)
    private String status;
    
    @Column(nullable = false)
    private String blockHash;
    
    @Column(nullable = false)
    private int blockHeight;
    
    @Column(nullable = false)
    private String metadata;
    
    @ElementCollection
    private List<String> tags;
    
    @Column(nullable = false)
    private String networkId;
    
    @Column(nullable = false)
    private String transactionType;
    
    @Column(nullable = false)
    private String version;
    
    @Column(nullable = false)
    private String fee;
    
    @Column(nullable = false)
    private String memo;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant creationDate;
    
    @LastModifiedDate
    @Column(nullable = false)
    private Instant lastModifiedDate;
    
    @ManyToOne
    @JoinColumn(name = "block_hash", nullable = false, updatable = false)
    private Block block;
    
    public Transaction(String fromAddress, String toAddress, BigDecimal amount) {
        this.id = UUID.randomUUID().toString();
        this.fromAddress = fromAddress;
        this.toAddress = toAddress;
        this.amount = amount;
        this.status = "pending";
        this.creationDate = Instant.now();
        this.lastModifiedDate = Instant.now();
        this.tags = new ArrayList<>();
    }
    
    public void sign(String privateKey) {
        // Implementation of transaction signing
        // This would typically use ECDSA or similar algorithm
        // For now, we'll just generate a dummy signature
        signature = hash(fromAddress + toAddress + amount.toString());
    }
    
    public boolean verify() {
        // Implementation of transaction verification
        // This would typically verify the signature against the fromAddress
        // For now, we'll just check basic fields
        if (id == null || id.isEmpty()) return false;
        if (fromAddress == null || fromAddress.isEmpty()) return false;
        if (toAddress == null || toAddress.isEmpty()) return false;
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return false;
        if (assetType == null || assetType.isEmpty()) return false;
        if (signature == null || signature.isEmpty()) return false;
        if (status == null || status.isEmpty()) return false;
        if (blockHash == null || blockHash.isEmpty()) return false;
        if (blockHeight < 0) return false;
        if (networkId == null || networkId.isEmpty()) return false;
        if (transactionType == null || transactionType.isEmpty()) return false;
        if (version == null || version.isEmpty()) return false;
        if (fee == null || fee.isEmpty()) return false;
        
        return true;
    }
    
    private String hash(String data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing data", e);
        }
    }
}
