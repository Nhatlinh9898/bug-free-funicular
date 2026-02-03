package com.embc.aiblockchain.dto.company;

import jakarta.validation.constraints.*;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
public class BranchRequest {
    
    @Schema(description = "Mã chi nhánh", example = "B001")
    @NotBlank(message = "Mã chi nhánh không được để trống")
    @Size(min = 3, max = 20, message = "Mã chi nhánh phải từ 3 đến 20 ký tự")
    @ValidCode
    private String branchCode;
    
    @Schema(description = "Tên chi nhánh", example = "Chi nhánh Hà Nội")
    @NotBlank(message = "Tên chi nhánh không được để trống")
    @Size(min = 3, max = 100, message = "Tên chi nhánh phải từ 3 đến 100 ký tự")
    @ValidName
    private String branchName;
    
    @Schema(description = "Loại chi nhánh", example = "CHINHANH")
    @NotBlank(message = "Loại chi nhánh không được để trống")
    @Pattern(regexp = "^(CHINHANH|CUA_HANG|KHO|VAN_PHONG|KHAC)$", 
             message = "Loại chi nhánh không hợp lệ. Giá trị hợp lệ: CHINHANH, CUA_HANG, KHO, VAN_PHONG, KHAC")
    private String branchType;
    
    @Schema(description = "ID của công ty liên kết", example = "1")
    @NotNull(message = "ID công ty không được để trống")
    private Long companyId;
    
    @Schema(description = "Địa chỉ", example = "123 Đường ABC")
    @Size(max = 200, message = "Địa chỉ không được vượt quá 200 ký tự")
    private String address;
    
    @Schema(description = "Số điện thoại", example = "0123456789")
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9-+()\\s]{10,20}$", message = "Invalid phone number format")
    private String phoneNumber;
    
    @Schema(description = "Email", example = "info@branch.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;
    
    @Schema(description = "Tên quản lý", example = "Nguyễn Văn A")
    @NotBlank(message = "Manager name is required")
    @Size(max = 100, message = "Manager name must not exceed 100 characters")
    private String managerName;
    
    @Schema(description = "Số điện thoại quản lý", example = "0123456789")
    @NotBlank(message = "Manager phone is required")
    @Pattern(regexp = "^[0-9-+()\\s]{10,20}$", message = "Invalid manager phone format")
    private String managerPhone;
    
    @Schema(description = "Email quản lý", example = "manager@branch.com")
    @Email(message = "Email quản lý không hợp lệ")
    @Size(max = 100, message = "Email quản lý không được vượt quá 100 ký tự")
    private String managerEmail;
    
    private String managerPhone;
    
    @Schema(description = "Mô tả", example = "Chi nhánh tại thành phố A")
    @Size(max = 1000, message = "Mô tả không được vượt quá 1000 ký tự")
    private String description;
    
    @Schema(description = "Trạng thái hoạt động", example = "true")
    private Boolean isActive = true;
}
