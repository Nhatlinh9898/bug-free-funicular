package com.ecommerce.model.store;

import com.ecommerce.model.common.BaseEntity;
import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "product_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImage extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(nullable = false)
    private String imageUrl;
    
    private String altText;
    private Integer displayOrder;
    private Boolean isPrimary;
}
