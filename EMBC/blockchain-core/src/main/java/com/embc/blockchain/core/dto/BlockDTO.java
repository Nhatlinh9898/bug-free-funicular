package com.embc.blockchain.core.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BlockDTO {
    private String hash;
    private String previousHash;
    private String data;
    private long timestamp;
    private int nonce;
    private int height;
    private List<TransactionDTO> transactions;
    private int difficulty;
    private long validationTime;
    private String minerAddress;
    private int transactionCount;
    private String status;
    
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime creationDate;
    
    private String networkId;
    private String consensusAlgorithm;
    private String version;
}
