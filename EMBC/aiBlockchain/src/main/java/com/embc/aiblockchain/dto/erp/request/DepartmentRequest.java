package com.embc.aiblockchain.dto.erp.request;

import com.embc.aiblockchain.model.erp.Department;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Department creation/update request")
public class DepartmentRequest {
    
    @NotBlank(message = "Department code is required")
    @Size(max = 20, message = "Department code must not exceed 20 characters")
    @Schema(description = "Unique department code", example = "IT")
    private String code;
    
    @NotBlank(message = "Department name is required")
    @Size(max = 100, message = "Department name must not exceed 100 characters")
    @Schema(description = "Department name", example = "Information Technology")
    private String name;
    
    @Schema(description = "Department description", example = "IT Department handles all technology related matters")
    private String description;
    
    @Schema(description = "ID of the parent department, if any", example = "1")
    private Long parentDepartmentId;
    
    @Schema(description = "Manager's employee ID, if any", example = "101")
    private Long managerId;
    
    @Schema(description = "Whether the department is active", example = "true")
    private boolean active = true;
    
    @Schema(description = "Department type (e.g., DEPARTMENT, DIVISION, TEAM)", example = "DEPARTMENT")
    private Department.DepartmentType type = Department.DepartmentType.DEPARTMENT;
    
    @Schema(description = "Cost center code, if any", example = "CC-IT-001")
    private String costCenterCode;
    
    @Schema(description = "Location ID where the department is based", example = "1")
    private Long locationId;
    
    @Schema(description = "Budget code for the department, if any", example = "BUD-IT-2023")
    private String budgetCode;
    
    @Schema(description = "Contact number for the department", example = "+84912345678")
    private String contactNumber;
    
    @Schema(description = "Email address for the department", example = "it@company.com")
    private String email;
}
