package com.ecommerce.service.store;

import com.ecommerce.model.store.ProductCategory;
import com.ecommerce.model.store.StoreType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProductCategoryService {
    
    ProductCategory createCategory(ProductCategory category, Long parentId, StoreType storeType);
    
    ProductCategory updateCategory(Long categoryId, ProductCategory category, Long parentId);
    
    void deleteCategory(Long categoryId);
    
    ProductCategory getCategoryById(Long categoryId);
    
    List<ProductCategory> getAllCategories();
    
    List<ProductCategory> getRootCategories(StoreType storeType);
    
    List<ProductCategory> getChildCategories(Long parentId);
    
    List<ProductCategory> getCategoriesByStoreType(StoreType storeType);
    
    Page<ProductCategory> searchCategories(String query, StoreType storeType, Pageable pageable);
    
    ProductCategory updateCategoryStatus(Long categoryId, boolean active);
    
    ProductCategory updateCategoryImage(Long categoryId, MultipartFile image);
    
    void moveCategory(Long categoryId, Long newParentId);
    
    void reorderCategories(List<Long> categoryIdsInOrder);
    
    List<ProductCategory> getCategoryPath(Long categoryId);
    
    List<ProductCategory> getCategoryTree(StoreType storeType);
    
    boolean isCategoryInUse(Long categoryId);
    
    boolean existsByNameAndStoreType(String name, StoreType storeType);
    
    boolean existsByNameAndStoreTypeAndIdNot(String name, StoreType storeType, Long id);
}
