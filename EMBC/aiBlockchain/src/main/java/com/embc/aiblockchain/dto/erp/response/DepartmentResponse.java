package com.embc.aiblockchain.dto.erp.response;

import com.embc.aiblockchain.model.erp.Department;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Department response")
public class DepartmentResponse {
    
    @Schema(description = "Department ID", example = "1")
    private Long id;
    
    @Schema(description = "Department code", example = "IT")
    private String code;
    
    @Schema(description = "Department name", example = "Information Technology")
    private String name;
    
    @Schema(description = "Department description", example = "IT Department handles all technology related matters")
    private String description;
    
    @Schema(description = "Parent department ID, if any", example = "1")
    private Long parentDepartmentId;
    
    @Schema(description = "Parent department name, if any", example = "Technology Division")
    private String parentDepartmentName;
    
    @Schema(description = "Manager's employee ID, if any", example = "101")
    private Long managerId;
    
    @Schema(description = "Manager's full name, if any", example = "John Doe")
    private String managerName;
    
    @Schema(description = "Whether the department is active", example = "true")
    private boolean active;
    
    @Schema(description = "Department type", example = "DEPARTMENT")
    private String type;
    
    @Schema(description = "Cost center code, if any", example = "CC-IT-001")
    private String costCenterCode;
    
    @Schema(description = "Location ID where the department is based", example = "1")
    private Long locationId;
    
    @Schema(description = "Location name, if any", example = "Head Office")
    private String locationName;
    
    @Schema(description = "Budget code for the department, if any", example = "BUD-IT-2023")
    private String budgetCode;
    
    @Schema(description = "Contact number for the department", example = "+84912345678")
    private String contactNumber;
    
    @Schema(description = "Email address for the department", example = "it@company.com")
    private String email;
    
    @Schema(description = "Number of employees in this department")
    private Integer employeeCount;
    
    @Schema(description = "Number of positions in this department")
    private Integer positionCount;
    
    @Schema(description = "Number of child departments")
    private Integer childDepartmentCount;
    
    @Schema(description = "Date and time when the department was created")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    
    @Schema(description = "Date and time when the department was last updated")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
