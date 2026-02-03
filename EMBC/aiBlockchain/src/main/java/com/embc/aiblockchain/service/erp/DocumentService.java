package com.embc.aiblockchain.service.erp;

import com.embc.aiblockchain.dto.erp.request.DocumentRequest;
import com.embc.aiblockchain.dto.erp.response.DocumentResponse;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.DocumentMapper;
import com.embc.aiblockchain.model.erp.Document;
import com.embc.aiblockchain.model.erp.Employee;
import com.embc.aiblockchain.model.erp.EmployeeContract;
import com.embc.aiblockchain.repository.erp.DocumentRepository;
import com.embc.aiblockchain.repository.erp.EmployeeContractRepository;
import com.embc.aiblockchain.repository.erp.EmployeeRepository;
import com.embc.aiblockchain.service.storage.StorageService;
import com.embc.aiblockchain.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeContractRepository contractRepository;
    private final StorageService storageService;
    private final DocumentMapper documentMapper;
    private final EmailService emailService;
    private final DocumentTemplateService templateService;

    @Transactional
    public DocumentResponse uploadDocument(DocumentRequest request, MultipartFile file) {
        // Validate file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        // Get current user
        String currentUser = SecurityUtils.getCurrentUsername()
            .orElseThrow(() -> new SecurityException("User not authenticated"));

        // Create document entity
        Document document = new Document();
        document.setName(request.getName());
        document.setDescription(request.getDescription());
        document.setDocumentType(request.getDocumentType());
        document.setFileType(file.getContentType());
        document.setFileSize(file.getSize());
        
        // Set relationships
        if (request.getEmployeeId() != null) {
            Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + request.getEmployeeId()));
            document.setEmployee(employee);
        }
        
        if (request.getContractId() != null) {
            EmployeeContract contract = contractRepository.findById(request.getContractId())
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found with id: " + request.getContractId()));
            document.setContract(contract);
        }
        
        // Generate storage key
        String storageKey = generateStorageKey(file.getOriginalFilename());
        document.setStorageKey(storageKey);
        
        // Set additional properties
        document.setStatus(Document.DocumentStatus.PENDING_APPROVAL);
        document.setEncrypted(request.isEncrypted());
        document.setExpiresAt(request.getExpiresAt());
        document.setTags(request.getTags());
        document.setMetadata(request.getMetadata());
        
        // Save document to storage
        try {
            Path filePath = storageService.store(file, storageKey);
            document.setFilePath(filePath.toString());
            
            // Calculate checksum
            String checksum = storageService.calculateChecksum(file.getInputStream());
            document.setChecksum(checksum);
            
            // Check for duplicate documents
            checkForDuplicateChecksum(checksum, request.getEmployeeId());
            
        } catch (IOException e) {
            log.error("Error storing file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to store file: " + e.getMessage(), e);
        }
        
        // Save document to database
        Document savedDocument = documentRepository.save(document);
        
        // Generate document number if not set
        if (savedDocument.getDocumentNumber() == null) {
            String docNumber = generateDocumentNumber(savedDocument);
            savedDocument.setDocumentNumber(docNumber);
            savedDocument = documentRepository.save(savedDocument);
        }
        
        // Notify relevant parties if requested
        if (request.isNotifyParties() && request.getNotificationEmails() != null) {
            notifyParties(savedDocument, request.getNotificationEmails(), request.getNotificationMessage());
        }
        
        return documentMapper.toResponse(savedDocument);
    }
    
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentById(Long id) {
        Document document = documentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));
        
        // Check permissions
        checkDocumentAccess(document);
        
        return documentMapper.toResponse(document);
    }
    
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByEmployee(Long employeeId) {
        // Check if employee exists
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee not found with id: " + employeeId);
        }
        
        List<Document> documents = documentRepository.findByEmployeeId(employeeId);
        return documents.stream()
            .map(documentMapper::toResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByContract(Long contractId) {
        // Check if contract exists
        if (!contractRepository.existsById(contractId)) {
            throw new ResourceNotFoundException("Contract not found with id: " + contractId);
        }
        
        List<Document> documents = documentRepository.findByContractId(contractId);
        return documents.stream()
            .map(documentMapper::toResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<DocumentResponse> searchDocuments(String searchTerm, 
                                                Document.DocumentType documentType,
                                                Document.DocumentStatus status,
                                                Pageable pageable) {
        // In a real implementation, this would use JPA Specification or QueryDSL
        // For simplicity, we're using a simplified approach here
        return documentRepository.findAll((root, query, cb) -> {
            // Build dynamic query based on parameters
            var predicate = cb.conjunction();
            
            if (searchTerm != null && !searchTerm.isEmpty()) {
                var searchTermPredicate = cb.or(
                    cb.like(cb.lower(root.get("name")), "%" + searchTerm.toLowerCase() + "%"),
                    cb.like(cb.lower(root.get("description")), "%" + searchTerm.toLowerCase() + "%")
                );
                predicate = cb.and(predicate, searchTermPredicate);
            }
            
            if (documentType != null) {
                predicate = cb.and(predicate, cb.equal(root.get("documentType"), documentType));
            }
            
            if (status != null) {
                predicate = cb.and(predicate, cb.equal(root.get("status"), status));
            }
            
            return predicate;
        }, pageable).map(documentMapper::toResponse);
    }
    
    @Transactional
    public DocumentResponse updateDocumentStatus(Long id, Document.DocumentStatus status, String comments) {
        Document document = documentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));
            
        // Check permissions (only admins or document owners can update status)
        checkDocumentModificationRights(document);
        
        // Update status
        document.setStatus(status);
        
        // Add audit trail
        String currentUser = SecurityUtils.getCurrentUsername()
            .orElse("system");
        
        // Save and return
        Document updatedDoc = documentRepository.save(document);
        
        // Notify relevant parties about status change
        notifyStatusChange(updatedDoc, status, comments);
        
        return documentMapper.toResponse(updatedDoc);
    }
    
    @Transactional
    public void deleteDocument(Long id) {
        Document document = documentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));
            
        // Check permissions
        checkDocumentModificationRights(document);
        
        try {
            // Delete from storage
            storageService.delete(document.getStorageKey());
            
            // Delete from database
            documentRepository.delete(document);
            
        } catch (Exception e) {
            log.error("Error deleting document: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to delete document: " + e.getMessage(), e);
        }
    }
    
    // Helper methods
    private String generateStorageKey(String originalFilename) {
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return "doc_" + UUID.randomUUID() + extension;
    }
    
    private String generateDocumentNumber(Document document) {
        // Example: DOC-EMP123-2023-001
        String prefix = "DOC";
        String empCode = document.getEmployee() != null ? 
            "-EMP" + document.getEmployee().getEmployeeCode() : "";
        String year = String.valueOf(LocalDateTime.now().getYear());
        
        // Get count of documents for this year
        long count = documentRepository.countByCreatedAtYear(LocalDateTime.now().getYear());
        
        return String.format("%s%s-%s-%03d", prefix, empCode, year, count + 1);
    }
    
    private void checkForDuplicateChecksum(String checksum, Long employeeId) {
        if (checksum != null && employeeId != null) {
            documentRepository.findByChecksumAndEmployeeId(checksum, employeeId)
                .ifPresent(doc -> {
                    throw new IllegalStateException("A document with the same content already exists: " + doc.getDocumentNumber());
                });
        }
    }
    
    private void checkDocumentAccess(Document document) {
        // Implement access control logic
        // For example, check if current user is the owner, admin, or has appropriate role
        String currentUser = SecurityUtils.getCurrentUsername().orElseThrow(
            () -> new SecurityException("Authentication required"));
        
        // Add your access control logic here
        boolean hasAccess = true; // Replace with actual check
        
        if (!hasAccess) {
            throw new SecurityException("Access denied to document: " + document.getId());
        }
    }
    
    private void checkDocumentModificationRights(Document document) {
        // Implement modification rights check
        // For example, only allow document owner or admin to modify
        String currentUser = SecurityUtils.getCurrentUsername().orElseThrow(
            () -> new SecurityException("Authentication required"));
            
        // Add your modification rights logic here
        boolean canModify = true; // Replace with actual check
        
        if (!canModify) {
            throw new SecurityException("You don't have permission to modify this document");
        }
    }
    
    private void notifyParties(Document document, String emails, String customMessage) {
        try {
            // Send email notifications
            String subject = "New Document: " + document.getName();
            String message = customMessage != null ? customMessage : 
                String.format("A new document '%s' has been uploaded and requires your attention.", document.getName());
            
            emailService.sendEmail(emails, subject, message, document.getFilePath());
            
        } catch (Exception e) {
            log.error("Failed to send notification emails: {}", e.getMessage(), e);
            // Don't fail the operation if notification fails
        }
    }
    
    private void notifyStatusChange(Document document, Document.DocumentStatus newStatus, String comments) {
        try {
            // Send email notification about status change
            String subject = String.format("Document Status Updated: %s - %s", 
                document.getDocumentNumber(), newStatus);
                
            String message = String.format(""""
                <p>The status of document '%s' has been updated to <strong>%s</strong>.</p>
                <p><strong>Document:</strong> %s</p>
                <p><strong>Updated by:</strong> %s</p>
                <p><strong>Comments:</strong> %s</p>
                <p>Please log in to the system to view the document.</p>
                """,
                document.getName(),
                newStatus,
                document.getDescription(),
                SecurityUtils.getCurrentUsername().orElse("System"),
                comments != null ? comments : "No additional comments"
            );
            
            // Get recipient emails (document owner, creator, etc.)
            String toEmails = getNotificationRecipients(document);
            
            if (toEmails != null && !toEmails.isEmpty()) {
                emailService.sendHtmlEmail(toEmails, subject, message);
            }
            
        } catch (Exception e) {
            log.error("Failed to send status change notification: {}", e.getMessage(), e);
            // Don't fail the operation if notification fails
        }
    }
    
    private String getNotificationRecipients(Document document) {
        // Build a list of email addresses to notify
        // For example: document owner, creator, related employees, etc.
        StringBuilder emails = new StringBuilder();
        
        // Add document owner email if available
        if (document.getEmployee() != null && document.getEmployee().getEmail() != null) {
            emails.append(document.getEmployee().getEmail()).append(",");
        }
        
        // Add creator email if different from owner
        if (document.getCreatedBy() != null && !document.getCreatedBy().equals(document.getEmployee() != null ? 
                document.getEmployee().getEmail() : null)) {
            emails.append(document.getCreatedBy()).append(",");
        }
        
        // Add any additional recipients based on document type or other criteria
        if (document.getDocumentType() == Document.DocumentType.CONTRACT_LABOR) {
            // Notify HR department
            emails.append("hr@example.com,");
        }
        
        String result = emails.toString();
        return result.endsWith(",") ? result.substring(0, result.length() - 1) : result;
    }
}
