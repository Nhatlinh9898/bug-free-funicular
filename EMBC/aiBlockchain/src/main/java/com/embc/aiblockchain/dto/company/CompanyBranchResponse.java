package com.embc.aiblockchain.dto.company;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CompanyBranchResponse {
    
    @Schema(description = "ID công ty", example = "1")
    private Long id;
    
    @Schema(description = "Mã công ty", example = "C001")
    private String companyCode;
    
    @Schema(description = "Tên công ty", example = "Công ty TNHH A")
    private String companyName;
    
    @Schema(description = "Loại công ty", example = "TNHH")
    private String companyType;
    
    @Schema(description = "Mã số thuế", example = "0123456789")
    private String taxCode;
    
    @Schema(description = "Địa chỉ", example = "123 Đường ABC")
    private String address;
    
    @Schema(description = "Số điện thoại", example = "0123456789")
    private String phoneNumber;
    
    @Schema(description = "Email", example = "info@company.com")
    private String email;
    
    @Schema(description = "Website", example = "https://company.com")
    private String website;
    
    @Schema(description = "Người đại diện pháp luật", example = "Nguyễn Văn A")
    private String legalRepresentative;
    
    @Schema(description = "Mô tả", example = "Công ty chuyên về lĩnh vực XYZ")
    private String description;
    
    @Schema(description = "Trạng thái hoạt động", example = "true")
    private Boolean isActive;
    
    @Schema(description = "Ngày tạo", example = "2025-06-06T17:55:04+09:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private LocalDateTime createdAt;
    
    @Schema(description = "Ngày cập nhật", example = "2025-06-06T17:55:04+09:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
    private LocalDateTime updatedAt;
    
    @Schema(description = "Danh sách chi nhánh")
    private List<BranchResponse> branches;
    
    @Data
    public static class BranchResponse {
        @Schema(description = "ID chi nhánh", example = "1")
        private Long id;
        
        @Schema(description = "Mã chi nhánh", example = "B001")
        private String branchCode;
        
        @Schema(description = "Tên chi nhánh", example = "Chi nhánh A")
        private String branchName;
        
        @Schema(description = "Loại chi nhánh", example = "Đại lý")
        private String branchType;
        
        @Schema(description = "Địa chỉ", example = "123 Đường ABC")
        private String address;
        
        @Schema(description = "Số điện thoại", example = "0123456789")
        private String phoneNumber;
        
        @Schema(description = "Email", example = "info@branch.com")
        private String email;
        
        @Schema(description = "Tên quản lý", example = "Nguyễn Văn A")
        private String managerName;
        
        @Schema(description = "Email quản lý", example = "manager@branch.com")
        private String managerEmail;
        
        @Schema(description = "Số điện thoại quản lý", example = "0123456789")
        private String managerPhone;
        
        @Schema(description = "Mô tả", example = "Chi nhánh tại thành phố A")
        private String description;
        
        @Schema(description = "Trạng thái hoạt động", example = "true")
        private Boolean isActive;
        
        @Schema(description = "Ngày tạo", example = "2025-06-06T17:55:04+09:00")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
        private LocalDateTime createdAt;
        
        @Schema(description = "Ngày cập nhật", example = "2025-06-06T17:55:04+09:00")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
        private LocalDateTime updatedAt;
    }
}
