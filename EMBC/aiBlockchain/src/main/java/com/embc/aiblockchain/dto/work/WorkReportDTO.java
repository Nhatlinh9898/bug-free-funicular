package com.embc.aiblockchain.dto.work;

import com.embc.aiblockchain.model.work.WorkReport;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class WorkReportDTO {
    private Long id;
    
    @NotBlank(message = "Tiêu đề không được để trống")
    private String title;
    
    private String content;
    
    @NotNull(message = "Loại báo cáo không được để trống")
    private WorkReport.ReportType type;
    
    private WorkReport.ReportStatus status;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime dueDate;
    
    private Long createdById;
    private String createdBy;
    private Long assignedToId;
    private String assignedTo;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime updatedAt;
    
    private List<ReportAttachmentDTO> attachments;
    private List<ReportCommentDTO> comments;
    
    @Data
    public static class ReportAttachmentDTO {
        private Long id;
        private String fileName;
        private String fileType;
        private Long fileSize;
        private String fileUrl;
        private LocalDateTime uploadedAt;
    }
    
    @Data
    public static class ReportCommentDTO {
        private Long id;
        private String content;
        private Long userId;
        private String userFullName;
        private String userAvatar;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
