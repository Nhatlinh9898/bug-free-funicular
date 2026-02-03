package com.embc.aiblockchain.dto.company;

import jakarta.validation.constraints.*;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
public class AffiliatedCompanyRequest {
    
    @Schema(description = "Mã công ty", example = "C001")
    @NotBlank(message = "Mã công ty không được để trống")
    @Size(max = 20, message = "Mã công ty không được vượt quá 20 ký tự")
    private String companyCode;
    
    @Schema(description = "Tên công ty", example = "Công ty TNHH A")
    @NotBlank(message = "Company name is required")
    @Size(min = 3, max = 100, message = "Company name must be between 3 and 100 characters")
    @Pattern(regexp = "^[\p{L}0-9 .,'&-]+$", message = "Company name contains invalid characters")
    private String companyName;
    
    @Schema(description = "Loại công ty", example = "TNHH")
    @NotBlank(message = "Company type is required")
    @Pattern(regexp = "^(SUPPLIER|CUSTOMER|PARTNER|DISTRIBUTOR|DEALER|OTHER)$", 
             message = "Invalid company type. Must be one of: SUPPLIER, CUSTOMER, PARTNER, DISTRIBUTOR, DEALER, OTHER")
    private String companyType;
    
    @Schema(description = "Mã số thuế", example = "0123456789")
    @NotBlank(message = "Tax code is required")
    @Size(min = 10, max = 20, message = "Tax code must be between 10 and 20 characters")
    @Pattern(regexp = "^[0-9-]+", message = "Tax code must contain only numbers and hyphens")
    private String taxCode;
    
    @Schema(description = "Địa chỉ", example = "123 Đường ABC")
    @Size(max = 200, message = "Địa chỉ không được vượt quá 200 ký tự")
    private String address;
    
    @Schema(description = "Số điện thoại", example = "0123456789")
    @Pattern(regexp = "^\d{10}$", message = "Số điện thoại phải là 10 chữ số")
    private String phoneNumber;
    
    @Schema(description = "Email", example = "info@company.com")
    @Email(message = "Email không hợp lệ")
    @Size(max = 100, message = "Email không được vượt quá 100 ký tự")
    private String email;
    
    @Schema(description = "Website", example = "https://company.com")
    @Size(max = 100, message = "Website không được vượt quá 100 ký tự")
    private String website;
    
    @Schema(description = "Người đại diện pháp luật", example = "Nguyễn Văn A")
    @Size(max = 100, message = "Người đại diện không được vượt quá 100 ký tự")
    private String legalRepresentative;
    
    @Schema(description = "Mô tả", example = "Công ty chuyên về lĩnh vực XYZ")
    @Size(max = 1000, message = "Mô tả không được vượt quá 1000 ký tự")
    private String description;
    
    @Schema(description = "Trạng thái hoạt động", example = "true")
    private Boolean isActive = true;
}
