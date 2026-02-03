package com.embc.aiblockchain.config;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.core.annotation.AliasFor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation for documenting education-related API endpoints.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Operation(security = {@SecurityRequirement(name = "bearerAuth")})
public @interface EducationApiDocumentation {
    
    @AliasFor(annotation = Operation.class, attribute = "summary")
    String summary() default "";
    
    @AliasFor(annotation = Operation.class, attribute = "description")
    String description() default "";
    
    @AliasFor(annotation = Operation.class, attribute = "operationId")
    String operationId() default "";
    
    @AliasFor(annotation = Operation.class, attribute = "tags")
    String[] tags() default {"Education"};
    
    @AliasFor(annotation = Operation.class, attribute = "responses")
    ApiResponse[] responses() default {
        @ApiResponse(
            responseCode = "200",
            description = "Successful operation",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Bad request",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden",
            content = @Content(mediaType = "application/json")
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Not found",
            content = @Content(mediaType = "application/json")
        )
    };
    
    @AliasFor(annotation = Operation.class, attribute = "hidden")
    boolean hidden() default false;
    
    /**
     * Annotation for pagination parameters.
     */
    @Target({ElementType.METHOD, ElementType.PARAMETER})
    @Retention(RetentionPolicy.RUNTIME)
    @Parameter(
        name = "page",
        description = "Page number (0..N)",
        schema = @Schema(type = "integer", defaultValue = "0"),
        in = ParameterIn.QUERY
    )
    @Parameter(
        name = "size",
        description = "Number of items per page",
        schema = @Schema(type = "integer", defaultValue = "20"),
        in = ParameterIn.QUERY
    )
    @Parameter(
        name = "sort",
        description = "Sorting criteria in the format: property(,asc|desc). Default sort order is ascending.",
        schema = @Schema(type = "string"),
        in = ParameterIn.QUERY
    )
    @interface PaginationParams {}
    
    /**
     * Annotation for date range parameters.
     */
    @Target(ElementType.PARAMETER)
    @Retention(RetentionPolicy.RUNTIME)
    @Parameter(
        name = "startDate",
        description = "Start date (inclusive)",
        required = true,
        schema = @Schema(type = "string", format = "date")
    )
    @Parameter(
        name = "endDate",
        description = "End date (inclusive)",
        required = true,
        schema = @Schema(type = "string", format = "date")
    )
    @interface DateRangeParams {}
    
    /**
     * Annotation for file upload parameters.
     */
    @Target(ElementType.PARAMETER)
    @Retention(RetentionPolicy.RUNTIME)
    @Parameter(
        name = "file",
        description = "File to upload",
        required = true,
        content = @Content(mediaType = "multipart/form-data")
    )
    @interface FileUploadParam {}
    
    /**
     * Annotation for ID path variables.
     */
    @Target(ElementType.PARAMETER)
    @Retention(RetentionPolicy.RUNTIME)
    @Parameter(
        name = "id",
        description = "ID of the resource",
        required = true,
        schema = @Schema(type = "integer", format = "int64")
    )
    @interface IdParam {}
    
    /**
     * Annotation for student ID path variables.
     */
    @Target(ElementType.PARAMETER)
    @Retention(RetentionPolicy.RUNTIME)
    @Parameter(
        name = "studentId",
        description = "ID of the student",
        required = true,
        schema = @Schema(type = "integer", format = "int64")
    )
    @interface StudentIdParam {}
    
    /**
     * Annotation for teacher ID path variables.
     */
    @Target(ElementType.PARAMETER)
    @Retention(RetentionPolicy.RUNTIME)
    @Parameter(
        name = "teacherId",
        description = "ID of the teacher",
        required = true,
        schema = @Schema(type = "integer", format = "int64")
    )
    @interface TeacherIdParam {}
    
    /**
     * Annotation for course ID path variables.
     */
    @Target(ElementType.PARAMETER)
    @Retention(RetentionPolicy.RUNTIME)
    @Parameter(
        name = "courseId",
        description = "ID of the course",
        required = true,
        schema = @Schema(type = "integer", format = "int64")
    )
    @interface CourseIdParam {}
}
