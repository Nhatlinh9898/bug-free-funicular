package com.embc.aiblockchain.repository.erp;

import com.embc.aiblockchain.model.erp.DocumentTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentTemplateRepository extends JpaRepository<DocumentTemplate, Long>, 
                                                 JpaSpecificationExecutor<DocumentTemplate> {
    
    /**
     * Find template by its unique code
     */
    Optional<DocumentTemplate> findByCode(String code);
    
    /**
     * Find all active templates
     */
    List<DocumentTemplate> findByActiveTrue();
    
    /**
     * Find templates by type
     */
    List<DocumentTemplate> findByTemplateType(DocumentTemplate.TemplateType templateType);
    
    /**
     * Find templates by document type
     */
    List<DocumentTemplate> findByDocumentType(DocumentTemplate.DocumentType documentType);
    
    /**
     * Find active templates by type
     */
    List<DocumentTemplate> findByTemplateTypeAndActiveTrue(DocumentTemplate.TemplateType templateType);
    
    /**
     * Find active templates by document type
     */
    List<DocumentTemplate> findByDocumentTypeAndActiveTrue(DocumentTemplate.DocumentType documentType);
    
    /**
     * Find templates by category
     */
    List<DocumentTemplate> findByCategory(String category);
    
    /**
     * Find templates by tag (using JSONB contains)
     */
    @Query("SELECT t FROM DocumentTemplate t WHERE t.active = true AND lower(t.tags) LIKE lower(concat('%', :tag, '%'))")
    List<DocumentTemplate> findByTag(@Param("tag") String tag);
    
    /**
     * Check if template with given code exists (case-insensitive)
     */
    boolean existsByCodeIgnoreCase(String code);
    
    /**
     * Check if template with given name exists (case-insensitive)
     */
    boolean existsByNameIgnoreCase(String name);
    
    /**
     * Find templates by name containing (case-insensitive)
     */
    List<DocumentTemplate> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find templates by name or description containing (case-insensitive)
     */
    @Query("SELECT t FROM DocumentTemplate t WHERE " +
           "(lower(t.name) LIKE lower(concat('%', :query, '%'))) OR " +
           "(lower(t.description) LIKE lower(concat('%', :query, '%')))")
    List<DocumentTemplate> search(@Param("query") String query);
    
    /**
     * Find latest version of a template by base code (without version suffix)
     */
    @Query("SELECT t FROM DocumentTemplate t WHERE t.code LIKE :baseCode% ORDER BY t.version DESC LIMIT 1")
    Optional<DocumentTemplate> findLatestVersion(@Param("baseCode") String baseCode);
    
    /**
     * Count active templates
     */
    long countByActiveTrue();
    
    /**
     * Count templates by type
     */
    long countByTemplateType(DocumentTemplate.TemplateType templateType);
    
    /**
     * Count templates by document type
     */
    long countByDocumentType(DocumentTemplate.DocumentType documentType);
    
    /**
     * Find templates that require approval
     */
    List<DocumentTemplate> findByRequiresApprovalTrue();
    
    /**
     * Find templates by output format
     */
    List<DocumentTemplate> findByOutputFormat(DocumentTemplate.OutputFormat outputFormat);
}
