package com.ecommerce.service;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.commerce_ai.InventoryAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private InventoryAI inventoryAI;

    public Product addStock(String productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        product.addStock(quantity);
        return productRepository.save(product);
    }

    public Product removeStock(String productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        product.removeStock(quantity);
        return productRepository.save(product);
    }

    public int getStock(String productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return product.getStock();
    }

    public Page<Product> getAllStock(int page, int size) {
        return productRepository.findAll(PageRequest.of(page, size));
    }

    public Map<String, Object> forecastDemand(String productId, int days) {
        return inventoryAI.forecastDemand(productId, days);
    }

    public Map<String, Object> optimizeInventory() {
        return inventoryAI.optimizeInventory();
    }

    public Map<String, Object> getInventoryAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        analytics.put("totalValue", getInventoryValue());
        analytics.put("lowStockItems", getLowStockItems());
        analytics.put("highTurnoverItems", getHighTurnoverItems());
        analytics.put("categoryDistribution", getCategoryDistribution());
        analytics.put("forecastAccuracy", getForecastAccuracy());
        
        return analytics;
    }

    public void setAlertThreshold(String productId, int threshold) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        product.setAlertThreshold(threshold);
        productRepository.save(product);
    }

    private double getInventoryValue() {
        return productRepository.findAll()
                .stream()
                .mapToDouble(p -> p.getPrice() * p.getStock())
                .sum();
    }

    private List<Product> getLowStockItems() {
        return productRepository.findLowStockItems();
    }

    private List<Product> getHighTurnoverItems() {
        return productRepository.findHighTurnoverItems();
    }

    private Map<String, Integer> getCategoryDistribution() {
        return productRepository.getCategoryDistribution();
    }

    private double getForecastAccuracy() {
        return inventoryAI.getForecastAccuracy();
    }
}
