package com.ecommerce.service;

import com.ecommerce.model.Cart;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.commerce_ai.RecommendationAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CartService {
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private RecommendationAI recommendationAI;

    public Cart addToCart(String productId, String userId, int quantity) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElse(new Cart(userId));
        
        cart.addItem(productId, quantity);
        return cartRepository.save(cart);
    }

    public Cart getCart(String userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
    }

    public Cart updateCart(String userId, String productId, int quantity) {
        Cart cart = getCart(userId);
        cart.updateItem(productId, quantity);
        return cartRepository.save(cart);
    }

    public void removeFromCart(String userId, String productId) {
        Cart cart = getCart(userId);
        cart.removeItem(productId);
        cartRepository.save(cart);
    }

    public Map<String, Object> checkout(String userId, String paymentMethod) {
        Cart cart = getCart(userId);
        Map<String, Object> response = new HashMap<>();
        
        // Implement checkout logic
        response.put("orderId", "ORDER_" + System.currentTimeMillis());
        response.put("totalAmount", cart.getTotalAmount());
        response.put("paymentMethod", paymentMethod);
        response.put("status", "success");
        
        return response;
    }

    public List<Product> getCartRecommendations(String userId) {
        Cart cart = getCart(userId);
        return recommendationAI.getCartRecommendations(cart.getItems());
    }

    public Map<String, Object> getCartAnalytics(String userId) {
        Cart cart = getCart(userId);
        Map<String, Object> analytics = new HashMap<>();
        
        analytics.put("totalItems", cart.getItems().size());
        analytics.put("totalAmount", cart.getTotalAmount());
        analytics.put("averageItemPrice", cart.getAverageItemPrice());
        analytics.put("mostExpensiveItem", cart.getMostExpensiveItem());
        analytics.put("categoriesDistribution", cart.getCategoriesDistribution());
        
        return analytics;
    }
}
