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
@Table(name = "documents")
public class Document {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String documentNumber;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType documentType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status = DocumentStatus.DRAFT;
    
    @Column(nullable = false)
    private String filePath;
    
    private String fileType;
    private Long fileSize;
    
    @Column(unique = true)
    private String storageKey;
    
    @Column(nullable = false)
    private String mimeType;
    
    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String metadata;
    
    private String tags;
    
    @Column(nullable = false)
    private boolean encrypted = false;
    
    private String encryptionKeyId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    private Employee employee;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id")
    private EmployeeContract contract;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;
    
    @CreationTimestamp
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    private LocalDateTime expiresAt;
    
    private String checksum;
    
    @Version
    private Long version;
    
    public enum DocumentType {
        CONTRACT_LABOR,      // Hợp đồng lao động
        CONTRACT_COMMERCIAL, // Hợp đồng thương mại
        ID_CARD,            // CMND/CCCD
        DEGREE,             // Bằng cấp
        CERTIFICATE,        // Chứng chỉ
        ORDER,              // Đơn hàng
        INVOICE,            // Hóa đơn
        RECEIPT,            // Biên lai
        EMAIL,              // Email xác nhận
        OTHER               // Loại khác
    }
    
    public enum DocumentStatus {
        DRAFT,              // Bản nháp
        PENDING_APPROVAL,   // Chờ phê duyệt
        APPROVED,           // Đã phê duyệt
        REJECTED,           // Đã từ chối
        EXPIRED,            // Hết hạn
        ARCHIVED            // Lưu trữ
    }
    
    @PrePersist
    protected void onCreate() {
        if (this.documentNumber == null) {
            this.documentNumber = "DOC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        if (this.storageKey == null) {
            this.storageKey = UUID.randomUUID().toString();
        }
    }
    
    public String getDownloadUrl() {
        return "/api/documents/" + this.id + "/download";
    }
    
    public String getPreviewUrl() {
        return "/api/documents/" + this.id + "/preview";
    }
}
