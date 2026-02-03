package com.ecommerce.docs;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "API Documentation", description = "API documentation endpoints")
public class ApiDocumentation {
    
    @GetMapping("/api/docs")
    @Operation(
        summary = "Get API Documentation",
        description = "Returns the OpenAPI documentation for the Blockchain Monitoring API",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "Successfully retrieved API documentation",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Object.class)
                )
            ),
            @ApiResponse(
                responseCode = "500",
                description = "Internal server error",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Object.class)
                )
            )
        }
    )
    public Object getApiDocumentation() {
        return "API documentation available at /swagger-ui.html";
    }
    
    @GetMapping("/api/docs/health")
    @Operation(
        summary = "Check API Health",
        description = "Returns the health status of the API",
        parameters = {
            @Parameter(
                name = "includeDetails",
                in = ParameterIn.QUERY,
                description = "Whether to include detailed health information"
            )
        },
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "API is healthy",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Object.class)
                )
            ),
            @ApiResponse(
                responseCode = "503",
                description = "API is unhealthy",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = Object.class)
                )
            )
        }
    )
    public Object getApiHealth(@Parameter(hidden = true) boolean includeDetails) {
        return "API is healthy";
    }
}
