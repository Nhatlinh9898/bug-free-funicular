package com.embc.aiblockchain.dto.work;

import com.embc.aiblockchain.model.work.WorkFeedback;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
public class WorkFeedbackDTO {
    private Long id;
    
    @NotBlank(message = "Tiêu đề không được để trống")
    private String title;
    
    @NotBlank(message = "Nội dung không được để trống")
    private String content;
    
    @NotNull(message = "Loại phản hồi không được để trống")
    private WorkFeedback.FeedbackType type;
    
    private WorkFeedback.FeedbackStatus status;
    
    @NotNull(message = "Đánh giá không được để trống")
    private Integer rating;
    
    private Long createdById;
    private String createdBy;
    private String createdByAvatar;
    private boolean createdByMe;
    private boolean anonymous;
    
    private Set<Long> recipientIds;
    private List<RecipientDTO> recipients;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updatedAt;
    
    private List<FeedbackAttachmentDTO> attachments;
    private List<FeedbackResponseDTO> responses;
    
    @Data
    public static class FeedbackAttachmentDTO {
        private Long id;
        private String fileName;
        private String fileType;
        private Long fileSize;
        private String fileUrl;
        private LocalDateTime uploadedAt;
    }
    
    @Data
    public static class FeedbackResponseDTO {
        private Long id;
        private String content;
        private Long userId;
        private String userFullName;
        private String userAvatar;
        private Boolean helpful;
        private boolean createdByMe;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
    
    @Data
    public static class RecipientDTO {
        private Long id;
        private String fullName;
        private String email;
        private String avatar;
    }
}
