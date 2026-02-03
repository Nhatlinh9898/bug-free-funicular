package com.embc.aiblockchain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

@Data
@ApiModel(description = "Data Transfer Object for Product")
public class ProductDTO {
    
    @ApiModelProperty(notes = "Product ID (auto-generated)")
    private Long id;
    
    @NotBlank(message = "Product name is required")
    @ApiModelProperty(notes = "Name of the product", required = true, example = "Smartphone X")
    private String name;
    
    @ApiModelProperty(notes = "Detailed product description", example = "Latest model with advanced features")
    private String description;
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @ApiModelProperty(notes = "Product price", required = true, example = "999.99")
    private BigDecimal price;
    
    @ApiModelProperty(notes = "URL to the product image", example = "/images/products/smartphone-x.jpg")
    private String imageUrl;
    
    @NotNull(message = "Stock quantity is required")
    @PositiveOrZero(message = "Stock quantity cannot be negative")
    @ApiModelProperty(notes = "Available quantity in stock", required = true, example = "100")
    private Integer stockQuantity;
    
    @ApiModelProperty(notes = "Product category", example = "Electronics")
    private String category;
    
    @ApiModelProperty(notes = "Whether the product is active and visible to customers", example = "true")
    private boolean active = true;
    
    @ApiModelProperty(notes = "SKU (Stock Keeping Unit) code for the product", example = "PRD-12345")
    private String sku;
    
    @ApiModelProperty(notes = "Product rating from 0 to 5", example = "4.5")
    private Double rating;
    
    @ApiModelProperty(notes = "Brand or manufacturer of the product", example = "TechBrand")
    private String brand;
    
    @ApiModelProperty(notes = "Country of origin", example = "Vietnam")
    private String origin;
    
    @ApiModelProperty(notes = "Warranty information", example = "1 year manufacturer warranty")
    private String warranty;
    
    @ApiModelProperty(notes = "Discount percentage (0-100)", example = "10")
    private Integer discount = 0;
    
    @ApiModelProperty(notes = "Whether the product is featured", example = "false")
    private boolean featured = false;
    
    @ApiModelProperty(notes = "Minimum order quantity", example = "1")
    private Integer minOrderQuantity = 1;
    
    @ApiModelProperty(notes = "Maximum order quantity (null for no limit)", example = "10")
    private Integer maxOrderQuantity;
    
    @ApiModelProperty(notes = "Weight of the product in grams", example = "200")
    private Integer weight;
    
    @ApiModelProperty(notes = "Additional product specifications in JSON format")
    private String specifications;
}
