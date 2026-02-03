package com.ecommerce.controller.store;

import com.ecommerce.model.store.Product;
import com.ecommerce.service.store.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Product Management", description = "APIs for managing products")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("@storeSecurityService.isStoreOwner(#storeId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Create a new product")
    public ResponseEntity<Product> createProduct(
            @RequestBody Product product,
            @RequestParam Long storeId,
            @RequestParam Long ownerId) {
        Product createdProduct = productService.createProduct(product, storeId, ownerId);
        return ResponseEntity.ok(createdProduct);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("@storeSecurityService.isProductOwner(#productId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Update a product")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long productId,
            @RequestBody Product product,
            @RequestParam Long ownerId) {
        Product updatedProduct = productService.updateProduct(productId, product, ownerId);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("@storeSecurityService.isProductOwner(#productId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Delete a product")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long productId,
            @RequestParam Long ownerId) {
        productService.deleteProduct(productId, ownerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{productId}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<Product> getProductById(@PathVariable Long productId) {
        Product product = productService.getProductById(productId);
        return ResponseEntity.ok(product);
    }

    @GetMapping
    @Operation(summary = "Get products by store ID with pagination")
    public ResponseEntity<Page<Product>> getProductsByStore(
            @RequestParam Long storeId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<Product> products = productService.getProductsByStore(storeId, pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/search")
    @Operation(summary = "Search products with filters")
    public ResponseEntity<Page<Product>> searchProducts(
            @RequestParam Long storeId,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Long categoryId,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<Product> products = productService.searchProducts(
                storeId, query, minPrice, maxPrice, categoryId, pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get products by category ID")
    public ResponseEntity<Page<Product>> getProductsByCategory(
            @PathVariable Long categoryId,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<Product> products = productService.getProductsByCategory(categoryId, pageable);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/featured")
    @Operation(summary = "Get featured products")
    public ResponseEntity<List<Product>> getFeaturedProducts(
            @RequestParam Long storeId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<Product> products = productService.getFeaturedProducts(storeId, limit);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/bestsellers")
    @Operation(summary = "Get best-selling products")
    public ResponseEntity<List<Product>> getBestSellers(
            @RequestParam Long storeId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<Product> products = productService.getBestSellers(storeId, limit);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/new-arrivals")
    @Operation(summary = "Get new arrival products")
    public ResponseEntity<List<Product>> getNewArrivals(
            @RequestParam Long storeId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<Product> products = productService.getNewArrivals(storeId, limit);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/on-sale")
    @Operation(summary = "Get products on sale")
    public ResponseEntity<List<Product>> getOnSaleProducts(
            @RequestParam Long storeId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<Product> products = productService.getOnSaleProducts(storeId, limit);
        return ResponseEntity.ok(products);
    }

    @PostMapping("/{productId}/status")
    @PreAuthorize("@storeSecurityService.isProductOwner(#productId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Update product status (active/inactive)")
    public ResponseEntity<Product> updateProductStatus(
            @PathVariable Long productId,
            @RequestParam boolean active,
            @RequestParam Long ownerId) {
        
        Product product = productService.updateProductStatus(productId, active, ownerId);
        return ResponseEntity.ok(product);
    }

    @PostMapping("/{productId}/stock")
    @PreAuthorize("@storeSecurityService.isProductOwner(#productId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Update product stock")
    public ResponseEntity<Product> updateProductStock(
            @PathVariable Long productId,
            @RequestParam int stockQuantity,
            @RequestParam Long ownerId) {
        
        Product product = productService.updateProductStock(productId, stockQuantity, ownerId);
        return ResponseEntity.ok(product);
    }

    @PostMapping("/{productId}/price")
    @PreAuthorize("@storeSecurityService.isProductOwner(#productId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Update product price")
    public ResponseEntity<Product> updateProductPrice(
            @PathVariable Long productId,
            @RequestParam(required = false) BigDecimal price,
            @RequestParam(required = false) BigDecimal discountPrice,
            @RequestParam Long ownerId) {
        
        Product product = productService.updateProductPrice(productId, price, discountPrice, ownerId);
        return ResponseEntity.ok(product);
    }

    @PostMapping("/{productId}/images")
    @PreAuthorize("@storeSecurityService.isProductOwner(#productId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Add an image to a product")
    public ResponseEntity<Product> addProductImage(
            @PathVariable Long productId,
            @RequestParam("image") MultipartFile image,
            @RequestParam(required = false, defaultValue = "false") boolean isPrimary,
            @RequestParam Long ownerId) {
        
        Product product = productService.addProductImage(productId, image, isPrimary, ownerId);
        return ResponseEntity.ok(product);
    }

    @DeleteMapping("/{productId}/images/{imageId}")
    @PreAuthorize("@storeSecurityService.isProductOwner(#productId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Remove an image from a product")
    public ResponseEntity<Void> removeProductImage(
            @PathVariable Long productId,
            @PathVariable Long imageId,
            @RequestParam Long ownerId) {
        
        productService.removeProductImage(productId, imageId, ownerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/related/{productId}")
    @Operation(summary = "Get related products")
    public ResponseEntity<List<Product>> getRelatedProducts(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "5") int limit) {
        
        List<Product> products = productService.getRelatedProducts(productId, limit);
        return ResponseEntity.ok(products);
    }

    @PostMapping("/{productId}/view")
    @Operation(summary = "Increment product view count")
    public ResponseEntity<Void> incrementProductViewCount(@PathVariable Long productId) {
        productService.increaseProductViewCount(productId);
        return ResponseEntity.ok().build();
    }
}
