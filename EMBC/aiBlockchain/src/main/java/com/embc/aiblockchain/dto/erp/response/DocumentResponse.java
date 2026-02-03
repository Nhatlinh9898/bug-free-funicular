package com.embc.aiblockchain.dto.erp.response;

import com.embc.aiblockchain.model.erp.Document;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Document response")
public class DocumentResponse {
    
    @Schema(description = "Document ID", example = "1")
    private Long id;
    
    @Schema(description = "Unique document number", example = "DOC-ABC123")
    private String documentNumber;
    
    @Schema(description = "Name of the document")
    private String name;
    
    @Schema(description = "Description of the document")
    private String description;
    
    @Schema(description = "Type of the document")
    private String documentType;
    
    @Schema(description = "Display name of the document type")
    private String documentTypeDisplayName;
    
    @Schema(description = "Status of the document")
    private String status;
    
    @Schema(description = "Display name of the status")
    private String statusDisplayName;
    
    @Schema(description = "File type (MIME type)")
    private String fileType;
    
    @Schema(description = "File size in bytes")
    private Long fileSize;
    
    @Schema(description = "Formatted file size (e.g., '2.5 MB')")
    private String formattedFileSize;
    
    @Schema(description = "File extension")
    private String fileExtension;
    
    @Schema(description = "Whether the document is encrypted")
    private boolean encrypted;
    
    @Schema(description = "ID of the employee this document belongs to, if any")
    private Long employeeId;
    
    @Schema(description = "Name of the employee")
    private String employeeName;
    
    @Schema(description = "Employee code")
    private String employeeCode;
    
    @Schema(description = "ID of the contract this document is associated with, if any")
    private Long contractId;
    
    @Schema(description = "Contract number, if applicable")
    private String contractNumber;
    
    @Schema(description = "Download URL for the document")
    private String downloadUrl;
    
    @Schema(description = "Preview URL for the document, if available")
    private String previewUrl;
    
    @Schema(description = "Thumbnail URL for the document, if available")
    private String thumbnailUrl;
    
    @Schema(description = "Tags for categorizing the document")
    private String[] tags;
    
    @Schema(description = "Expiration date of the document, if applicable")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expiresAt;
    
    @Schema(description = "Whether the document has expired")
    private boolean expired;
    
    @Schema(description = "Number of days until expiration (negative if expired)")
    private Long daysUntilExpiration;
    
    @Schema(description = "Custom metadata in JSON format")
    private String metadata;
    
    @Schema(description = "Name of the user who created this document")
    private String createdBy;
    
    @Schema(description = "Date and time when the document was created")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @Schema(description = "Date and time when the document was last updated")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
    
    // Additional fields for UI
    @Schema(description = "Whether the document is an image")
    private boolean isImage;
    
    @Schema(description = "Whether the document is a PDF")
    private boolean isPdf;
    
    @Schema(description = "Whether the document is a spreadsheet")
    private boolean isSpreadsheet;
    
    @Schema(description = "Whether the document is a word processing document")
    private boolean isWordDocument;
    
    @Schema(description = "Whether the document is a presentation")
    private boolean isPresentation;
    
    @Schema(description = "Whether the document is an archive (ZIP, RAR, etc.)")
    private boolean isArchive;
    
    @Schema(description = "Whether the document is a text file")
    private boolean isText;
    
    @Schema(description = "Whether the document is viewable in the browser")
    private boolean isViewableInBrowser;
    
    @Schema(description = "Icon class for the document type")
    private String iconClass;
    
    @Schema(description = "Color code for the document type")
    private String colorCode;
    
    @Schema(description = "Version number of the document")
    private Long version;
    
    @Schema(description = "Whether this is the latest version")
    private boolean latestVersion = true;
    
    @Schema(description = "ID of the original document, if this is a version")
    private Long originalDocumentId;
    
    @Schema(description = "Number of pages, if the document is a PDF or image")
    private Integer pageCount;
    
    @Schema(description = "Dimensions of the document, if applicable (e.g., '210x297mm' for A4)")
    private String dimensions;
    
    @Schema(description = "Checksum/hash of the file content")
    private String checksum;
    
    @Schema(description = "Whether the document has been signed")
    private boolean signed;
    
    @Schema(description = "Date and time when the document was signed, if applicable")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime signedAt;
    
    @Schema(description = "Name of the signer, if applicable")
    private String signedBy;
    
    @Schema(description = "Digital signature, if applicable")
    private String digitalSignature;
}
