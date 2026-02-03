package com.embc.aiblockchain.dto.erp.request;

import com.embc.aiblockchain.model.erp.Document;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Data
@Schema(description = "Document upload/update request")
public class DocumentRequest {
    
    @NotBlank(message = "Document name is required")
    @Size(max = 255, message = "Document name must not exceed 255 characters")
    @Schema(description = "Name of the document", example = "Employment Contract - John Doe")
    private String name;
    
    @Schema(description = "Description of the document")
    private String description;
    
    @NotNull(message = "Document type is required")
    @Schema(description = "Type of the document", example = "CONTRACT_LABOR")
    private Document.DocumentType documentType;
    
    @Schema(description = "ID of the employee this document belongs to, if any")
    private Long employeeId;
    
    @Schema(description = "ID of the contract this document is associated with, if any")
    private Long contractId;
    
    @Schema(description = "Tags for categorizing the document (comma-separated)")
    private String tags;
    
    @Schema(description = "Whether the document should be encrypted", example = "false")
    private boolean encrypted = false;
    
    @Schema(description = "Expiration date of the document, if applicable")
    private LocalDateTime expiresAt;
    
    @Schema(description = "Custom metadata in JSON format")
    private String metadata;
    
    @Schema(description = "The actual file to upload")
    private MultipartFile file;
    
    @Schema(description = "Whether to notify relevant parties after upload", example = "true")
    private boolean notifyParties = true;
    
    @Schema(description = "List of email addresses to notify (comma-separated)")
    private String notificationEmails;
    
    @Schema(description = "Custom message for notification emails")
    private String notificationMessage;
    
    @Schema(description = "Whether to require digital signature", example = "false")
    private boolean requireDigitalSignature = false;
    
    @Schema(description = "Whether to generate a watermark on the document", example = "true")
    private boolean addWatermark = true;
    
    @Schema(description = "Custom watermark text, if different from default")
    private String watermarkText;
    
    @Schema(description = "Whether to OCR the document text if it's an image/PDF")
    private boolean performOcr = false;
}
