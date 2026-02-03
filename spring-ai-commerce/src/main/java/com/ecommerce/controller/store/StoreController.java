package com.ecommerce.controller.store;

import com.ecommerce.model.store.Store;
import com.ecommerce.model.store.StoreType;
import com.ecommerce.service.store.StoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
@Tag(name = "Store Management", description = "APIs for managing stores")
public class StoreController {

    private final StoreService storeService;

    @PostMapping
    @PreAuthorize("hasRole('ROLE_MERCHANT') or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Create a new store")
    public ResponseEntity<Store> createStore(
            @RequestBody Store store,
            @RequestParam Long ownerId) {
        Store createdStore = storeService.createStore(store, ownerId);
        return ResponseEntity.ok(createdStore);
    }

    @PutMapping("/{storeId}")
    @PreAuthorize("@storeSecurityService.isStoreOwner(#storeId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Update a store")
    public ResponseEntity<Store> updateStore(
            @PathVariable Long storeId,
            @RequestBody Store store,
            @RequestParam Long ownerId) {
        Store updatedStore = storeService.updateStore(storeId, store, ownerId);
        return ResponseEntity.ok(updatedStore);
    }

    @DeleteMapping("/{storeId}")
    @PreAuthorize("@storeSecurityService.isStoreOwner(#storeId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Delete a store")
    public ResponseEntity<Void> deleteStore(
            @PathVariable Long storeId,
            @RequestParam Long ownerId) {
        storeService.deleteStore(storeId, ownerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{storeId}")
    @Operation(summary = "Get store by ID")
    public ResponseEntity<Store> getStoreById(@PathVariable Long storeId) {
        Store store = storeService.getStoreById(storeId);
        return ResponseEntity.ok(store);
    }

    @GetMapping
    @Operation(summary = "Get all stores with pagination")
    public ResponseEntity<Page<Store>> getAllStores(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<Store> stores = storeService.getAllStores(pageable);
        return ResponseEntity.ok(stores);
    }

    @GetMapping("/types/{storeType}")
    @Operation(summary = "Get stores by type")
    public ResponseEntity<Page<Store>> getStoresByType(
            @PathVariable StoreType storeType,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<Store> stores = storeService.getStoresByType(storeType, pageable);
        return ResponseEntity.ok(stores);
    }

    @GetMapping("/search")
    @Operation(summary = "Search stores with filters")
    public ResponseEntity<Page<Store>> searchStores(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) StoreType storeType,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radius,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<Store> stores = storeService.searchStores(
                query, storeType, latitude, longitude, radius, pageable);
        return ResponseEntity.ok(stores);
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find nearby stores")
    public ResponseEntity<List<Store>> findNearbyStores(
            @RequestParam StoreType storeType,
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(defaultValue = "5.0") Double radius) {
        
        List<Store> stores = storeService.findNearbyStores(storeType, latitude, longitude, radius);
        return ResponseEntity.ok(stores);
    }

    @GetMapping("/owner/{ownerId}")
    @PreAuthorize("#ownerId == principal.id or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Get stores by owner ID")
    public ResponseEntity<Page<Store>> getStoresByOwner(
            @PathVariable Long ownerId,
            @RequestParam(required = false) Boolean isActive,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<Store> stores = storeService.getStoresByOwner(ownerId, isActive, pageable);
        return ResponseEntity.ok(stores);
    }

    @PostMapping("/{storeId}/activate")
    @PreAuthorize("@storeSecurityService.isStoreOwner(#storeId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Activate a store")
    public ResponseEntity<Store> activateStore(
            @PathVariable Long storeId,
            @RequestParam Long ownerId) {
        Store store = storeService.activateStore(storeId, ownerId);
        return ResponseEntity.ok(store);
    }

    @PostMapping("/{storeId}/deactivate")
    @PreAuthorize("@storeSecurityService.isStoreOwner(#storeId, principal.id) or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Deactivate a store")
    public ResponseEntity<Store> deactivateStore(
            @PathVariable Long storeId,
            @RequestParam Long ownerId) {
        Store store = storeService.deactivateStore(storeId, ownerId);
        return ResponseEntity.ok(store);
    }

    @PostMapping("/{storeId}/feature")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Feature or unfeature a store (Admin only)")
    public ResponseEntity<Store> featureStore(
            @PathVariable Long storeId,
            @RequestParam boolean featured) {
        Store store = storeService.featureStore(storeId, featured);
        return ResponseEntity.ok(store);
    }

    @GetMapping("/types")
    @Operation(summary = "Get all active store types")
    public ResponseEntity<List<StoreType>> getActiveStoreTypes() {
        List<StoreType> storeTypes = storeService.getActiveStoreTypes();
        return ResponseEntity.ok(storeTypes);
    }
}
