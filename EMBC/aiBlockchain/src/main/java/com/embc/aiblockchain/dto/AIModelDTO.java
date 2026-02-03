package com.embc.aiblockchain.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AIModelDTO {
    private Long id;
    private String name;
    private String description;
    private String modelHash;
    private String ipfsHash;
    private BigDecimal price;
    private boolean isPublic;
    private boolean isAvailable;
    private String ownerAddress;
    private Long ownerId;
    private String ownerUsername;
    private Double averageRating;
    private Integer ratingCount;
    private Long createdAt;
    private Long updatedAt;
}
