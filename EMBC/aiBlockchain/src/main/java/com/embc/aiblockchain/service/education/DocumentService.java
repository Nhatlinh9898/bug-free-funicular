package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.DocumentDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService extends BaseService<DocumentDTO, Long> {
    DocumentDTO uploadDocument(DocumentDTO documentDTO, MultipartFile file);
    DocumentDTO updateDocument(Long id, DocumentDTO documentDTO, MultipartFile file);
    void deleteDocument(Long id);
    DocumentDTO downloadDocument(Long id);
    Page<DocumentDTO> findByStudentId(Long studentId, Pageable pageable);
    Page<DocumentDTO> findByTeacherId(Long teacherId, Pageable pageable);
    Page<DocumentDTO> findByCourseId(Long courseId, Pageable pageable);
    Page<DocumentDTO> findByDocumentType(String documentType, Pageable pageable);
    Page<DocumentDTO> searchDocuments(String keyword, Pageable pageable);
    long getTotalStorageUsed();
    long getStorageLimit();
    List<DocumentDTO> batchUploadDocuments(List<DocumentDTO> documentDTOs, List<MultipartFile> files);
    DocumentDTO updateDocumentStatus(Long id, String status);
    DocumentDTO shareDocument(Long documentId, List<Long> userIds);
    DocumentDTO revokeDocumentAccess(Long documentId, List<Long> userIds);
    Page<DocumentDTO> findSharedWithMe(Pageable pageable);
    Page<DocumentDTO> findMyDocuments(Pageable pageable);
    Page<DocumentDTO> findPublicDocuments(Pageable pageable);
    DocumentDTO generatePreview(Long documentId);
    DocumentDTO convertDocument(Long documentId, String targetFormat);
    Page<DocumentDTO> findRecentDocuments(Pageable pageable);
    Page<DocumentDTO> findDocumentsByDateRange(String startDate, String endDate, Pageable pageable);
    Page<DocumentDTO> findDocumentsByFileType(String fileType, Pageable pageable);
    Page<DocumentDTO> findDocumentsBySizeRange(Long minSize, Long maxSize, Pageable pageable);
}
