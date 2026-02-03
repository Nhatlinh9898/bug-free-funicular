package com.embc.aiblockchain.dto;

import com.embc.aiblockchain.model.ModelPurchase;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ModelPurchaseDTO {
    private Long id;
    private String transactionHash;
    private BigDecimal price;
    private LocalDateTime purchaseDate;
    private Long modelId;
    private String modelName;
    private Long buyerId;
    private String buyerUsername;
    private ModelPurchase.LicenseType licenseType;
    private boolean isActive;
}
