package com.embc.aiblockchain.dto.education;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Base DTO class containing common fields for all DTOs.
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Base DTO containing common fields for all DTOs")
public abstract class BaseDTO {
    
    @Schema(
        description = "Unique identifier of the resource",
        example = "1",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private Long id;
    
    @Schema(
        description = "Timestamp when the resource was created",
        example = "2023-01-01T12:00:00",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private LocalDateTime createdAt;
    
    @Schema(
        description = "Timestamp when the resource was last updated",
        example = "2023-01-02T15:30:00",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    private LocalDateTime updatedAt;
    
    @Schema(
        description = "Indicates if the resource is active",
        example = "true",
        defaultValue = "true"
    )
    private boolean active = true;
}
