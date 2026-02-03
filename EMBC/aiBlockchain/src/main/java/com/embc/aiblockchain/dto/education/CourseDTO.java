package com.embc.aiblockchain.dto.education;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PositiveOrZero;

@Getter
@Setter
public class CourseDTO extends BaseDTO {
    @NotBlank(message = "Code is required")
    private String code;
    
    @NotBlank(message = "Name is required")
    private String name;
    
    private String description;
    
    @PositiveOrZero(message = "Credits must be 0 or greater")
    private Integer credits;
    
    @NotNull(message = "Program ID is required")
    private Long programId;
    
    private Long majorId;
    
    // For response only
    private String programName;
    private String majorName;
}
