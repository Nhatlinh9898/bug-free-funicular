package com.embc.aiblockchain.dto.education;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PositiveOrZero;

@Getter
@Setter
public class EducationLevelDTO extends BaseDTO {
    @NotBlank(message = "Code is required")
    private String code;
    
    @NotBlank(message = "Name is required")
    private String name;
    
    private String description;
    
    @PositiveOrZero(message = "Minimum age must be 0 or greater")
    private Integer minAge;
    
    @PositiveOrZero(message = "Maximum age must be 0 or greater")
    private Integer maxAge;
}
