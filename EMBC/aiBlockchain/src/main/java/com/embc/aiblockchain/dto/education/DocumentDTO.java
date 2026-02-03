package com.embc.aiblockchain.dto.education;

import com.embc.aiblockchain.model.education.Document;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DocumentDTO extends BaseDTO {
    private Long id;
    
    @NotBlank(message = "Document name is required")
    private String name;
    
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String filePath;
    private String fileUrl;
    private String description;
    
    @NotNull(message = "Document type is required")
    private Document.DocumentType documentType;
    
    private Long uploadedById;
    private String uploadedByName;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime uploadedAt;
    
    private boolean isPublic = false;
    private boolean isArchived = false;
    
    // Related entities
    private Long studentId;
    private String studentName;
    private Long teacherId;
    private String teacherName;
    private Long courseId;
    private String courseName;
    
    // For file upload
    private transient MultipartFile file;
    
    // For response only
    private String fileSizeFormatted;
    private String icon;
    private String previewUrl;
    private String downloadUrl;
    
    // For search/filter
    private LocalDateTime uploadedAtFrom;
    private LocalDateTime uploadedAtTo;
    private Long minFileSize;
    private Long maxFileSize;
}
