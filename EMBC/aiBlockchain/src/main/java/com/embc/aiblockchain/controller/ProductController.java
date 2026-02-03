package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.dto.ProductDTO;
import com.embc.aiblockchain.service.ProductService;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Api(tags = "Product Management", description = "APIs for managing products in the e-commerce system")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Create a new product", response = ProductDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 201, message = "Product created successfully"),
        @ApiResponse(code = 400, message = "Invalid input"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized")
    })
    public ResponseEntity<ProductDTO> createProduct(
            @ApiParam(value = "Product object that needs to be added", required = true)
            @Valid @RequestBody ProductDTO productDTO) {
        
        ProductDTO createdProduct = productService.createProduct(productDTO);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Update an existing product", response = ProductDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Product updated successfully"),
        @ApiResponse(code = 400, message = "Invalid input"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 404, message = "Product not found")
    })
    public ResponseEntity<ProductDTO> updateProduct(
            @ApiParam(value = "Product ID", required = true)
            @PathVariable Long id,
            @ApiParam(value = "Updated product object", required = true)
            @Valid @RequestBody ProductDTO productDTO) {
        
        ProductDTO updatedProduct = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(updatedProduct);
    }

    @GetMapping("/{id}")
    @ApiOperation(value = "Get product by ID", response = ProductDTO.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved product"),
        @ApiResponse(code = 404, message = "Product not found")
    })
    public ResponseEntity<ProductDTO> getProductById(
            @ApiParam(value = "Product ID", required = true)
            @PathVariable Long id) {
        
        ProductDTO productDTO = productService.getProductById(id);
        return ResponseEntity.ok(productDTO);
    }

    @GetMapping
    @ApiOperation(value = "Get all products with pagination", response = Page.class)
    @ApiResponses(value = {
        @ApiResponse(code = 200, message = "Successfully retrieved products")
    })
    public ResponseEntity<Map<String, Object>> getAllProducts(
            @ApiParam(value = "Page number (0-based)", defaultValue = "0")
            @RequestParam(defaultValue = "0") int page,
            @ApiParam(value = "Number of items per page", defaultValue = "10")
            @RequestParam(defaultValue = "10") int size,
            @ApiParam(value = "Sort by field (e.g., name,price,createdAt)", defaultValue = "id")
            @RequestParam(defaultValue = "id") String sortBy,
            @ApiParam(value = "Sort direction (asc, desc)", defaultValue = "asc")
            @RequestParam(defaultValue = "asc") String direction) {
        
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        
        Page<ProductDTO> productsPage = productService.getAllProducts(pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("products", productsPage.getContent());
        response.put("currentPage", productsPage.getNumber());
        response.put("totalItems", productsPage.getTotalElements());
        response.put("totalPages", productsPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    @ApiOperation(value = "Get all active products with pagination", response = Page.class)
    public ResponseEntity<Map<String, Object>> getActiveProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        
        Page<ProductDTO> productsPage = productService.getActiveProducts(pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("products", productsPage.getContent());
        response.put("currentPage", productsPage.getNumber());
        response.put("totalItems", productsPage.getTotalElements());
        response.put("totalPages", productsPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/category/{category}")
    @ApiOperation(value = "Get products by category with pagination")
    public ResponseEntity<Map<String, Object>> getProductsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductDTO> productsPage = productService.getProductsByCategory(category, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("products", productsPage.getContent());
        response.put("currentPage", productsPage.getNumber());
        response.put("totalItems", productsPage.getTotalElements());
        response.put("totalPages", productsPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @ApiOperation(value = "Search products by query string")
    public ResponseEntity<Map<String, Object>> searchProducts(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductDTO> productsPage = productService.searchProducts(query, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("products", productsPage.getContent());
        response.put("currentPage", productsPage.getNumber());
        response.put("totalItems", productsPage.getTotalElements());
        response.put("totalPages", productsPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/featured")
    @ApiOperation(value = "Get featured products")
    public ResponseEntity<List<ProductDTO>> getFeaturedProducts() {
        Pageable pageable = PageRequest.of(0, 10); // Get top 10 featured products
        List<ProductDTO> featuredProducts = productService.getFeaturedProducts(pageable);
        return ResponseEntity.ok(featuredProducts);
    }

    @GetMapping("/price-range")
    @ApiOperation(value = "Get products within a price range")
    public ResponseEntity<Map<String, Object>> getProductsByPriceRange(
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProductDTO> productsPage = productService.getProductsByPriceRange(minPrice, maxPrice, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("products", productsPage.getContent());
        response.put("currentPage", productsPage.getNumber());
        response.put("totalItems", productsPage.getTotalElements());
        response.put("totalPages", productsPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiOperation(value = "Delete a product")
    @ApiResponses(value = {
        @ApiResponse(code = 204, message = "Product deleted successfully"),
        @ApiResponse(code = 401, message = "Not authenticated"),
        @ApiResponse(code = 403, message = "Not authorized"),
        @ApiResponse(code = 404, message = "Product not found")
    })
    public ResponseEntity<Void> deleteProduct(
            @ApiParam(value = "Product ID", required = true)
            @PathVariable Long id) {
        
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/check-availability/{id}")
    @ApiOperation(value = "Check product availability")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @PathVariable Long id,
            @RequestParam int quantity) {
        
        boolean isAvailable = productService.isProductAvailable(id, quantity);
        Map<String, Object> response = new HashMap<>();
        response.put("productId", id);
        response.put("requestedQuantity", quantity);
        response.put("isAvailable", isAvailable);
        
        return ResponseEntity.ok(response);
    }
}
