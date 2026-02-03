package com.embc.aiblockchain.service.work;

import com.embc.aiblockchain.dto.work.WorkFeedbackDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface WorkFeedbackService {
    Page<WorkFeedbackDTO> getAllFeedbacks(Pageable pageable, Long userId, String type, String status, boolean onlyMine);
    WorkFeedbackDTO getFeedbackById(Long id, Long userId);
    WorkFeedbackDTO createFeedback(WorkFeedbackDTO feedbackDTO, Long userId);
    WorkFeedbackDTO updateFeedback(Long id, WorkFeedbackDTO feedbackDTO, Long userId);
    void deleteFeedback(Long id, Long userId);
    WorkFeedbackDTO updateFeedbackStatus(Long id, String status, Long userId);
    WorkFeedbackDTO addResponse(Long feedbackId, String content, Long userId);
    WorkFeedbackDTO addFeedbackAttachment(Long feedbackId, MultipartFile file, Long userId);
    void deleteFeedbackAttachment(Long feedbackId, Long attachmentId, Long userId);
    void markResponseHelpful(Long feedbackId, Long responseId, boolean helpful, Long userId);
    Double getAverageRating();
}
