package com.embc.aiblockchain.model.education;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "activity_documents")
public class ActivityDocument extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false)
    private ExtracurricularActivity activity;
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "file_name", nullable = false)
    private String fileName;
    
    @Column(name = "file_type")
    private String fileType;
    
    @Column(name = "file_size")
    private Long fileSize;
    
    @Column(name = "file_path", nullable = false)
    private String filePath;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "uploaded_by")
    private String uploadedBy;
    
    @Column(name = "uploaded_at")
    private LocalDateTime uploadedAt = LocalDateTime.now();
    
    @Column(name = "is_public")
    private boolean isPublic = false;
    
    @Enumerated(EnumType.STRING)
    private DocumentType documentType;
    
    public enum DocumentType {
        INFORMATION, CONSENT_FORM, REGISTRATION_FORM, 
        RULES, SCHEDULE, PHOTOS, RESULTS, CERTIFICATE, OTHER
    }
}
