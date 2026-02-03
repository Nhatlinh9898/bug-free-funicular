package com.embc.aiblockchain.controller.erp;

import com.embc.aiblockchain.dto.erp.request.DocumentRequest;
import com.embc.aiblockchain.dto.erp.response.ApiResponse;
import com.embc.aiblockchain.dto.erp.response.DocumentResponse;
import com.embc.aiblockchain.model.erp.Document;
import com.embc.aiblockchain.service.erp.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Tag(name = "Document Management", description = "APIs for managing documents")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a new document", 
               description = "Upload a document with metadata")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", 
            description = "Document uploaded successfully",
            content = @Content(schema = @Schema(implementation = DocumentResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Invalid input")
    })
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_HR')")
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadDocument(
            @Valid @RequestPart("document") DocumentRequest request,
            @RequestPart("file") MultipartFile file) {
        
        DocumentResponse response = documentService.uploadDocument(request, file);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.getId())
            .toUri();
            
        return ResponseEntity
            .created(location)
            .body(ApiResponse.success("Document uploaded successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get document by ID", 
               description = "Retrieve document details by its ID")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Document found",
            content = @Content(schema = @Schema(implementation = DocumentResponse.class))),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Document not found")
    })
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DocumentResponse>> getDocumentById(
            @Parameter(description = "ID of the document to be retrieved", required = true)
            @PathVariable Long id) {
        
        DocumentResponse response = documentService.getDocumentById(id);
        return ResponseEntity.ok(ApiResponse.success("Document retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "Search documents with filters", 
               description = "Search documents with various filters and pagination")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Page<DocumentResponse>>> searchDocuments(
            @Parameter(description = "Search term for document name or description")
            @RequestParam(required = false) String searchTerm,
            
            @Parameter(description = "Filter by document type")
            @RequestParam(required = false) Document.DocumentType documentType,
            
            @Parameter(description = "Filter by document status")
            @RequestParam(required = false) Document.DocumentStatus status,
            
            @Parameter(description = "Pagination and sorting parameters")
            @PageableDefault(size = 20) Pageable pageable) {
        
        Page<DocumentResponse> response = documentService.searchDocuments(
            searchTerm, documentType, status, pageable);
            
        return ResponseEntity.ok(ApiResponse.success("Documents retrieved successfully", response));
    }

    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Get documents by employee ID", 
               description = "Retrieve all documents associated with an employee")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_HR') or @securityService.isOwner(#employeeId)")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getDocumentsByEmployee(
            @Parameter(description = "ID of the employee", required = true)
            @PathVariable Long employeeId) {
        
        List<DocumentResponse> response = documentService.getDocumentsByEmployee(employeeId);
        return ResponseEntity.ok(ApiResponse.success("Documents retrieved successfully", response));
    }

    @GetMapping("/contract/{contractId}")
    @Operation(summary = "Get documents by contract ID", 
               description = "Retrieve all documents associated with a contract")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_HR')")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getDocumentsByContract(
            @Parameter(description = "ID of the contract", required = true)
            @PathVariable Long contractId) {
        
        List<DocumentResponse> response = documentService.getDocumentsByContract(contractId);
        return ResponseEntity.ok(ApiResponse.success("Documents retrieved successfully", response));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update document status", 
               description = "Update the status of a document (e.g., approve, reject)")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_HR', 'ROLE_MANAGER')")
    public ResponseEntity<ApiResponse<DocumentResponse>> updateDocumentStatus(
            @Parameter(description = "ID of the document to update", required = true)
            @PathVariable Long id,
            
            @Parameter(description = "New status for the document", required = true)
            @RequestParam Document.DocumentStatus status,
            
            @Parameter(description = "Comments for the status update")
            @RequestParam(required = false) String comments) {
        
        DocumentResponse response = documentService.updateDocumentStatus(id, status, comments);
        return ResponseEntity.ok(ApiResponse.success("Document status updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a document", 
               description = "Permanently delete a document")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_HR')")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(
            @Parameter(description = "ID of the document to delete", required = true)
            @PathVariable Long id) {
        
        documentService.deleteDocument(id);
        return ResponseEntity.ok(ApiResponse.success("Document deleted successfully", null));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Download a document", 
               description = "Download the document file")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Resource> downloadDocument(
            @Parameter(description = "ID of the document to download", required = true)
            @PathVariable Long id) {
        
        // This would be implemented to return the actual file for download
        // For simplicity, we're just showing the structure
        return ResponseEntity
            .ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"document.pdf\"")
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(null); // Replace with actual file resource
    }

    @GetMapping("/{id}/preview")
    @Operation(summary = "Preview a document", 
               description = "Preview the document in the browser if supported")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Resource> previewDocument(
            @Parameter(description = "ID of the document to preview", required = true)
            @PathVariable Long id) {
        
        // This would be implemented to return the file for preview
        // For simplicity, we're just showing the structure
        return ResponseEntity
            .ok()
            .contentType(MediaType.APPLICATION_PDF) // Adjust based on actual file type
            .body(null); // Replace with actual file resource
    }
    
    @PostMapping("/generate-contract")
    @Operation(summary = "Generate a contract document", 
               description = "Generate a contract document from a template")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_HR')")
    public ResponseEntity<ApiResponse<DocumentResponse>> generateContract(
            @RequestParam Long templateId,
            @RequestParam Long employeeId,
            @RequestParam(required = false) Long contractId) {
        
        // This would be implemented to generate a contract from a template
        // For simplicity, we're just showing the structure
        DocumentResponse response = null; // Implement contract generation
        return ResponseEntity.ok(ApiResponse.success("Contract generated successfully", response));
    }
    
    @PostMapping("/{id}/sign")
    @Operation(summary = "Sign a document", 
               description = "Digitally sign a document")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<DocumentResponse>> signDocument(
            @Parameter(description = "ID of the document to sign", required = true)
            @PathVariable Long id,
            
            @Parameter(description = "Digital signature data")
            @RequestParam String signature) {
        
        // This would be implemented to handle digital signatures
        // For simplicity, we're just showing the structure
        DocumentResponse response = null; // Implement digital signature
        return ResponseEntity.ok(ApiResponse.success("Document signed successfully", response));
    }
}
