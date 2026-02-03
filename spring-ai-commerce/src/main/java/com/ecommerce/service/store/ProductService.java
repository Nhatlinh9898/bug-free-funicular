package com.ecommerce.service.store;

import com.ecommerce.model.store.Product;
import com.ecommerce.model.store.ProductCategory;
import com.ecommerce.model.store.Store;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    
    Product createProduct(Product product, Long storeId, Long ownerId);
    
    Product updateProduct(Long productId, Product product, Long ownerId);
    
    void deleteProduct(Long productId, Long ownerId);
    
    Product getProductById(Long productId);
    
    Page<Product> getProductsByStore(Long storeId, Pageable pageable);
    
    Page<Product> searchProducts(
            Long storeId,
            String query,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long categoryId,
            Pageable pageable
    );
    
    Page<Product> getProductsByCategory(Long categoryId, Pageable pageable);
    
    List<Product> getFeaturedProducts(Long storeId, int limit);
    
    List<Product> getBestSellers(Long storeId, int limit);
    
    List<Product> getNewArrivals(Long storeId, int limit);
    
    List<Product> getOnSaleProducts(Long storeId, int limit);
    
    Product updateProductStatus(Long productId, boolean active, Long ownerId);
    
    Product updateProductStock(Long productId, int stockQuantity, Long ownerId);
    
    Product updateProductPrice(Long productId, BigDecimal price, BigDecimal discountPrice, Long ownerId);
    
    Product addProductImage(Long productId, MultipartFile image, boolean isPrimary, Long ownerId);
    
    void removeProductImage(Long productId, Long imageId, Long ownerId);
    
    Product addProductVariant(Long productId, Product variant, Long ownerId);
    
    void removeProductVariant(Long productId, Long variantId, Long ownerId);
    
    Product addProductToCategory(Long productId, Long categoryId, Long ownerId);
    
    void removeProductFromCategory(Long productId, Long categoryId, Long ownerId);
    
    Product updateProductAttribute(Long productId, Long attributeId, String name, String value, Long ownerId);
    
    void deleteProductAttribute(Long productId, Long attributeId, Long ownerId);
    
    Page<Product> getProductsByIds(List<Long> productIds, Pageable pageable);
    
    List<Product> getRelatedProducts(Long productId, int limit);
    
    List<Product> getFrequentlyBoughtTogether(Long productId, int limit);
    
    void updateProductRating(Long productId, float newRating);
    
    void increaseProductViewCount(Long productId);
    
    void increaseProductSalesCount(Long productId, int quantity);
}
