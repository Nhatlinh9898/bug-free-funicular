package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.DocumentDTO;
import com.embc.aiblockchain.service.education.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/education/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentDTO> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String documentType,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long uploadedById) throws IOException {
        
        DocumentDTO documentDTO = new DocumentDTO();
        documentDTO.setTitle(title != null ? title : file.getOriginalFilename());
        documentDTO.setDescription(description);
        documentDTO.setDocumentType(documentType);
        documentDTO.setCourseId(courseId);
        documentDTO.setUploadedById(uploadedById);
        documentDTO.setFileName(file.getOriginalFilename());
        documentDTO.setContentType(file.getContentType());
        documentDTO.setFileSize(file.getSize());
        
        DocumentDTO savedDocument = documentService.uploadDocument(documentDTO, file);
        return ResponseEntity.ok(savedDocument);
    }

    @GetMapping
    public ResponseEntity<Page<DocumentDTO>> getAllDocuments(Pageable pageable) {
        return ResponseEntity.ok(documentService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentDTO> getDocumentById(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.findById(id));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) throws IOException {
        DocumentDTO document = documentService.findById(id);
        Resource resource = documentService.downloadDocument(id);
        
        String encodedFileName = URLEncoder.encode(
                document.getFileName() != null ? document.getFileName() : "document", 
                StandardCharsets.UTF_8.toString()
        ).replace("+", "%20");
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getContentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename*=\"" + encodedFileName + "\""
                )
                .body(resource);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DocumentDTO> updateDocument(
            @PathVariable Long id,
            @RequestBody DocumentDTO documentDTO) {
        return ResponseEntity.ok(documentService.updateDocument(id, documentDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<Page<DocumentDTO>> searchDocuments(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String documentType,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long uploadedById,
            Pageable pageable) {
        return ResponseEntity.ok(documentService.searchDocuments(query, documentType, courseId, uploadedById, pageable));
    }

    @PostMapping("/{documentId}/share")
    public ResponseEntity<Void> shareDocument(
            @PathVariable Long documentId,
            @RequestParam List<Long> userIds,
            @RequestParam(required = false) List<String> roles) {
        documentService.shareDocument(documentId, userIds, roles);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{documentId}/unshare")
    public ResponseEntity<Void> unshareDocument(
            @PathVariable Long documentId,
            @RequestParam List<Long> userIds) {
        documentService.unshareDocument(documentId, userIds);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/shared-with-me")
    public ResponseEntity<Page<DocumentDTO>> getSharedDocuments(
            @RequestParam(required = false) Long userId,
            Pageable pageable) {
        return ResponseEntity.ok(documentService.findSharedDocuments(userId, pageable));
    }

    @PostMapping("/{documentId}/version")
    public ResponseEntity<DocumentDTO> uploadNewVersion(
            @PathVariable Long documentId,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(documentService.uploadNewVersion(documentId, file));
    }

    @GetMapping("/{documentId}/versions")
    public ResponseEntity<List<DocumentDTO>> getDocumentVersions(@PathVariable Long documentId) {
        return ResponseEntity.ok(documentService.getDocumentVersions(documentId));
    }

    @PostMapping("/{documentId}/restore/{versionId}")
    public ResponseEntity<DocumentDTO> restoreVersion(
            @PathVariable Long documentId,
            @PathVariable Long versionId) {
        return ResponseEntity.ok(documentService.restoreVersion(documentId, versionId));
    }

    @PostMapping("/batch-upload")
    public ResponseEntity<List<DocumentDTO>> batchUpload(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long uploadedById) throws IOException {
        return ResponseEntity.ok(documentService.batchUpload(files, courseId, uploadedById));
    }

    @GetMapping("/preview/{id}")
    public ResponseEntity<byte[]> previewDocument(@PathVariable Long id) throws IOException {
        DocumentDTO document = documentService.findById(id);
        byte[] preview = documentService.generatePreview(id);
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + document.getFileName() + "\"")
                .body(preview);
    }

    @GetMapping("/converted/{id}")
    public ResponseEntity<byte[]> getConvertedDocument(
            @PathVariable Long id,
            @RequestParam String targetFormat) throws IOException {
        DocumentDTO document = documentService.findById(id);
        byte[] converted = documentService.convertDocument(id, targetFormat);
        
        String fileName = document.getFileName();
        if (fileName != null && fileName.lastIndexOf('.') > 0) {
            fileName = fileName.substring(0, fileName.lastIndexOf('.')) + "." + targetFormat.toLowerCase();
        } else {
            fileName = "converted." + targetFormat.toLowerCase();
        }
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(converted);
    }
}
