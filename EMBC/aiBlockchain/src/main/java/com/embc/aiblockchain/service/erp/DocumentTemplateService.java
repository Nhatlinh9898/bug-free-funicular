package com.embc.aiblockchain.service.erp;

import com.embc.aiblockchain.dto.erp.request.DocumentTemplateRequest;
import com.embc.aiblockchain.dto.erp.response.DocumentTemplateResponse;
import com.embc.aiblockchain.exception.ResourceAlreadyExistsException;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.DocumentTemplateMapper;
import com.embc.aiblockchain.model.erp.DocumentTemplate;
import com.embc.aiblockchain.repository.erp.DocumentTemplateRepository;
import com.embc.aiblockchain.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentTemplateService {

    private final DocumentTemplateRepository templateRepository;
    private final DocumentTemplateMapper templateMapper;
    
    /**
     * Create a new document template
     */
    @Transactional
    public DocumentTemplateResponse createTemplate(DocumentTemplateRequest request) {
        // Check if template with same code already exists
        if (templateRepository.existsByCodeIgnoreCase(request.getCode())) {
            throw new ResourceAlreadyExistsException("Template with code " + request.getCode() + " already exists");
        }
        
        // Check if template with same name already exists
        if (templateRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ResourceAlreadyExistsException("Template with name " + request.getName() + " already exists");
        }
        
        // Map request to entity
        DocumentTemplate template = templateMapper.toEntity(request);
        
        // Set audit fields
        String currentUser = SecurityUtils.getCurrentUsername().orElse("system");
        template.setCreatedBy(currentUser);
        template.setUpdatedBy(currentUser);
        
        // Generate unique code if not provided
        if (!StringUtils.hasText(template.getCode())) {
            template.setCode("TMPL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        
        // Save the template
        DocumentTemplate savedTemplate = templateRepository.save(template);
        log.info("Created new template: {}", savedTemplate.getCode());
        
        return templateMapper.toResponse(savedTemplate);
    }
    
    /**
     * Update an existing template
     */
    @Transactional
    public DocumentTemplateResponse updateTemplate(Long id, DocumentTemplateRequest request) {
        // Find existing template
        DocumentTemplate existingTemplate = templateRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Template not found with id: " + id));
            
        // Check if template is a system template
        if (existingTemplate.isSystem()) {
            throw new IllegalStateException("System templates cannot be modified");
        }
        
        // Check if code is being changed to an existing one
        if (!existingTemplate.getCode().equalsIgnoreCase(request.getCode()) && 
            templateRepository.existsByCodeIgnoreCase(request.getCode())) {
            throw new ResourceAlreadyExistsException("Template with code " + request.getCode() + " already exists");
        }
        
        // Check if name is being changed to an existing one
        if (!existingTemplate.getName().equalsIgnoreCase(request.getName()) && 
            templateRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ResourceAlreadyExistsException("Template with name " + request.getName() + " already exists");
        }
        
        // Map updates to existing entity
        templateMapper.updateFromRequest(request, existingTemplate);
        
        // Update audit fields
        existingTemplate.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("system"));
        existingTemplate.setUpdatedAt(LocalDateTime.now());
        
        // Save the updated template
        DocumentTemplate updatedTemplate = templateRepository.save(existingTemplate);
        log.info("Updated template: {}", updatedTemplate.getCode());
        
        return templateMapper.toResponse(updatedTemplate);
    }
    
    /**
     * Get template by ID
     */
    @Transactional(readOnly = true)
    public DocumentTemplateResponse getTemplateById(Long id) {
        DocumentTemplate template = templateRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Template not found with id: " + id));
            
        return templateMapper.toResponse(template);
    }
    
    /**
     * Get template by code
     */
    @Transactional(readOnly = true)
    public DocumentTemplateResponse getTemplateByCode(String code) {
        DocumentTemplate template = templateRepository.findByCode(code)
            .orElseThrow(() -> new ResourceNotFoundException("Template not found with code: " + code));
            
        return templateMapper.toResponse(template);
    }
    
    /**
     * Get all active templates
     */
    @Transactional(readOnly = true)
    public List<DocumentTemplateResponse> getAllActiveTemplates() {
        return templateRepository.findByActiveTrue().stream()
            .map(templateMapper::toResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Search templates with pagination and filtering
     */
    @Transactional(readOnly = true)
    public Page<DocumentTemplateResponse> searchTemplates(
            String searchTerm,
            DocumentTemplate.TemplateType templateType,
            DocumentTemplate.DocumentType documentType,
            Boolean active,
            String category,
            Pageable pageable) {
            
        Specification<DocumentTemplate> spec = (root, query, cb) -> {
            var predicate = cb.conjunction();
            
            // Add search term condition
            if (StringUtils.hasText(searchTerm)) {
                String searchTermLike = "%" + searchTerm.toLowerCase() + "%";
                predicate = cb.and(predicate, cb.or(
                    cb.like(cb.lower(root.get("name")), searchTermLike),
                    cb.like(cb.lower(root.get("description")), searchTermLike),
                    cb.like(cb.lower(root.get("code")), searchTermLike)
                ));
            }
            
            // Add template type condition
            if (templateType != null) {
                predicate = cb.and(predicate, cb.equal(root.get("templateType"), templateType));
            }
            
            // Add document type condition
            if (documentType != null) {
                predicate = cb.and(predicate, cb.equal(root.get("documentType"), documentType));
            }
            
            // Add active status condition
            if (active != null) {
                predicate = cb.and(predicate, cb.equal(root.get("active"), active));
            }
            
            // Add category condition
            if (StringUtils.hasText(category)) {
                predicate = cb.and(predicate, cb.equal(root.get("category"), category));
            }
            
            return predicate;
        };
        
        return templateRepository.findAll(spec, pageable)
            .map(templateMapper::toResponse);
    }
    
    /**
     * Delete a template
     */
    @Transactional
    public void deleteTemplate(Long id) {
        DocumentTemplate template = templateRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Template not found with id: " + id));
            
        // Check if template is a system template
        if (template.isSystem()) {
            throw new IllegalStateException("System templates cannot be deleted");
        }
        
        // Soft delete by setting active to false
        template.setActive(false);
        template.setUpdatedBy(SecurityUtils.getCurrentUsername().orElse("system"));
        template.setUpdatedAt(LocalDateTime.now());
        
        templateRepository.save(template);
        log.info("Soft-deleted template: {}", template.getCode());
    }
    
    /**
     * Generate a document from a template
     */
    @Transactional
    public byte[] generateDocumentFromTemplate(Long templateId, String jsonData) {
        // In a real implementation, this would use a template engine to merge the template with data
        // For now, we'll just return a dummy implementation
        log.info("Generating document from template ID: {}", templateId);
        
        // Get the template
        DocumentTemplate template = templateRepository.findById(templateId)
            .orElseThrow(() -> new ResourceNotFoundException("Template not found with id: " + templateId));
            
        if (!template.isActive()) {
            throw new IllegalStateException("Cannot generate document from inactive template");
        }
        
        // TODO: Implement actual document generation using a template engine
        // This is a placeholder that would be replaced with actual implementation
        String content = "Generated document content based on template: " + template.getName();
        
        return content.getBytes();
    }
    
    /**
     * Get all template categories
     */
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return templateRepository.findAll().stream()
            .map(DocumentTemplate::getCategory)
            .filter(category -> category != null && !category.trim().isEmpty())
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }
    
    /**
     * Clone an existing template
     */
    @Transactional
    public DocumentTemplateResponse cloneTemplate(Long templateId, String newName) {
        // Find the source template
        DocumentTemplate sourceTemplate = templateRepository.findById(templateId)
            .orElseThrow(() -> new ResourceNotFoundException("Template not found with id: " + templateId));
            
        // Create a new template as a copy of the source
        DocumentTemplate newTemplate = new DocumentTemplate();
        templateMapper.updateFromEntity(sourceTemplate, newTemplate);
        
        // Set new name and code
        newTemplate.setId(null);
        newTemplate.setName(newName);
        newTemplate.setCode("TMPL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        newTemplate.setSystem(false); // Cloned templates are never system templates
        newTemplate.setVersion("1.0"); // Reset version
        
        // Set audit fields
        String currentUser = SecurityUtils.getCurrentUsername().orElse("system");
        newTemplate.setCreatedBy(currentUser);
        newTemplate.setUpdatedBy(currentUser);
        newTemplate.setCreatedAt(LocalDateTime.now());
        newTemplate.setUpdatedAt(LocalDateTime.now());
        
        // Save the new template
        DocumentTemplate savedTemplate = templateRepository.save(newTemplate);
        log.info("Cloned template {} to new template {}", sourceTemplate.getCode(), savedTemplate.getCode());
        
        return templateMapper.toResponse(savedTemplate);
    }
    
    /**
     * Get template by document type
     */
    @Transactional(readOnly = true)
    public List<DocumentTemplateResponse> getTemplatesByDocumentType(DocumentTemplate.DocumentType documentType) {
        return templateRepository.findByDocumentTypeAndActiveTrue(documentType).stream()
            .map(templateMapper::toResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Get template by template type
     */
    @Transactional(readOnly = true)
    public List<DocumentTemplateResponse> getTemplatesByTemplateType(DocumentTemplate.TemplateType templateType) {
        return templateRepository.findByTemplateTypeAndActiveTrue(templateType).stream()
            .map(templateMapper::toResponse)
            .collect(Collectors.toList());
    }
}
