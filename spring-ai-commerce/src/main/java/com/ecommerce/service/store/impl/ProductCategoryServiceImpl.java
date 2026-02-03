package com.ecommerce.service.store.impl;

import com.ecommerce.exception.ResourceExistsException;
import com.ecommerce.exception.ResourceInUseException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.store.Product;
import com.ecommerce.model.store.ProductCategory;
import com.ecommerce.model.store.StoreType;
import com.ecommerce.repository.store.ProductCategoryRepository;
import com.ecommerce.repository.store.ProductRepository;
import com.ecommerce.service.store.ProductCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductCategoryServiceImpl implements ProductCategoryService {

    private final ProductCategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    // Add file storage service for image handling

    @Override
    @Transactional
    public ProductCategory createCategory(ProductCategory category, Long parentId, StoreType storeType) {
        // Check if category with the same name and store type already exists
        if (categoryRepository.existsByNameAndStoreType(category.getName(), storeType)) {
            throw new ResourceExistsException("Category with name " + category.getName() + " already exists");
        }

        // Set store type and parent category if provided
        category.setStoreType(storeType);
        
        if (parentId != null) {
            ProductCategory parent = getCategoryById(parentId);
            category.setParent(parent);
            parent.getChildren().add(category);
        }

        // Set default values
        category.setActive(true);
        
        // Set display order if not provided
        if (category.getDisplayOrder() == null) {
            Integer maxOrder = categoryRepository.findMaxDisplayOrderByParentIdAndStoreType(parentId, storeType);
            category.setDisplayOrder(maxOrder != null ? maxOrder + 1 : 1);
        }

        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public ProductCategory updateCategory(Long categoryId, ProductCategory category, Long parentId) {
        ProductCategory existingCategory = getCategoryById(categoryId);
        
        // Check if name is being changed and if the new name is already taken
        if (!existingCategory.getName().equals(category.getName()) && 
            categoryRepository.existsByNameAndStoreTypeAndIdNot(
                category.getName(), existingCategory.getStoreType(), categoryId)) {
            throw new ResourceExistsException("Category with name " + category.getName() + " already exists");
        }
        
        // Update fields
        existingCategory.setName(category.getName());
        existingCategory.setDescription(category.getDescription());
        existingCategory.setDisplayOrder(category.getDisplayOrder());
        
        // Handle parent category change
        if (parentId != null) {
            if (existingCategory.getParent() == null || 
                !existingCategory.getParent().getId().equals(parentId)) {
                
                // Prevent circular reference
                if (isCircularReference(categoryId, parentId)) {
                    throw new IllegalArgumentException("Circular reference detected in category hierarchy");
                }
                
                ProductCategory newParent = getCategoryById(parentId);
                
                // Remove from old parent's children
                if (existingCategory.getParent() != null) {
                    existingCategory.getParent().getChildren().remove(existingCategory);
                }
                
                // Add to new parent's children
                existingCategory.setParent(newParent);
                newParent.getChildren().add(existingCategory);
            }
        } else if (existingCategory.getParent() != null) {
            // Remove from parent's children if parent is being removed
            existingCategory.getParent().getChildren().remove(existingCategory);
            existingCategory.setParent(null);
        }
        
        return categoryRepository.save(existingCategory);
    }

    @Override
    @Transactional
    public void deleteCategory(Long categoryId) {
        ProductCategory category = getCategoryById(categoryId);
        
        // Check if category is in use
        if (isCategoryInUse(categoryId)) {
            throw new ResourceInUseException("Cannot delete category that is in use by products");
        }
        
        // Delete children recursively
        deleteCategoryRecursive(category);
    }
    
    private void deleteCategoryRecursive(ProductCategory category) {
        // Delete children first
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            // Create a copy to avoid ConcurrentModificationException
            List<ProductCategory> children = new ArrayList<>(category.getChildren());
            for (ProductCategory child : children) {
                deleteCategoryRecursive(child);
            }
        }
        
        // Remove from parent's children
        if (category.getParent() != null) {
            category.getParent().getChildren().remove(category);
        }
        
        // Delete the category
        categoryRepository.delete(category);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductCategory getCategoryById(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductCategory> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductCategory> getRootCategories(StoreType storeType) {
        return categoryRepository.findByStoreTypeAndParentIsNull(storeType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductCategory> getChildCategories(Long parentId) {
        return categoryRepository.findByParentId(parentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductCategory> getCategoriesByStoreType(StoreType storeType) {
        return categoryRepository.findByStoreType(storeType);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductCategory> searchCategories(String query, StoreType storeType, Pageable pageable) {
        return categoryRepository.findByNameContainingIgnoreCaseAndStoreType(query, storeType, pageable);
    }

    @Override
    @Transactional
    public ProductCategory updateCategoryStatus(Long categoryId, boolean active) {
        ProductCategory category = getCategoryById(categoryId);
        category.setActive(active);
        
        // If deactivating, also deactivate all children
        if (!active && category.getChildren() != null) {
            for (ProductCategory child : category.getChildren()) {
                updateCategoryStatus(child.getId(), false);
            }
        }
        
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public ProductCategory updateCategoryImage(Long categoryId, MultipartFile image) {
        ProductCategory category = getCategoryById(categoryId);
        
        // TODO: Implement file upload logic and get image URL
        String imageUrl = ""; // Get URL after upload
        
        category.setImageUrl(imageUrl);
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void moveCategory(Long categoryId, Long newParentId) {
        ProductCategory category = getCategoryById(categoryId);
        
        // Prevent moving to self or to a descendant
        if (categoryId.equals(newParentId) || 
            (newParentId != null && isDescendant(category, newParentId))) {
            throw new IllegalArgumentException("Invalid parent category: cannot move category to itself or to a descendant");
        }
        
        // If newParentId is null, make it a root category
        if (newParentId == null) {
            if (category.getParent() != null) {
                category.getParent().getChildren().remove(category);
                category.setParent(null);
            }
        } else {
            ProductCategory newParent = getCategoryById(newParentId);
            
            // If parent is not changing, do nothing
            if (newParent.equals(category.getParent())) {
                return;
            }
            
            // Remove from old parent's children
            if (category.getParent() != null) {
                category.getParent().getChildren().remove(category);
            }
            
            // Add to new parent's children
            category.setParent(newParent);
            newParent.getChildren().add(category);
        }
        
        categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void reorderCategories(List<Long> categoryIdsInOrder) {
        if (categoryIdsInOrder == null || categoryIdsInOrder.isEmpty()) {
            return;
        }
        
        // Get all categories to update
        List<ProductCategory> categories = categoryRepository.findAllById(categoryIdsInOrder);
        
        if (categories.size() != categoryIdsInOrder.size()) {
            throw new ResourceNotFoundException("One or more categories not found");
        }
        
        // Create a map of ID to category for quick lookup
        Map<Long, ProductCategory> categoryMap = categories.stream()
                .collect(Collectors.toMap(ProductCategory::getId, c -> c));
        
        // Update display order based on the provided list order
        for (int i = 0; i < categoryIdsInOrder.size(); i++) {
            Long categoryId = categoryIdsInOrder.get(i);
            ProductCategory category = categoryMap.get(categoryId);
            category.setDisplayOrder(i + 1);
        }
        
        categoryRepository.saveAll(categories);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductCategory> getCategoryPath(Long categoryId) {
        List<ProductCategory> path = new ArrayList<>();
        ProductCategory current = getCategoryById(categoryId);
        
        // Add all ancestors to the path
        while (current != null) {
            path.add(0, current); // Add to beginning to maintain order from root to leaf
            current = current.getParent();
        }
        
        return path;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductCategory> getCategoryTree(StoreType storeType) {
        List<ProductCategory> rootCategories = categoryRepository.findByStoreTypeAndParentIsNull(storeType);
        
        // Load children recursively
        return rootCategories.stream()
                .map(this::loadChildrenRecursively)
                .collect(Collectors.toList());
    }
    
    private ProductCategory loadChildrenRecursively(ProductCategory category) {
        List<ProductCategory> children = categoryRepository.findByParentId(category.getId());
        if (children != null && !children.isEmpty()) {
            category.setChildren(children.stream()
                    .map(this::loadChildrenRecursively)
                    .collect(Collectors.toList()));
        }
        return category;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isCategoryInUse(Long categoryId) {
        return productRepository.countByCategoryId(categoryId) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndStoreType(String name, StoreType storeType) {
        return categoryRepository.existsByNameAndStoreType(name, storeType);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByNameAndStoreTypeAndIdNot(String name, StoreType storeType, Long id) {
        return categoryRepository.existsByNameAndStoreTypeAndIdNot(name, storeType, id);
    }
    
    // Helper methods
    private boolean isCircularReference(Long categoryId, Long potentialParentId) {
        if (categoryId.equals(potentialParentId)) {
            return true;
        }
        
        ProductCategory current = getCategoryById(potentialParentId);
        while (current.getParent() != null) {
            if (current.getParent().getId().equals(categoryId)) {
                return true;
            }
            current = current.getParent();
        }
        
        return false;
    }
    
    private boolean isDescendant(ProductCategory category, Long potentialAncestorId) {
        ProductCategory current = category.getParent();
        while (current != null) {
            if (current.getId().equals(potentialAncestorId)) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }
}
