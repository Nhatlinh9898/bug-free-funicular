package com.embc.aiblockchain.controller.audit;

import com.embc.aiblockchain.model.audit.AuditLog;
import com.embc.aiblockchain.service.audit.AuditLogService;
import com.embc.aiblockchain.util.PaginationUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@Tag(name = "Audit Logs", description = "APIs for managing audit logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR')")
    @Operation(
        summary = "Get audit logs with filtering",
        description = "Retrieve audit logs with optional filtering by entity type, action, user, and date range"
    )
    @PageableAsQueryParam
    public ResponseEntity<Page<AuditLog>> getAuditLogs(
            @Parameter(description = "Entity type (e.g., 'COMPANY', 'BRANCH')")
            @RequestParam(required = false) String entityType,
            
            @Parameter(description = "Entity ID")
            @RequestParam(required = false) Long entityId,
            
            @Parameter(description = "Action type (e.g., 'CREATE', 'UPDATE', 'DELETE')")
            @RequestParam(required = false) AuditLog.AuditAction action,
            
            @Parameter(description = "Username")
            @RequestParam(required = false) String username,
            
            @Parameter(description = "Start date (ISO format)")
            @RequestParam(required = false) LocalDateTime startDate,
            
            @Parameter(description = "End date (ISO format)")
            @RequestParam(required = false) LocalDateTime endDate,
            
            @Parameter(hidden = true) Pageable pageable) {
        
        Page<AuditLog> logs = auditLogService.getAuditLogs(
            entityType, entityId, action, username, startDate, endDate, pageable);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR')")
    @Operation(summary = "Get audit log by ID")
    @ApiResponse(
        responseCode = "200",
        description = "Audit log found",
        content = @Content(schema = @Schema(implementation = AuditLog.class))
    )
    @ApiResponse(responseCode = "404", description = "Audit log not found")
    public ResponseEntity<AuditLog> getAuditLogById(
            @Parameter(description = "ID of the audit log", required = true, in = ParameterIn.PATH)
            @PathVariable Long id) {
        return auditLogService.getAuditLogById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/entities/{entityType}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR')")
    @Operation(summary = "Get audit logs by entity type")
    @PageableAsQueryParam
    public ResponseEntity<Page<AuditLog>> getAuditLogsByEntityType(
            @Parameter(description = "Entity type (e.g., 'COMPANY', 'BRANCH')", required = true, in = ParameterIn.PATH)
            @PathVariable String entityType,
            
            @Parameter(hidden = true) Pageable pageable) {
        return ResponseEntity.ok(auditLogService.getAuditLogs(entityType, null, null, null, null, null, pageable));
    }

    @GetMapping("/users/{username}")
    @PreAuthorize("hasAnyRole('ADMIN', 'AUDITOR')")
    @Operation(summary = "Get audit logs by username")
    @PageableAsQueryParam
    public ResponseEntity<Page<AuditLog>> getAuditLogsByUsername(
            @Parameter(description = "Username", required = true, in = ParameterIn.PATH)
            @PathVariable String username,
            
            @Parameter(hidden = true) Pageable pageable) {
        return ResponseEntity.ok(auditLogService.getAuditLogs(null, null, null, username, null, null, pageable));
    }
}
