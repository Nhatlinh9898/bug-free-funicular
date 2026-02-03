package com.embc.aiblockchain.controller.work;

import com.embc.aiblockchain.dto.work.WorkReportDTO;
import com.embc.aiblockchain.service.work.WorkReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/work/reports")
@RequiredArgsConstructor
public class WorkReportController {

    private final WorkReportService workReportService;

    @GetMapping
    public ResponseEntity<Page<WorkReportDTO>> getAllReports(
            Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workReportService.getAllReports(pageable, userId, search, status, type));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkReportDTO> getReportById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workReportService.getReportById(id, userId));
    }

    @PostMapping
    public ResponseEntity<WorkReportDTO> createReport(
            @RequestBody WorkReportDTO reportDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workReportService.createReport(reportDTO, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkReportDTO> updateReport(
            @PathVariable Long id,
            @RequestBody WorkReportDTO reportDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workReportService.updateReport(id, reportDTO, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        workReportService.deleteReport(id, userId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/status/{status}")
    public ResponseEntity<WorkReportDTO> updateStatus(
            @PathVariable Long id,
            @PathVariable String status,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workReportService.updateStatus(id, status, userId));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<WorkReportDTO> addComment(
            @PathVariable Long id,
            @RequestParam String comment,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workReportService.addComment(id, comment, userId));
    }

    @PostMapping("/{id}/attachments")
    public ResponseEntity<WorkReportDTO> addAttachment(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workReportService.addAttachment(id, file, userId));
    }

    @DeleteMapping("/{reportId}/attachments/{attachmentId}")
    public ResponseEntity<Void> deleteAttachment(
            @PathVariable Long reportId,
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        workReportService.deleteAttachment(reportId, attachmentId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/attachments")
    public ResponseEntity<List<WorkReportDTO.ReportAttachmentDTO>> getAttachments(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workReportService.getReportAttachments(id));
    }

    @GetMapping("/{reportId}/attachments/{attachmentId}")
    public ResponseEntity<WorkReportDTO.ReportAttachmentDTO> downloadAttachment(
            @PathVariable Long reportId,
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workReportService.downloadAttachment(reportId, attachmentId));
    }
}
