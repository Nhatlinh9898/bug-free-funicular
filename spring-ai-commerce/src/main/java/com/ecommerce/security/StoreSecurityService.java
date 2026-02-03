package com.ecommerce.security;

import com.ecommerce.repository.store.ProductRepository;
import com.ecommerce.repository.store.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.expression.SecurityExpressionRoot;
import org.springframework.security.access.expression.method.MethodSecurityExpressionOperations;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Service for handling store and product security checks.
 * Used with Spring Security's @PreAuthorize annotations.
 */
@Service("storeSecurityService")
@RequiredArgsConstructor
public class StoreSecurityService {

    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;

    /**
     * Check if the current user is the owner of a store.
     * @param storeId The ID of the store to check
     * @param userId The ID of the user to verify as the owner
     * @return true if the user is the owner, false otherwise
     */
    public boolean isStoreOwner(Long storeId, Long userId) {
        if (storeId == null || userId == null) {
            return false;
        }
        return storeRepository.existsByIdAndOwnerId(storeId, userId);
    }

    /**
     * Check if the current user is the owner of a product's store.
     * @param productId The ID of the product to check
     * @param userId The ID of the user to verify as the owner
     * @return true if the user is the owner of the product's store, false otherwise
     */
    public boolean isProductOwner(Long productId, Long userId) {
        if (productId == null || userId == null) {
            return false;
        }
        return productRepository.existsByIdAndStoreOwnerId(productId, userId);
    }

    /**
     * Check if the current user is an admin.
     * @return true if the user has ROLE_ADMIN, false otherwise
     */
    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && 
               authentication.getAuthorities().stream()
                       .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    /**
     * Check if the current user is a merchant.
     * @return true if the user has ROLE_MERCHANT, false otherwise
     */
    public boolean isMerchant() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && 
               authentication.getAuthorities().stream()
                       .anyMatch(a -> a.getAuthority().equals("ROLE_MERCHANT"));
    }

    /**
     * Check if the current user is the owner of a store or an admin.
     * @param storeId The ID of the store to check
     * @return true if the user is the owner or an admin, false otherwise
     */
    public boolean isStoreOwnerOrAdmin(Long storeId) {
        if (isAdmin()) {
            return true;
        }
        
        Long currentUserId = getCurrentUserId();
        return currentUserId != null && isStoreOwner(storeId, currentUserId);
    }

    /**
     * Check if the current user is the owner of a product's store or an admin.
     * @param productId The ID of the product to check
     * @return true if the user is the owner or an admin, false otherwise
     */
    public boolean isProductOwnerOrAdmin(Long productId) {
        if (isAdmin()) {
            return true;
        }
        
        Long currentUserId = getCurrentUserId();
        return currentUserId != null && isProductOwner(productId, currentUserId);
    }

    /**
     * Get the current authenticated user's ID.
     * @return The user ID or null if not authenticated
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && 
            !(authentication.getPrincipal() instanceof String)) {
            try {
                // Assuming your UserDetails implementation has a method to get the user ID
                // Adjust this based on your actual UserDetails implementation
                return ((UserPrincipal) authentication.getPrincipal()).getId();
            } catch (ClassCastException e) {
                return null;
            }
        }
        return null;
    }
}

/**
 * Custom security expression root to use our StoreSecurityService in SpEL expressions.
 */
class CustomSecurityExpressionRoot extends SecurityExpressionRoot implements MethodSecurityExpressionOperations {

    private final StoreSecurityService storeSecurityService;
    private Object filterObject;
    private Object returnObject;

    public CustomSecurityExpressionRoot(Authentication authentication, StoreSecurityService storeSecurityService) {
        super(authentication);
        this.storeSecurityService = storeSecurityService;
    }

    public boolean isStoreOwner(Long storeId) {
        Long userId = getCurrentUserId();
        return userId != null && storeSecurityService.isStoreOwner(storeId, userId);
    }

    public boolean isProductOwner(Long productId) {
        Long userId = getCurrentUserId();
        return userId != null && storeSecurityService.isProductOwner(productId, userId);
    }

    public boolean isStoreOwnerOrAdmin(Long storeId) {
        return storeSecurityService.isStoreOwnerOrAdmin(storeId);
    }

    public boolean isProductOwnerOrAdmin(Long productId) {
        return storeSecurityService.isProductOwnerOrAdmin(productId);
    }

    private Long getCurrentUserId() {
        return storeSecurityService.getCurrentUserId();
    }

    @Override
    public void setFilterObject(Object filterObject) {
        this.filterObject = filterObject;
    }

    @Override
    public Object getFilterObject() {
        return filterObject;
    }

    @Override
    public void setReturnObject(Object returnObject) {
        this.returnObject = returnObject;
    }

    @Override
    public Object getReturnObject() {
        return returnObject;
    }

    @Override
    public Object getThis() {
        return this;
    }
}
