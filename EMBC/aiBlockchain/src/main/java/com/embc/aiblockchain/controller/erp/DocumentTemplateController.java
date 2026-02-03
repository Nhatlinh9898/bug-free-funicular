package com.embc.aiblockchain.controller.erp;

import com.embc.aiblockchain.dto.erp.request.DocumentTemplateRequest;
import com.embc.aiblockchain.dto.erp.response.ApiResponse;
import com.embc.aiblockchain.dto.erp.response.DocumentTemplateResponse;
import com.embc.aiblockchain.model.erp.DocumentTemplate;
import com.embc.aiblockchain.service.erp.DocumentTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/document-templates")
@RequiredArgsConstructor
@Tag(name = "Document Template Management", description = "APIs for managing document templates")
public class DocumentTemplateController {

    private final DocumentTemplateService templateService;

    @PostMapping
    @Operation(summary = "Create a new document template")
    @ApiResponse(responseCode = "201", description = "Template created successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "409", description = "Template with same code or name already exists")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_HR')")
    public ResponseEntity<ApiResponse<DocumentTemplateResponse>> createTemplate(
            @Valid @RequestBody DocumentTemplateRequest request) {
        
        DocumentTemplateResponse response = templateService.createTemplate(request);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.getId())
            .toUri();
            
        return ResponseEntity
            .created(location)
            .body(ApiResponse.success("Document template created successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing document template")
    @ApiResponse(responseCode = "200", description = "Template updated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "Template not found")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_HR')")
    public ResponseEntity<ApiResponse<DocumentTemplateResponse>> updateTemplate(
            @Parameter(description = "ID of the template to update", required = true)
            @PathVariable Long id,
            
            @Valid @RequestBody DocumentTemplateRequest request) {
        
        DocumentTemplateResponse response = templateService.updateTemplate(id, request);
        return ResponseEntity.ok(ApiResponse.success("Document template updated successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get template by ID")
    @ApiResponse(responseCode = "200", description = "Template found")
    @ApiResponse(responseCode = "404", description = "Template not found")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DocumentTemplateResponse>> getTemplateById(
            @Parameter(description = "ID of the template to retrieve", required = true)
            @PathVariable Long id) {
        
        DocumentTemplateResponse response = templateService.getTemplateById(id);
        return ResponseEntity.ok(ApiResponse.success("Template retrieved successfully", response));
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get template by code")
    @ApiResponse(responseCode = "200", description = "Template found")
    @ApiResponse(responseCode = "404", description = "Template not found")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DocumentTemplateResponse>> getTemplateByCode(
            @Parameter(description = "Code of the template to retrieve", required = true)
            @PathVariable String code) {
        
        DocumentTemplateResponse response = templateService.getTemplateByCode(code);
        return ResponseEntity.ok(ApiResponse.success("Template retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "Search document templates with filters")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<DocumentTemplateResponse>>> searchTemplates(
            @Parameter(description = "Search term for template name, description or code")
            @RequestParam(required = false) String searchTerm,
            
            @Parameter(description = "Filter by template type")
            @RequestParam(required = false) DocumentTemplate.TemplateType templateType,
            
            @Parameter(description = "Filter by document type")
            @RequestParam(required = false) DocumentTemplate.DocumentType documentType,
            
            @Parameter(description = "Filter by active status")
            @RequestParam(required = false) Boolean active,
            
            @Parameter(description = "Filter by category")
            @RequestParam(required = false) String category,
            
            @Parameter(description = "Pagination and sorting parameters")
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<DocumentTemplateResponse> response = templateService.searchTemplates(
            searchTerm, templateType, documentType, active, category, pageable);
            
        return ResponseEntity.ok(ApiResponse.success("Templates retrieved successfully", response));
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active document templates")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<DocumentTemplateResponse>>> getAllActiveTemplates() {
        List<DocumentTemplateResponse> response = templateService.getAllActiveTemplates();
        return ResponseEntity.ok(ApiResponse.success("Active templates retrieved successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a document template (soft delete)")
    @ApiResponse(responseCode = "200", description = "Template deleted successfully")
    @ApiResponse(responseCode = "404", description = "Template not found")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_HR')")
    public ResponseEntity<ApiResponse<Void>> deleteTemplate(
            @Parameter(description = "ID of the template to delete", required = true)
            @PathVariable Long id) {
        
        templateService.deleteTemplate(id);
        return ResponseEntity.ok(ApiResponse.success("Template deleted successfully", null));
    }

    @PostMapping("/{id}/generate")
    @Operation(summary = "Generate a document from a template")
    @ApiResponse(responseCode = "200", description = "Document generated successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "Template not found")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> generateDocument(
            @Parameter(description = "ID of the template to use", required = true)
            @PathVariable Long id,
            
            @Parameter(description = "JSON data to populate the template", required = true)
            @RequestBody(required = false) String jsonData) {
        
        byte[] document = templateService.generateDocumentFromTemplate(id, jsonData);
        
        String filename = "document.pdf"; // Default filename
        // In a real implementation, you would get the filename from the template
        
        return ResponseEntity.ok()
            .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(document);
    }

    @GetMapping("/categories")
    @Operation(summary = "Get all template categories")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getAllCategories() {
        List<String> categories = templateService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.success("Categories retrieved successfully", categories));
    }

    @PostMapping("/{id}/clone")
    @Operation(summary = "Clone an existing template")
    @ApiResponse(responseCode = "200", description = "Template cloned successfully")
    @ApiResponse(responseCode = "404", description = "Template not found")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_HR')")
    public ResponseEntity<ApiResponse<DocumentTemplateResponse>> cloneTemplate(
            @Parameter(description = "ID of the template to clone", required = true)
            @PathVariable Long id,
            
            @Parameter(description = "New name for the cloned template", required = true)
            @RequestParam String newName) {
        
        DocumentTemplateResponse response = templateService.cloneTemplate(id, newName);
        return ResponseEntity.ok(ApiResponse.success("Template cloned successfully", response));
    }

    @GetMapping("/document-type/{documentType}")
    @Operation(summary = "Get templates by document type")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<DocumentTemplateResponse>>> getTemplatesByDocumentType(
            @Parameter(description = "Document type to filter by", required = true)
            @PathVariable DocumentTemplate.DocumentType documentType) {
        
        List<DocumentTemplateResponse> response = templateService.getTemplatesByDocumentType(documentType);
        return ResponseEntity.ok(ApiResponse.success("Templates retrieved successfully", response));
    }

    @GetMapping("/template-type/{templateType}")
    @Operation(summary = "Get templates by template type")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<DocumentTemplateResponse>>> getTemplatesByTemplateType(
            @Parameter(description = "Template type to filter by", required = true)
            @PathVariable DocumentTemplate.TemplateType templateType) {
        
        List<DocumentTemplateResponse> response = templateService.getTemplatesByTemplateType(templateType);
        return ResponseEntity.ok(ApiResponse.success("Templates retrieved successfully", response));
    }
}
