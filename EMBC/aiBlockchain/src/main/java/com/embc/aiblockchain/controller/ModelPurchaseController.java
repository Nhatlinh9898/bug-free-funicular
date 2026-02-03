package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.dto.ApiResponse;
import com.embc.aiblockchain.dto.ModelPurchaseDTO;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.security.CurrentUser;
import com.embc.aiblockchain.service.ModelPurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * REST controller for managing model purchases.
 */
@RestController
@RequestMapping("/api/purchases")
public class ModelPurchaseController {

    private final ModelPurchaseService modelPurchaseService;

    @Autowired
    public ModelPurchaseController(ModelPurchaseService modelPurchaseService) {
        this.modelPurchaseService = modelPurchaseService;
    }

    /**
     * POST /api/purchases : Purchase a model
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> purchaseModel(
            @RequestParam Long modelId,
            @RequestParam(required = false) String licenseType,
            @CurrentUser User buyer) {
        
        ModelPurchaseDTO purchase = modelPurchaseService.purchaseModel(modelId, buyer, licenseType);
        return ResponseEntity.ok(ApiResponse.success("Model purchased successfully", purchase));
    }

    /**
     * GET /api/purchases/user : Get all purchases by the current user
     */
    @GetMapping("/user")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getUserPurchases(
            @CurrentUser User user,
            Pageable pageable) {
        
        Page<ModelPurchaseDTO> purchases = modelPurchaseService.getUserPurchases(user, pageable);
        return ResponseEntity.ok(ApiResponse.success(purchases));
    }

    /**
     * GET /api/purchases/model/{modelId} : Get all purchases for a specific model (owner only)
     */
    @GetMapping("/model/{modelId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getModelPurchases(
            @PathVariable Long modelId,
            @CurrentUser User currentUser,
            Pageable pageable) {
        
        Page<ModelPurchaseDTO> purchases = modelPurchaseService.getModelPurchases(modelId, currentUser, pageable);
        return ResponseEntity.ok(ApiResponse.success(purchases));
    }

    /**
     * GET /api/purchases/{id} : Get a specific purchase by ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getPurchaseById(
            @PathVariable Long id,
            @CurrentUser User currentUser) {
        
        ModelPurchaseDTO purchase = modelPurchaseService.getPurchaseById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success(purchase));
    }

    /**
     * GET /api/purchases/revenue : Get total revenue for the current user (owner)
     */
    @GetMapping("/revenue")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getUserRevenue(@CurrentUser User user) {
        BigDecimal revenue = modelPurchaseService.calculateUserRevenue(user);
        return ResponseEntity.ok(ApiResponse.success("Revenue retrieved successfully", revenue));
    }

    /**
     * POST /api/purchases/{id}/refund : Request a refund for a purchase
     */
    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> requestRefund(
            @PathVariable Long id,
            @RequestParam(required = false) String reason,
            @CurrentUser User user) {
        
        modelPurchaseService.requestRefund(id, user, reason);
        return ResponseEntity.ok(ApiResponse.success("Refund requested successfully"));
    }
}
