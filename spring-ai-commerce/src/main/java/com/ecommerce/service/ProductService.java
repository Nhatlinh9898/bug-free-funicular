package com.ecommerce.service;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.commerce_ai.RecommendationAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private RecommendationAI recommendationAI;

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product getProduct(String productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Page<Product> getAllProducts(int page, int size) {
        return productRepository.findAll(PageRequest.of(page, size));
    }

    public Product updateProduct(String productId, Product product) {
        Product existingProduct = getProduct(productId);
        existingProduct.setName(product.getName());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setStock(product.getStock());
        existingProduct.setCategory(product.getCategory());
        return productRepository.save(existingProduct);
    }

    public void deleteProduct(String productId) {
        productRepository.deleteById(productId);
    }

    public Product uploadProductImage(String productId, MultipartFile image) {
        Product product = getProduct(productId);
        // Implement image upload logic
        return productRepository.save(product);
    }

    public Page<Product> searchProducts(String query, int page, int size) {
        return productRepository.searchProducts(query, PageRequest.of(page, size));
    }

    public List<Product> getRecommendations(String userId, int count) {
        return recommendationAI.getRecommendations(userId, count);
    }

    public Map<String, Object> getProductAnalytics(String productId) {
        Product product = getProduct(productId);
        Map<String, Object> analytics = new HashMap<>();
        
        // Add analytics data
        analytics.put("sales", product.getSales());
        analytics.put("views", product.getViews());
        analytics.put("ratings", product.getRatings());
        analytics.put("revenue", product.getPrice() * product.getSales());
        
        return analytics;
    }
}
