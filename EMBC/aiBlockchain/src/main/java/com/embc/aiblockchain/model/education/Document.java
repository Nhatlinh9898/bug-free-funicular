package com.embc.aiblockchain.model.education;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "documents")
public class Document extends BaseEntity {
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String fileName;
    
    private String fileType;
    private Long fileSize;
    private String filePath;
    private String description;
    
    @Enumerated(EnumType.STRING)
    private DocumentType documentType;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;
    
    private LocalDateTime uploadedAt = LocalDateTime.now();
    private boolean isPublic = false;
    private boolean isArchived = false;
    
    // For student documents
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;
    
    // For teacher documents
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;
    
    // For course materials
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;
    
    @Enumerated(EnumType.STRING)
    private DocumentStatus status = DocumentStatus.ACTIVE;
    
    public enum DocumentType {
        ID_CARD, TRANSCRIPT, CERTIFICATE, 
        COURSE_MATERIAL, ASSIGNMENT, EXAM_PAPER, 
        RESULT, OTHER
    }
    
    public enum DocumentStatus {
        ACTIVE, ARCHIVED, DELETED
    }
}
