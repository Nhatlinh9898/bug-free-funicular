package com.embc.aiblockchain.service;

import com.embc.aiblockchain.dto.ProductDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.Product;
import com.embc.aiblockchain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    /**
     * Create a new product
     */
    @Transactional
    public ProductDTO createProduct(ProductDTO productDTO) {
        // Check if SKU already exists
        if (productDTO.getSku() != null && productRepository.existsBySku(productDTO.getSku())) {
            throw new IllegalArgumentException("Product with SKU " + productDTO.getSku() + " already exists");
        }
        
        Product product = convertToEntity(productDTO);
        Product savedProduct = productRepository.save(product);
        return convertToDTO(savedProduct);
    }

    /**
     * Update an existing product
     */
    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        // Check if SKU is being changed to an existing one
        if (productDTO.getSku() != null && 
            !productDTO.getSku().equals(existingProduct.getSku()) && 
            productRepository.existsBySku(productDTO.getSku())) {
            throw new IllegalArgumentException("Product with SKU " + productDTO.getSku() + " already exists");
        }
        
        // Update fields
        modelMapper.map(productDTO, existingProduct);
        existingProduct.setId(id); // Ensure ID is not changed
        
        Product updatedProduct = productRepository.save(existingProduct);
        return convertToDTO(updatedProduct);
    }

    /**
     * Get a product by ID
     */
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return convertToDTO(product);
    }

    /**
     * Get all products with pagination
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
            .map(this::convertToDTO);
    }

    /**
     * Get active products with pagination
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> getActiveProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable)
            .map(this::convertToDTO);
    }

    /**
     * Get products by category
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsByCategory(String category, Pageable pageable) {
        return productRepository.findByCategoryAndActiveTrue(category, pageable)
            .map(this::convertToDTO);
    }

    /**
     * Search products by query string
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> searchProducts(String query, Pageable pageable) {
        return productRepository.search(query, pageable)
            .map(this::convertToDTO);
    }

    /**
     * Get featured products
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getFeaturedProducts(Pageable pageable) {
        return productRepository.findByFeaturedTrueAndActiveTrue(pageable)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get products in price range
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return productRepository.findByPriceBetweenAndActiveTrue(
                minPrice != null ? minPrice : BigDecimal.ZERO,
                maxPrice != null ? maxPrice : BigDecimal.valueOf(Double.MAX_VALUE),
                pageable)
            .map(this::convertToDTO);
    }

    /**
     * Delete a product
     */
    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    /**
     * Check product availability
     */
    @Transactional(readOnly = true)
    public boolean isProductAvailable(Long productId, int quantity) {
        return productRepository.findById(productId)
            .map(product -> product.getStockQuantity() >= quantity && product.isActive())
            .orElse(false);
    }

    /**
     * Update product stock
     */
    @Transactional
    public void updateStock(Long productId, int quantityChange) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
        
        int newStock = product.getStockQuantity() + quantityChange;
        if (newStock < 0) {
            throw new IllegalStateException("Insufficient stock for product: " + productId);
        }
        
        product.setStockQuantity(newStock);
        productRepository.save(product);
    }

    /**
     * Convert Entity to DTO
     */
    private ProductDTO convertToDTO(Product product) {
        return modelMapper.map(product, ProductDTO.class);
    }

    /**
     * Convert DTO to Entity
     */
    private Product convertToEntity(ProductDTO productDTO) {
        return modelMapper.map(productDTO, Product.class);
    }
}
