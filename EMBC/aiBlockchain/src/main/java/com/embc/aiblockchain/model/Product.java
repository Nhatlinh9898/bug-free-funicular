package com.embc.aiblockchain.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "products")
@ApiModel(description = "Product entity represents an item in the e-commerce system")
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ApiModelProperty(notes = "The database generated product ID")
    private Long id;
    
    @NotBlank(message = "Product name is required")
    @Column(nullable = false)
    @ApiModelProperty(notes = "Name of the product", required = true)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    @ApiModelProperty(notes = "Detailed product description")
    private String description;
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Column(nullable = false, precision = 10, scale = 2)
    @ApiModelProperty(notes = "Product price", required = true)
    private BigDecimal price;
    
    @ApiModelProperty(notes = "URL to the product image")
    private String imageUrl;
    
    @NotNull(message = "Stock quantity is required")
    @Column(nullable = false)
    @ApiModelProperty(notes = "Available quantity in stock", required = true)
    private Integer stockQuantity = 0;
    
    @Column(nullable = false)
    @ApiModelProperty(notes = "Product category")
    private String category;
    
    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    @ApiModelProperty(notes = "Date when the product was created")
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @ApiModelProperty(notes = "Date when the product was last updated")
    private LocalDateTime updatedAt;
    
    @Column(nullable = false)
    @ApiModelProperty(notes = "Whether the product is active and visible to customers")
    private boolean active = true;
    
    @ApiModelProperty(notes = "SKU (Stock Keeping Unit) code for the product")
    private String sku;
    
    @Column(precision = 3, scale = 2)
    @ApiModelProperty(notes = "Product rating from 0 to 5")
    private Double rating;
    
    @ApiModelProperty(notes = "Number of reviews for the product")
    private Integer reviewCount = 0;
    
    @Column(columnDefinition = "TEXT")
    @ApiModelProperty(notes = "Additional product specifications in JSON format")
    private String specifications;
    
    @ApiModelProperty(notes = "Weight of the product in grams")
    private Integer weight;
    
    @ApiModelProperty(notes = "Brand or manufacturer of the product")
    private String brand;
    
    @ApiModelProperty(notes = "Country of origin")
    private String origin;
    
    @ApiModelProperty(notes = "Warranty information")
    private String warranty;
    
    @ApiModelProperty(notes = "Discount percentage (0-100)")
    private Integer discount = 0;
    
    @ApiModelProperty(notes = "Whether the product is featured")
    private boolean featured = false;
    
    @ApiModelProperty(notes = "Minimum order quantity")
    private Integer minOrderQuantity = 1;
    
    @ApiModelProperty(notes = "Maximum order quantity")
    private Integer maxOrderQuantity;
    
    // Constructors, getters, and setters are handled by @Data from Lombok
}
