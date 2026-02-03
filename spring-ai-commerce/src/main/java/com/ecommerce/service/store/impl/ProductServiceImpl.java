package com.ecommerce.service.store.impl;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.exception.UnauthorizedAccessException;
import com.ecommerce.model.store.*;
import com.ecommerce.repository.store.ProductCategoryRepository;
import com.ecommerce.repository.store.ProductRepository;
import com.ecommerce.repository.store.StoreRepository;
import com.ecommerce.service.store.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;
    private final ProductCategoryRepository categoryRepository;
    // Add other repositories as needed

    @Override
    @Transactional
    public Product createProduct(Product product, Long storeId, Long ownerId) {
        Store store = getStoreAndValidateOwnership(storeId, ownerId);
        
        product.setStore(store);
        product.setActive(true);
        
        // Set default values if not provided
        if (product.getStockQuantity() == null) product.setStockQuantity(0);
        if (product.getMinPurchaseQuantity() == null) product.setMinPurchaseQuantity(1);
        if (product.getMaxPurchaseQuantity() == null) product.setMaxPurchaseQuantity(100);
        
        // Save the product first to generate ID
        Product savedProduct = productRepository.save(product);
        
        // Handle product variants if any
        if (product.getVariants() != null && !product.getVariants().isEmpty()) {
            for (ProductVariant variant : product.getVariants()) {
                variant.setProduct(savedProduct);
                // Set variant defaults if needed
                if (variant.getPrice() == null) {
                    variant.setPrice(savedProduct.getPrice());
                }
                if (variant.getStockQuantity() == null) {
                    variant.setStockQuantity(savedProduct.getStockQuantity());
                }
            }
        }
        
        return productRepository.save(savedProduct);
    }

    @Override
    @Transactional
    public Product updateProduct(Long productId, Product product, Long ownerId) {
        Product existingProduct = getProductAndValidateOwnership(productId, ownerId);
        
        // Update only allowed fields
        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setDiscountPrice(product.getDiscountPrice());
        existingProduct.setSku(product.getSku());
        existingProduct.setBarcode(product.getBarcode());
        existingProduct.setBrand(product.getBrand());
        existingProduct.setUnit(product.getUnit());
        existingProduct.setWeight(product.getWeight());
        existingProduct.setWeightUnit(product.getWeightUnit());
        existingProduct.setStockQuantity(product.getStockQuantity());
        existingProduct.setMinPurchaseQuantity(product.getMinPurchaseQuantity());
        existingProduct.setMaxPurchaseQuantity(product.getMaxPurchaseQuantity());
        existingProduct.setImageUrl(product.getImageUrl());
        existingProduct.setThumbnailUrl(product.getThumbnailUrl());
        existingProduct.setSpecifications(product.getSpecifications());
        existingProduct.setIngredients(product.getIngredients());
        existingProduct.setNutritionalInfo(product.getNutritionalInfo());
        existingProduct.setShippingInfo(product.getShippingInfo());
        existingProduct.setReturnPolicy(product.getReturnPolicy());
        existingProduct.setWarrantyInfo(product.getWarrantyInfo());
        
        // Update status flags
        if (product.getIsActive() != null) {
            existingProduct.setIsActive(product.getIsActive());
        }
        if (product.getIsFeatured() != null) {
            existingProduct.setIsFeatured(product.getIsFeatured());
        }
        if (product.getIsBestSeller() != null) {
            existingProduct.setIsBestSeller(product.getIsBestSeller());
        }
        if (product.getIsNewArrival() != null) {
            existingProduct.setIsNewArrival(product.getIsNewArrival());
        }
        if (product.getIsOnSale() != null) {
            existingProduct.setIsOnSale(product.getIsOnSale());
        }
        
        return productRepository.save(existingProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long productId, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        productRepository.delete(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> getProductsByStore(Long storeId, Pageable pageable) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + storeId));
        return productRepository.findByStore(store, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> searchProducts(
            Long storeId,
            String query,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long categoryId,
            Pageable pageable
    ) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + storeId));
        
        // Set default values
        if (minPrice == null) minPrice = BigDecimal.ZERO;
        if (maxPrice == null) maxPrice = BigDecimal.valueOf(Double.MAX_VALUE);
        
        if (query != null && !query.isEmpty()) {
            return productRepository.searchProductsWithQuery(
                    store, query, minPrice, maxPrice, categoryId, pageable);
        } else {
            return productRepository.searchProducts(store, minPrice, maxPrice, categoryId, pageable);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> getProductsByCategory(Long categoryId, Pageable pageable) {
        ProductCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
        return productRepository.findByCategory(category, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getFeaturedProducts(Long storeId, int limit) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + storeId));
        return productRepository.findByStoreAndIsActiveAndIsFeaturedTrue(store, true, 
                Pageable.ofSize(limit)).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getBestSellers(Long storeId, int limit) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + storeId));
        return productRepository.findByStoreAndIsActiveAndIsBestSellerTrue(store, true, 
                Pageable.ofSize(limit)).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getNewArrivals(Long storeId, int limit) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + storeId));
        return productRepository.findByStoreAndIsActiveAndIsNewArrivalTrue(store, true, 
                Pageable.ofSize(limit)).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getOnSaleProducts(Long storeId, int limit) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + storeId));
        return productRepository.findByStoreAndIsActiveAndIsOnSaleTrue(store, true, 
                Pageable.ofSize(limit)).getContent();
    }

    @Override
    @Transactional
    public Product updateProductStatus(Long productId, boolean active, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        product.setIsActive(active);
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Product updateProductStock(Long productId, int stockQuantity, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        product.setStockQuantity(stockQuantity);
        
        // Update stock status based on quantity
        if (stockQuantity > 0 && !product.getIsActive()) {
            product.setIsActive(true);
        } else if (stockQuantity <= 0 && product.getIsActive()) {
            product.setIsActive(false);
        }
        
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Product updateProductPrice(Long productId, BigDecimal price, BigDecimal discountPrice, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        
        if (price != null) {
            product.setPrice(price);
        }
        
        if (discountPrice != null) {
            product.setDiscountPrice(discountPrice);
            product.setIsOnSale(discountPrice.compareTo(price) < 0);
        }
        
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Product addProductImage(Long productId, MultipartFile image, boolean isPrimary, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        
        // TODO: Implement file upload logic and get image URL
        String imageUrl = ""; // Get URL after upload
        
        ProductImage productImage = new ProductImage();
        productImage.setImageUrl(imageUrl);
        productImage.setPrimary(isPrimary);
        productImage.setProduct(product);
        
        if (isPrimary) {
            // Set other images as non-primary
            product.getImages().forEach(img -> img.setPrimary(false));
        }
        
        product.getImages().add(productImage);
        
        // If this is the first image, set it as the main image
        if (product.getImageUrl() == null || product.getImageUrl().isEmpty()) {
            product.setImageUrl(imageUrl);
        }
        
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public void removeProductImage(Long productId, Long imageId, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        
        boolean removed = product.getImages().removeIf(image -> 
            image.getId().equals(imageId) && image.getProduct().getId().equals(productId)
        );
        
        if (!removed) {
            throw new ResourceNotFoundException("Image not found with id: " + imageId);
        }
        
        // If the removed image was the main image, set a new one if available
        if (product.getImages() != null && !product.getImages().isEmpty()) {
            ProductImage primaryImage = product.getImages().stream()
                    .filter(ProductImage::isPrimary)
                    .findFirst()
                    .orElse(product.getImages().get(0));
            
            product.setImageUrl(primaryImage.getImageUrl());
        } else {
            product.setImageUrl(null);
        }
        
        productRepository.save(product);
    }

    @Override
    @Transactional
    public Product addProductVariant(Long productId, Product variant, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        
        ProductVariant productVariant = new ProductVariant();
        // Map variant properties
        productVariant.setName(variant.getName());
        productVariant.setValue(variant.getDescription()); // Assuming description is used for variant value
        productVariant.setPrice(variant.getPrice());
        productVariant.setDiscountPrice(variant.getDiscountPrice());
        productVariant.setStockQuantity(variant.getStockQuantity());
        productVariant.setSku(variant.getSku());
        productVariant.setBarcode(variant.getBarcode());
        productVariant.setImageUrl(variant.getImageUrl());
        productVariant.setWeight(variant.getWeight());
        productVariant.setWeightUnit(variant.getWeightUnit());
        
        productVariant.setProduct(product);
        product.getVariants().add(productVariant);
        
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public void removeProductVariant(Long productId, Long variantId, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        
        boolean removed = product.getVariants().removeIf(variant -> 
            variant.getId().equals(variantId) && variant.getProduct().getId().equals(productId)
        );
        
        if (!removed) {
            throw new ResourceNotFoundException("Variant not found with id: " + variantId);
        }
        
        productRepository.save(product);
    }

    @Override
    @Transactional
    public Product addProductToCategory(Long productId, Long categoryId, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        ProductCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
        
        if (!product.getCategories().contains(category)) {
            product.getCategories().add(category);
            category.getProducts().add(product);
            categoryRepository.save(category);
        }
        
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public void removeProductFromCategory(Long productId, Long categoryId, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        ProductCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
        
        if (product.getCategories().remove(category)) {
            category.getProducts().remove(product);
            categoryRepository.save(category);
            productRepository.save(product);
        }
    }

    @Override
    @Transactional
    public Product updateProductAttribute(Long productId, Long attributeId, String name, String value, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        
        ProductAttribute attribute = product.getAttributes().stream()
                .filter(a -> a.getId().equals(attributeId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Attribute not found with id: " + attributeId));
        
        if (name != null) {
            attribute.setName(name);
        }
        
        if (value != null) {
            attribute.setValue(value);
        }
        
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public void deleteProductAttribute(Long productId, Long attributeId, Long ownerId) {
        Product product = getProductAndValidateOwnership(productId, ownerId);
        
        boolean removed = product.getAttributes().removeIf(attr -> 
            attr.getId().equals(attributeId) && attr.getProduct().getId().equals(productId)
        );
        
        if (!removed) {
            throw new ResourceNotFoundException("Attribute not found with id: " + attributeId);
        }
        
        productRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> getProductsByIds(List<Long> productIds, Pageable pageable) {
        return productRepository.findAllByIdIn(productIds, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getRelatedProducts(Long productId, int limit) {
        Product product = getProductById(productId);
        
        // Get products from the same categories, excluding the current product
        return productRepository.findRelatedProducts(
                product.getStore().getId(),
                product.getCategories().stream().map(ProductCategory::getId).collect(Collectors.toList()),
                productId,
                Pageable.ofSize(limit)
        ).getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getFrequentlyBoughtTogether(Long productId, int limit) {
        // TODO: Implement logic to find frequently bought together products
        // This would typically involve order history analysis
        return List.of();
    }

    @Override
    @Transactional
    public void updateProductRating(Long productId, float newRating) {
        Product product = getProductById(productId);
        
        // Calculate new average rating
        float currentRating = product.getRating() != null ? product.getRating() : 0;
        int reviewCount = product.getReviewCount() != null ? product.getReviewCount() : 0;
        
        float updatedRating = ((currentRating * reviewCount) + newRating) / (reviewCount + 1);
        
        product.setRating(updatedRating);
        product.setReviewCount(reviewCount + 1);
        
        productRepository.save(product);
    }

    @Override
    @Transactional
    public void increaseProductViewCount(Long productId) {
        // This method might be called frequently, so we use a direct update query
        productRepository.incrementViewCount(productId);
    }

    @Override
    @Transactional
    public void increaseProductSalesCount(Long productId, int quantity) {
        Product product = getProductById(productId);
        product.setSalesCount((product.getSalesCount() != null ? product.getSalesCount() : 0) + quantity);
        
        // Update stock if needed
        if (product.getStockQuantity() != null) {
            int newStock = product.getStockQuantity() - quantity;
            if (newStock < 0) {
                throw new IllegalStateException("Insufficient stock for product: " + productId);
            }
            product.setStockQuantity(newStock);
            
            // Update stock status
            if (newStock == 0 && product.getIsActive()) {
                product.setIsActive(false);
            }
        }
        
        productRepository.save(product);
    }
    
    // Helper method to validate product ownership
    private Product getProductAndValidateOwnership(Long productId, Long ownerId) {
        Product product = getProductById(productId);
        
        if (!product.getStore().getOwner().getId().equals(ownerId)) {
            throw new UnauthorizedAccessException("You are not authorized to modify this product");
        }
        
        return product;
    }
    
    // Helper method to validate store ownership
    private Store getStoreAndValidateOwnership(Long storeId, Long ownerId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + storeId));
        
        if (!store.getOwner().getId().equals(ownerId)) {
            throw new UnauthorizedAccessException("You are not authorized to modify this store");
        }
        
        return store;
    }
}
