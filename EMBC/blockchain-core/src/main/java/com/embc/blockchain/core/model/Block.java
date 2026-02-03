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
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.StandardCharsets;

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "blocks")
@NoArgsConstructor
public class Block {
    @Id
    private String hash;
    
    @Column(nullable = false)
    private String previousHash;
    
    @Column(nullable = false)
    private String data;
    
    @Column(nullable = false)
    private long timestamp;
    
    @Column(nullable = false)
    private int nonce;
    
    @Column(nullable = false)
    private int height;
    
    @Column(nullable = false)
    private int difficulty;
    
    @Column(nullable = false)
    private String minerAddress;
    
    @Column(nullable = false)
    private String networkId;
    
    @Column(nullable = false)
    private String consensusAlgorithm;
    
    @Column(nullable = false)
    private String version;
    
    @Column(nullable = false)
    private String status;
    
    @Column(nullable = false)
    private long validationTime;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant creationDate;
    
    @LastModifiedDate
    @Column(nullable = false)
    private Instant lastModifiedDate;
    
    @OneToMany(mappedBy = "block", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Transaction> transactions = new ArrayList<>();
    
    public Block(String previousHash, String data) {
        this.previousHash = previousHash;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
        this.height = 0;
        this.difficulty = 1;
        this.status = "pending";
        this.validationTime = 0;
        this.creationDate = Instant.now();
        this.lastModifiedDate = Instant.now();
    }
    
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
        transaction.setBlock(this);
    }
    
    public void calculateHash() {
        String dataToHash = previousHash + data + timestamp + nonce + height;
        hash = hash(dataToHash);
    }
    
    private String hash(String data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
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
    
    public boolean validate() {
        if (hash == null || hash.isEmpty()) return false;
        if (previousHash == null || previousHash.isEmpty()) return false;
        if (data == null || data.isEmpty()) return false;
        if (timestamp <= 0) return false;
        if (nonce < 0) return false;
        if (height < 0) return false;
        if (difficulty < 0) return false;
        if (minerAddress == null || minerAddress.isEmpty()) return false;
        if (networkId == null || networkId.isEmpty()) return false;
        if (consensusAlgorithm == null || consensusAlgorithm.isEmpty()) return false;
        if (version == null || version.isEmpty()) return false;
        if (status == null || status.isEmpty()) return false;
        if (validationTime < 0) return false;
        
        // Check if hash matches calculated hash
        String calculatedHash = hash(previousHash + data + timestamp + nonce + height);
        return hash.equals(calculatedHash);
    }
}
