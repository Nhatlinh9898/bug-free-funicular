package com.embc.aiblockchain.dto;

import lombok.Data;

import java.util.Set;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String walletAddress;
    private boolean isActive;
    private Set<String> roles;
    private Long createdAt;
    private Long updatedAt;
    private Integer modelCount;
    private Integer purchaseCount;
    private BigDecimal totalEarned;
}
