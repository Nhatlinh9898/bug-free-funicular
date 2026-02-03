package com.ecommerce.model.store;

import com.ecommerce.model.common.BaseEntity;
import lombok.*;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "product_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductCategory extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String name;
    
    private String description;
    private String imageUrl;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private ProductCategory parent;
    
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductCategory> children = new HashSet<>();
    
    @ManyToMany(mappedBy = "categories")
    private Set<Product> products = new HashSet<>();
    
    @Enumerated(EnumType.STRING)
    private StoreType storeType;
    
    private Integer displayOrder;
    private Boolean isActive;
    
    public void addChild(ProductCategory child) {
        children.add(child);
        child.setParent(this);
    }
    
    public void removeChild(ProductCategory child) {
        children.remove(child);
        child.setParent(null);
    }
}
