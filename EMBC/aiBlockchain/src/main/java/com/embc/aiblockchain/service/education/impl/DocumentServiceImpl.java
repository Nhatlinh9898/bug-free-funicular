package com.embc.aiblockchain.service.education.impl;

import com.embc.aiblockchain.dto.education.DocumentDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.DocumentMapper;
import com.embc.aiblockchain.model.education.Document;
import com.embc.aiblockchain.repository.education.DocumentRepository;
import com.embc.aiblockchain.service.education.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;
    private final Path rootLocation = Paths.get("uploads");

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findAll(Pageable pageable) {
        log.debug("Fetching all documents with pagination: {}", pageable);
        return documentRepository.findAll(pageable)
                .map(documentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDTO findById(Long id) {
        log.debug("Fetching document with id: {}", id);
        return documentRepository.findById(id)
                .map(documentMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));
    }

    @Override
    @Transactional
    public DocumentDTO uploadDocument(DocumentDTO documentDTO, MultipartFile file) {
        log.debug("Uploading new document: {}", documentDTO);
        
        // Validate file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        
        // Create upload directory if it doesn't exist
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
        
        // Generate a unique filename
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = "";
        int lastDotIndex = originalFilename.lastIndexOf('.');
        if (lastDotIndex > 0) {
            fileExtension = originalFilename.substring(lastDotIndex);
        }
        String newFilename = UUID.randomUUID().toString() + fileExtension;
        
        try {
            // Save file to filesystem
            Path targetLocation = rootLocation.resolve(newFilename);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            
            // Create and save document entity
            Document document = documentMapper.toEntity(documentDTO);
            document.setFileName(originalFilename);
            document.setFileType(file.getContentType());
            document.setFileSize(file.getSize());
            document.setFilePath(targetLocation.toString());
            document.setFileUrl("/api/documents/download/" + newFilename);
            document.setUploadedAt(LocalDateTime.now());
            
            Document savedDocument = documentRepository.save(document);
            log.info("Uploaded document with id: {}", savedDocument.getId());
            
            return documentMapper.toDto(savedDocument);
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file " + originalFilename, e);
        }
    }

    @Override
    @Transactional
    public DocumentDTO updateDocument(Long id, DocumentDTO documentDTO, MultipartFile file) {
        log.debug("Updating document with id {}: {}", id, documentDTO);
        
        Document existingDocument = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));
        
        // If a new file is provided, update the file
        if (file != null && !file.isEmpty()) {
            try {
                // Delete old file if it exists
                if (existingDocument.getFilePath() != null) {
                    try {
                        Files.deleteIfExists(Paths.get(existingDocument.getFilePath()));
                    } catch (IOException e) {
                        log.warn("Failed to delete old file: {}", existingDocument.getFilePath(), e);
                    }
                }
                
                // Save new file
                String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
                String fileExtension = "";
                int lastDotIndex = originalFilename.lastIndexOf('.');
                if (lastDotIndex > 0) {
                    fileExtension = originalFilename.substring(lastDotIndex);
                }
                String newFilename = UUID.randomUUID().toString() + fileExtension;
                
                Path targetLocation = rootLocation.resolve(newFilename);
                Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
                
                existingDocument.setFileName(originalFilename);
                existingDocument.setFileType(file.getContentType());
                existingDocument.setFileSize(file.getSize());
                existingDocument.setFilePath(targetLocation.toString());
                existingDocument.setFileUrl("/api/documents/download/" + newFilename);
                
            } catch (IOException e) {
                throw new RuntimeException("Failed to update file", e);
            }
        }
        
        // Update other document fields
        documentMapper.updateFromDto(documentDTO, existingDocument);
        
        Document updatedDocument = documentRepository.save(existingDocument);
        log.info("Updated document with id: {}", id);
        
        return documentMapper.toDto(updatedDocument);
    }

    @Override
    @Transactional
    public void deleteDocument(Long id) {
        log.debug("Deleting document with id: {}", id);
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));
        
        // Delete file from filesystem if it exists
        if (document.getFilePath() != null) {
            try {
                Files.deleteIfExists(Paths.get(document.getFilePath()));
            } catch (IOException e) {
                log.warn("Failed to delete file: {}", document.getFilePath(), e);
            }
        }
        
        documentRepository.delete(document);
        log.info("Deleted document with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDTO downloadDocument(Long id) {
        log.debug("Downloading document with id: {}", id);
        return documentRepository.findById(id)
                .map(documentMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findByStudentId(Long studentId, Pageable pageable) {
        log.debug("Fetching documents for student id: {}, page: {}", studentId, pageable);
        return documentRepository.findByStudentId(studentId, pageable)
                .map(documentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findByTeacherId(Long teacherId, Pageable pageable) {
        log.debug("Fetching documents for teacher id: {}, page: {}", teacherId, pageable);
        return documentRepository.findByTeacherId(teacherId, pageable)
                .map(documentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findByCourseId(Long courseId, Pageable pageable) {
        log.debug("Fetching documents for course id: {}, page: {}", courseId, pageable);
        return documentRepository.findByCourseId(courseId, pageable)
                .map(documentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findByDocumentType(String documentType, Pageable pageable) {
        log.debug("Fetching documents of type: {}, page: {}", documentType, pageable);
        return documentRepository.findByDocumentType(Document.DocumentType.valueOf(documentType.toUpperCase()), pageable)
                .map(documentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> searchDocuments(String keyword, Pageable pageable) {
        log.debug("Searching documents with keyword: {}, page: {}", keyword, pageable);
        return documentRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(keyword, keyword, pageable)
                .map(documentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalStorageUsed() {
        log.debug("Calculating total storage used");
        return documentRepository.sumFileSize() != null ? documentRepository.sumFileSize() : 0;
    }

    @Override
    @Transactional(readOnly = true)
    public long getStorageLimit() {
        // Default storage limit: 1GB in bytes
        return 1024L * 1024 * 1024;
    }

    @Override
    @Transactional
    public List<DocumentDTO> batchUploadDocuments(List<DocumentDTO> documentDTOs, List<MultipartFile> files) {
        log.debug("Batch uploading {} documents", documentDTOs.size());
        
        if (documentDTOs.size() != files.size()) {
            throw new IllegalArgumentException("Number of document DTOs must match number of files");
        }
        
        List<DocumentDTO> result = new ArrayList<>();
        
        for (int i = 0; i < documentDTOs.size(); i++) {
            try {
                DocumentDTO dto = uploadDocument(documentDTOs.get(i), files.get(i));
                result.add(dto);
            } catch (Exception e) {
                log.error("Failed to upload document: {}", documentDTOs.get(i).getName(), e);
                // Continue with next document
            }
        }
        
        log.info("Batch uploaded {}/{} documents successfully", result.size(), documentDTOs.size());
        return result;
    }

    @Override
    @Transactional
    public DocumentDTO updateDocumentStatus(Long id, String status) {
        log.debug("Updating status of document with id: {} to {}", id, status);
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));
        
        document.setStatus(Document.DocumentStatus.valueOf(status.toUpperCase()));
        Document updatedDocument = documentRepository.save(document);
        log.info("Updated status of document with id: {} to {}", id, status);
        
        return documentMapper.toDto(updatedDocument);
    }

    @Override
    @Transactional
    public DocumentDTO shareDocument(Long documentId, List<Long> userIds) {
        log.debug("Sharing document with id: {} with {} users", documentId, userIds.size());
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
        
        // Implementation depends on your sharing mechanism
        // This would typically involve creating sharing records in a separate table
        
        log.info("Shared document with id: {} with {} users", documentId, userIds.size());
        return documentMapper.toDto(document);
    }

    @Override
    @Transactional
    public DocumentDTO revokeDocumentAccess(Long documentId, List<Long> userIds) {
        log.debug("Revoking access to document with id: {} for {} users", documentId, userIds.size());
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
        
        // Implementation depends on your sharing mechanism
        // This would typically involve removing sharing records
        
        log.info("Revoked access to document with id: {} for {} users", documentId, userIds.size());
        return documentMapper.toDto(document);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findSharedWithMe(Pageable pageable) {
        log.debug("Fetching documents shared with current user, page: {}", pageable);
        // Implementation depends on your authentication and sharing mechanism
        // This would typically involve querying a sharing table
        return Page.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findMyDocuments(Pageable pageable) {
        log.debug("Fetching current user's documents, page: {}", pageable);
        // Implementation depends on your authentication
        // This would typically involve querying by current user ID
        return Page.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findPublicDocuments(Pageable pageable) {
        log.debug("Fetching public documents, page: {}", pageable);
        return documentRepository.findByIsPublicTrue(pageable)
                .map(documentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDTO generatePreview(Long documentId) {
        log.debug("Generating preview for document with id: {}", documentId);
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
        
        // Implementation depends on your preview generation logic
        // This would typically involve creating thumbnails for images or extracting text for documents
        
        return documentMapper.toDto(document);
    }

    @Override
    @Transactional
    public DocumentDTO convertDocument(Long documentId, String targetFormat) {
        log.debug("Converting document with id: {} to format: {}", documentId, targetFormat);
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
        
        // Implementation depends on your document conversion logic
        // This would typically involve using a library like Apache POI, iText, etc.
        
        return documentMapper.toDto(document);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findRecentDocuments(Pageable pageable) {
        log.debug("Fetching recent documents, page: {}", pageable);
        return documentRepository.findByOrderByUploadedAtDesc(pageable)
                .map(documentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findDocumentsByDateRange(String startDate, String endDate, Pageable pageable) {
        log.debug("Fetching documents uploaded between {} and {}, page: {}", startDate, endDate, pageable);
        // Implementation would parse dates and query by date range
        return Page.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findDocumentsByFileType(String fileType, Pageable pageable) {
        log.debug("Fetching documents with file type: {}, page: {}", fileType, pageable);
        return documentRepository.findByFileTypeContainingIgnoreCase(fileType, pageable)
                .map(documentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> findDocumentsBySizeRange(Long minSize, Long maxSize, Pageable pageable) {
        log.debug("Fetching documents with size between {} and {} bytes, page: {}", minSize, maxSize, pageable);
        return documentRepository.findByFileSizeBetween(minSize, maxSize, pageable)
                .map(documentMapper::toDto);
    }
}
