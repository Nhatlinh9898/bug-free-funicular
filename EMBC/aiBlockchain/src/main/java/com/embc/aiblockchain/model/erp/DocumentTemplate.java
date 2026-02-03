package com.embc.aiblockchain.model.erp;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "document_templates")
public class DocumentTemplate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String code;
    
    @Column(nullable = false)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TemplateType templateType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Document.DocumentType documentType;
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "is_active", nullable = false)
    private boolean active = true;
    
    @Column(name = "is_system", nullable = false)
    private boolean system = false;
    
    @Column(name = "version", nullable = false)
    private String version = "1.0";
    
    @Column(name = "variables", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String variables;
    
    @Column(name = "preview_image_url")
    private String previewImageUrl;
    
    @Column(name = "default_file_name")
    private String defaultFileName;
    
    @Column(name = "file_extension")
    private String fileExtension;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "output_format")
    private OutputFormat outputFormat = OutputFormat.PDF;
    
    @Column(name = "requires_approval", nullable = false)
    private boolean requiresApproval = true;
    
    @Column(name = "approval_workflow")
    private String approvalWorkflow;
    
    @Column(name = "retention_days")
    private Integer retentionDays;
    
    @Column(name = "tags")
    private String tags;
    
    @Column(name = "category")
    private String category;
    
    @Column(name = "created_by")
    private String createdBy;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_by")
    private String updatedBy;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Version
    private Long versionNumber;
    
    @PrePersist
    protected void onCreate() {
        if (this.code == null) {
            this.code = "TMPL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }
    
    public enum TemplateType {
        CONTRACT_LABOR,      // Hợp đồng lao động
        CONTRACT_COMMERCIAL, // Hợp đồng thương mại
        OFFER_LETTER,        // Thư mời làm việc
        TERMINATION_LETTER,  // Thông báo chấm dứt hợp đồng
        WARNING_LETTER,      // Thư cảnh báo
        CERTIFICATE,         // Giấy chứng nhận
        REPORT,              // Báo cáo
        EMAIL_TEMPLATE,      // Mẫu email
        OTHER                // Loại khác
    }
    
    public enum OutputFormat {
        PDF,                 // PDF format
        DOCX,                // Microsoft Word
        XLSX,                // Microsoft Excel
        PPTX,                // Microsoft PowerPoint
        HTML,                // HTML format
        TXT,                 // Plain text
        PNG,                 // Image format
        JPG,                 // Image format
        OTHER                // Other formats
    }
    
    // Helper methods
    public String getFullTemplateName() {
        return String.format("%s (%s v%s)", name, code, version);
    }
    
    public boolean isEditable() {
        return !system; // System templates cannot be edited
    }
    
    public boolean isDeletable() {
        return !system; // System templates cannot be deleted
    }
}
