package com.ecommerce.service.impl;

import com.ecommerce.model.Cart;
import com.ecommerce.dto.CartDTO;
import com.ecommerce.dto.CartItemDTO;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.service.CartService;
import com.ecommerce.exceptions.ResourceNotFoundException;
import com.ecommerce.exceptions.InvalidRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CartServiceImpl implements CartService {
    
    @Autowired
    private CartRepository cartRepository;
    
    @Override
    public CartDTO createCart(CartDTO cartDTO) {
        if (cartRepository.findByUserId(cartDTO.getUserId()).isPresent()) {
            throw new InvalidRequestException("Cart already exists for user");
        }
        
        Cart cart = new Cart();
        cart.setUserId(cartDTO.getUserId());
        cart.setSubtotal(0.0);
        cart.setTax(0.0);
        cart.setShipping(0.0);
        cart.setTotal(0.0);
        
        Cart savedCart = cartRepository.save(cart);
        return convertToDTO(savedCart);
    }
    
    @Override
    public CartDTO getCart(String id) {
        Cart cart = cartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", id));
        return convertToDTO(cart);
    }
    
    @Override
    public CartDTO getUserCart(String userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", userId));
        return convertToDTO(cart);
    }
    
    @Override
    public CartDTO addItemToCart(String cartId, CartItemDTO item) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", cartId));
        
        cart.addItem(item.getProductId(), item.getQuantity());
        Cart updatedCart = cartRepository.save(cart);
        return convertToDTO(updatedCart);
    }
    
    @Override
    public CartDTO updateItemQuantity(String cartId, String productId, int quantity) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", cartId));
        
        cart.updateItem(productId, quantity);
        Cart updatedCart = cartRepository.save(cart);
        return convertToDTO(updatedCart);
    }
    
    @Override
    public CartDTO removeItem(String cartId, String productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", cartId));
        
        cart.removeItem(productId);
        Cart updatedCart = cartRepository.save(cart);
        return convertToDTO(updatedCart);
    }
    
    @Override
    public CartDTO checkout(String cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", cartId));
        
        cart.checkout();
        Cart updatedCart = cartRepository.save(cart);
        return convertToDTO(updatedCart);
    }
    
    private CartDTO convertToDTO(Cart cart) {
        CartDTO cartDTO = new CartDTO();
        cartDTO.setId(cart.getId());
        cartDTO.setUserId(cart.getUserId());
        cartDTO.setSubtotal(cart.getSubtotal());
        cartDTO.setTax(cart.getTax());
        cartDTO.setShipping(cart.getShipping());
        cartDTO.setTotal(cart.getTotal());
        cartDTO.setCheckedOut(cart.isCheckedOut());
        cartDTO.setLastUpdated(cart.getLastUpdated());
        return cartDTO;
    }
}
