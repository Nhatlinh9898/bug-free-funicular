package com.embc.blockchain.core.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TransactionDTO {
    private String id;
    private String fromAddress;
    private String toAddress;
    private BigDecimal amount;
    private String assetType;
    private String signature;
    private String status;
    private String blockHash;
    private int blockHeight;
    
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;
    
    private String metadata;
    private List<String> tags;
    private String networkId;
    private String transactionType;
    private String version;
    private String fee;
    private String memo;
}
