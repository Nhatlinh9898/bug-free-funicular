package com.embc.aiblockchain.controller.work;

import com.embc.aiblockchain.dto.work.WorkFeedbackDTO;
import com.embc.aiblockchain.service.work.WorkFeedbackService;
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
@RequestMapping("/api/work/feedback")
@RequiredArgsConstructor
public class WorkFeedbackController {

    private final WorkFeedbackService workFeedbackService;

    @GetMapping
    public ResponseEntity<Page<WorkFeedbackDTO>> getAllFeedbacks(
            Pageable pageable,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "false") boolean onlyMine,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workFeedbackService.getAllFeedbacks(pageable, userId, type, status, onlyMine));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkFeedbackDTO> getFeedbackById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workFeedbackService.getFeedbackById(id, userId));
    }

    @PostMapping
    public ResponseEntity<WorkFeedbackDTO> createFeedback(
            @RequestBody WorkFeedbackDTO feedbackDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workFeedbackService.createFeedback(feedbackDTO, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkFeedbackDTO> updateFeedback(
            @PathVariable Long id,
            @RequestBody WorkFeedbackDTO feedbackDTO,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workFeedbackService.updateFeedback(id, feedbackDTO, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        workFeedbackService.deleteFeedback(id, userId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/status/{status}")
    public ResponseEntity<WorkFeedbackDTO> updateStatus(
            @PathVariable Long id,
            @PathVariable String status,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workFeedbackService.updateFeedbackStatus(id, status, userId));
    }

    @PostMapping("/{id}/responses")
    public ResponseEntity<WorkFeedbackDTO> addResponse(
            @PathVariable Long id,
            @RequestParam String content,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workFeedbackService.addResponse(id, content, userId));
    }

    @PostMapping("/{id}/attachments")
    public ResponseEntity<WorkFeedbackDTO> addAttachment(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        return ResponseEntity.ok(workFeedbackService.addFeedbackAttachment(id, file, userId));
    }

    @DeleteMapping("/{feedbackId}/attachments/{attachmentId}")
    public ResponseEntity<Void> deleteAttachment(
            @PathVariable Long feedbackId,
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        workFeedbackService.deleteFeedbackAttachment(feedbackId, attachmentId, userId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{feedbackId}/responses/{responseId}/helpful")
    public ResponseEntity<Void> markResponseHelpful(
            @PathVariable Long feedbackId,
            @PathVariable Long responseId,
            @RequestParam boolean helpful,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = Long.parseLong(userDetails.getUsername());
        workFeedbackService.markResponseHelpful(feedbackId, responseId, helpful, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/average-rating")
    public ResponseEntity<Double> getAverageRating() {
        return ResponseEntity.ok(workFeedbackService.getAverageRating());
    }
}
