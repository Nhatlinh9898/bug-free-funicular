package com.ecommerce.model.store;

import com.ecommerce.model.common.BaseEntity;
import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "product_variants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductVariant extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    private String sku;
    private String name;
    private String value;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer stockQuantity;
    private String barcode;
    private String imageUrl;
    private Double weight;
    private String weightUnit;
    private Boolean isDefault;
}
