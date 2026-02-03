package com.ecommerce.controller.store;

import com.ecommerce.model.store.ProductCategory;
import com.ecommerce.model.store.StoreType;
import com.ecommerce.service.store.ProductCategoryService;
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

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Category Management", description = "APIs for managing product categories")
public class ProductCategoryController {

    private final ProductCategoryService categoryService;

    @PostMapping
    @PreAuthorize("hasRole('ROLE_MERCHANT') or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Create a new category")
    public ResponseEntity<ProductCategory> createCategory(
            @RequestBody ProductCategory category,
            @RequestParam(required = false) Long parentId,
            @RequestParam StoreType storeType) {
        
        ProductCategory createdCategory = categoryService.createCategory(category, parentId, storeType);
        return ResponseEntity.ok(createdCategory);
    }

    @PutMapping("/{categoryId}")
    @PreAuthorize("hasRole('ROLE_MERCHANT') or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Update a category")
    public ResponseEntity<ProductCategory> updateCategory(
            @PathVariable Long categoryId,
            @RequestBody ProductCategory category,
            @RequestParam(required = false) Long parentId) {
        
        ProductCategory updatedCategory = categoryService.updateCategory(categoryId, category, parentId);
        return ResponseEntity.ok(updatedCategory);
    }

    @DeleteMapping("/{categoryId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Delete a category (Admin only)")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long categoryId) {
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{categoryId}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<ProductCategory> getCategoryById(@PathVariable Long categoryId) {
        ProductCategory category = categoryService.getCategoryById(categoryId);
        return ResponseEntity.ok(category);
    }

    @GetMapping
    @Operation(summary = "Get all categories")
    public ResponseEntity<List<ProductCategory>> getAllCategories() {
        List<ProductCategory> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/roots")
    @Operation(summary = "Get root categories by store type")
    public ResponseEntity<List<ProductCategory>> getRootCategories(
            @RequestParam StoreType storeType) {
        
        List<ProductCategory> categories = categoryService.getRootCategories(storeType);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{parentId}/children")
    @Operation(summary = "Get child categories by parent ID")
    public ResponseEntity<List<ProductCategory>> getChildCategories(
            @PathVariable Long parentId) {
        
        List<ProductCategory> categories = categoryService.getChildCategories(parentId);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/store-type/{storeType}")
    @Operation(summary = "Get categories by store type")
    public ResponseEntity<List<ProductCategory>> getCategoriesByStoreType(
            @PathVariable StoreType storeType) {
        
        List<ProductCategory> categories = categoryService.getCategoriesByStoreType(storeType);
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/search")
    @Operation(summary = "Search categories")
    public ResponseEntity<Page<ProductCategory>> searchCategories(
            @RequestParam String query,
            @RequestParam StoreType storeType,
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<ProductCategory> categories = categoryService.searchCategories(query, storeType, pageable);
        return ResponseEntity.ok(categories);
    }

    @PostMapping("/{categoryId}/status")
    @PreAuthorize("hasRole('ROLE_MERCHANT') or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Update category status (active/inactive)")
    public ResponseEntity<ProductCategory> updateCategoryStatus(
            @PathVariable Long categoryId,
            @RequestParam boolean active) {
        
        ProductCategory category = categoryService.updateCategoryStatus(categoryId, active);
        return ResponseEntity.ok(category);
    }

    @PostMapping("/{categoryId}/image")
    @PreAuthorize("hasRole('ROLE_MERCHANT') or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Upload category image")
    public ResponseEntity<ProductCategory> uploadCategoryImage(
            @PathVariable Long categoryId,
            @RequestParam("image") MultipartFile image) {
        
        ProductCategory category = categoryService.updateCategoryImage(categoryId, image);
        return ResponseEntity.ok(category);
    }

    @PostMapping("/{categoryId}/move")
    @PreAuthorize("hasRole('ROLE_MERCHANT') or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Move category to a new parent")
    public ResponseEntity<Void> moveCategory(
            @PathVariable Long categoryId,
            @RequestParam(required = false) Long newParentId) {
        
        categoryService.moveCategory(categoryId, newParentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reorder")
    @PreAuthorize("hasRole('ROLE_MERCHANT') or hasRole('ROLE_ADMIN')")
    @Operation(summary = "Reoder categories")
    public ResponseEntity<Void> reorderCategories(
            @RequestBody List<Long> categoryIdsInOrder) {
        
        categoryService.reorderCategories(categoryIdsInOrder);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{categoryId}/path")
    @Operation(summary = "Get category path from root to the specified category")
    public ResponseEntity<List<ProductCategory>> getCategoryPath(
            @PathVariable Long categoryId) {
        
        List<ProductCategory> path = categoryService.getCategoryPath(categoryId);
        return ResponseEntity.ok(path);
    }

    @GetMapping("/tree")
    @Operation(summary = "Get category tree for a store type")
    public ResponseEntity<List<ProductCategory>> getCategoryTree(
            @RequestParam StoreType storeType) {
        
        List<ProductCategory> tree = categoryService.getCategoryTree(storeType);
        return ResponseEntity.ok(tree);
    }
}
