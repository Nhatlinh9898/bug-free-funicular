package com.ecommerce.model.store;

import com.ecommerce.model.common.BaseEntity;
import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseEntity {
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    private BigDecimal price;
    
    private BigDecimal discountPrice;
    private String sku;
    private String barcode;
    private String brand;
    private String unit;
    private Double weight;
    private String weightUnit;
    private Integer stockQuantity;
    private Integer minPurchaseQuantity;
    private Integer maxPurchaseQuantity;
    private String imageUrl;
    private String thumbnailUrl;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;
    
    @ManyToMany
    @JoinTable(
        name = "product_categories_mapping",
        joinColumns = @JoinColumn(name = "product_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<ProductCategory> categories = new HashSet<>();
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductVariant> variants = new HashSet<>();
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductImage> images = new HashSet<>();
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductAttribute> attributes = new HashSet<>();
    
    private Boolean isActive;
    private Boolean isFeatured;
    private Boolean isBestSeller;
    private Boolean isNewArrival;
    private Boolean isOnSale;
    private Float rating;
    private Integer reviewCount;
    private Integer salesCount;
    
    @Column(columnDefinition = "TEXT")
    private String specifications;
    
    @Column(columnDefinition = "TEXT")
    private String ingredients;
    
    @Column(columnDefinition = "TEXT")
    private String nutritionalInfo;
    
    @Column(columnDefinition = "TEXT")
    private String shippingInfo;
    
    @Column(columnDefinition = "TEXT")
    private String returnPolicy;
    
    @Column(columnDefinition = "TEXT")
    private String warrantyInfo;
    
    // Methods to manage relationships
    public void addCategory(ProductCategory category) {
        categories.add(category);
        category.getProducts().add(this);
    }
    
    public void removeCategory(ProductCategory category) {
        categories.remove(category);
        category.getProducts().remove(this);
    }
    
    public void addVariant(ProductVariant variant) {
        variants.add(variant);
        variant.setProduct(this);
    }
    
    public void removeVariant(ProductVariant variant) {
        variants.remove(variant);
        variant.setProduct(null);
    }
    
    public void addImage(ProductImage image) {
        images.add(image);
        image.setProduct(this);
    }
    
    public void removeImage(ProductImage image) {
        images.remove(image);
        image.setProduct(null);
    }
    
    public void addAttribute(ProductAttribute attribute) {
        attributes.add(attribute);
        attribute.setProduct(this);
    }
    
    public void removeAttribute(ProductAttribute attribute) {
        attributes.remove(attribute);
        attribute.setProduct(null);
    }
}
