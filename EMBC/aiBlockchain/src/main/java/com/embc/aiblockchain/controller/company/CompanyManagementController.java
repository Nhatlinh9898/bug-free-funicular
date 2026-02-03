package com.embc.aiblockchain.controller.company;

import com.embc.aiblockchain.dto.company.AffiliatedCompanyRequest;
import com.embc.aiblockchain.dto.company.BranchRequest;
import com.embc.aiblockchain.model.audit.AuditLog;
import com.embc.aiblockchain.service.audit.AuditLogService;
import com.embc.aiblockchain.service.company.CompanyManagementService;
import com.embc.aiblockchain.service.company.CompanyStatisticsService;
import com.embc.aiblockchain.util.PaginationUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.converters.models.PageableAsQueryParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Tag(name = "Company Management", description = "APIs for managing affiliated companies and branches")
@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyManagementController {

    private final ICompanyManagementService companyService;
    private final CompanyStatisticsService statisticsService;
    private final AuditLogService auditLogService;

    @Autowired
    public CompanyManagementController(ICompanyManagementService companyService,
                                     CompanyStatisticsService statisticsService,
                                     AuditLogService auditLogService) {
        this.companyService = companyService;
        this.statisticsService = statisticsService;
        this.auditLogService = auditLogService;
    }

    // Affiliated Company Management
    @Operation(summary = "Create a new affiliated company")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CompanyBranchResponse> createCompany(
            @Valid @RequestBody AffiliatedCompanyRequest companyRequest,
            HttpServletRequest request) {
        log.info("Creating new company: {}", companyRequest.getCompanyName());

        CompanyBranchResponse response = companyService.createCompany(companyRequest);

        // Log audit
        auditLogService.logAudit(
            "COMPANY",
            response.getId(),
            "CREATE",
            null,
            response,
            "Created company: " + response.getCompanyName(),
            request
        );

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update an existing company")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CompanyBranchResponse> updateCompany(
            @Parameter(description = "ID of the company to update", required = true)
            @PathVariable Long id,
            @Valid @RequestBody AffiliatedCompanyRequest request,
            HttpServletRequest httpRequest) {
        log.info("Updating company with ID: {}", id);

        // Get existing company for audit log
        CompanyBranchResponse existing = companyService.getCompany(id);

        // Update the company
        CompanyBranchResponse updated = companyService.updateCompany(id, request);

        // Log audit
        auditLogService.logAudit(
            "COMPANY",
            id,
            "UPDATE",
            existing,
            updated,
            "Updated company: " + updated.getCompanyName(),
            httpRequest
        );

        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete a company")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCompany(
            @Parameter(description = "ID of the company to delete", required = true)
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        log.info("Deleting company with ID: {}", id);

        // Get company info for audit log before deletion
        CompanyBranchResponse company = companyService.getCompany(id);

        // Delete the company
        companyService.deleteCompany(id);

        // Log audit
        auditLogService.logAudit(
            "COMPANY",
            id,
            "DELETE",
            company,
            null,
            "Deleted company: " + company.getCompanyName(),
            httpRequest
        );

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get all companies with pagination and filtering")
    @GetMapping
    @PageableAsQueryParam
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<CompanyBranchResponse>> getAllCompanies(
            @Parameter(description = "Page number, starting from 0", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Sort by field (e.g., 'companyName,desc')")
            @RequestParam(defaultValue = "id,asc") String[] sort,

            @Parameter(description = "Filter by company type")
            @RequestParam(required = false) String companyType,

            @Parameter(description = "Search term for company name or code")
            @RequestParam(required = false) String search) {

        log.debug("Fetching companies with page={}, size={}, sort={}, type={}, search={}",
            page, size, sort, companyType, search);

        Pageable pageable = PaginationUtil.createPageable(page, size, sort);
        Page<CompanyBranchResponse> result = companyService.getAllCompanies(companyType, search, pageable);

        log.debug("Found {} companies", result.getTotalElements());
        return ResponseEntity.ok(result);
    }

    @Operation(summary = "Get a company by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CompanyBranchResponse> getCompany(
            @Parameter(description = "ID of the company to retrieve", required = true)
            @PathVariable Long id) {
        log.debug("Fetching company with ID: {}", id);
        CompanyBranchResponse company = companyService.getCompany(id);
        log.debug("Found company: {}", company.getCompanyName());
        return ResponseEntity.ok(company);
    }

    @Operation(summary = "Search companies with pagination")
    @GetMapping("/search")
    @PageableAsQueryParam
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<CompanyBranchResponse>> searchCompanies(
            @Parameter(description = "Search term for company name or code")
            @RequestParam(required = false) String searchTerm,

            @Parameter(description = "Page number, starting from 0", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Sort by field (e.g., 'companyName,desc')")
            @RequestParam(defaultValue = "id,asc") String[] sort) {

        log.debug("Searching companies with term: {}", searchTerm);
        Pageable pageable = PaginationUtil.createPageable(page, size, sort);
        Page<CompanyBranchResponse> result = companyService.searchCompanies(searchTerm, pageable);

        log.debug("Found {} companies matching search term: {}", result.getTotalElements(), searchTerm);
        return ResponseEntity.ok(result);
    }

    // Branch Management
    @Operation(summary = "Create a new branch")
    @PostMapping("/{companyId}/branches")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BranchResponse> createBranch(
            @Parameter(description = "ID of the company to add the branch to", required = true)
            @PathVariable Long companyId,
            
            @Valid @RequestBody BranchRequest request,
            HttpServletRequest httpRequest) {
        log.info("Creating new branch for company ID: {}", companyId);
        
        // Set company ID in request
        request.setCompanyId(companyId);
        
        // Create the branch
        BranchResponse response = companyService.createBranch(request);
        
        // Log audit
        auditLogService.logAudit(
            "BRANCH",
            response.getId(),
            "CREATE",
            null,
            response,
            "Created branch: " + response.getBranchName() + " for company ID: " + companyId,
            httpRequest
        );
        
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Update an existing branch")
    @PutMapping("/branches/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BranchResponse> updateBranch(
            @Parameter(description = "ID of the branch to update", required = true)
            @PathVariable Long id,
            
            @Valid @RequestBody BranchRequest request,
            HttpServletRequest httpRequest) {
        log.info("Updating branch with ID: {}", id);
        
        // Get existing branch for audit log
        BranchResponse existing = companyService.getBranch(id);
        
        // Update the branch
        BranchResponse updated = companyService.updateBranch(id, request);
        
        // Log audit
        auditLogService.logAudit(
            "BRANCH",
            id,
            "UPDATE",
            existing,
            updated,
            "Updated branch: " + updated.getBranchName(),
            httpRequest
        );
        
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Delete a branch")
    @DeleteMapping("/branches/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteBranch(
            @Parameter(description = "ID of the branch to delete", required = true)
            @PathVariable Long id,
            HttpServletRequest httpRequest) {
        log.info("Deleting branch with ID: {}", id);
        
        // Get branch info for audit log before deletion
        BranchResponse branch = companyService.getBranch(id);
        
        // Delete the branch
        companyService.deleteBranch(id);
        
        // Log audit
        auditLogService.logAudit(
            "BRANCH",
            id,
            "DELETE",
            branch,
            null,
            "Deleted branch: " + branch.getBranchName(),
            httpRequest
        );
        
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get a branch by ID")
    @GetMapping("/branches/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BranchResponse> getBranch(
            @Parameter(description = "ID of the branch to retrieve", required = true)
            @PathVariable Long id) {
        log.debug("Fetching branch with ID: {}", id);
        BranchResponse branch = companyService.getBranch(id);
        log.debug("Found branch: {}", branch.getBranchName());
        return ResponseEntity.ok(branch);
    }

    @Operation(summary = "Get branches by company with pagination")
    @GetMapping("/{companyId}/branches")
    @PageableAsQueryParam
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<BranchResponse>> getBranchesByCompany(
            @Parameter(description = "ID of the company to get branches for", required = true)
            @PathVariable Long companyId,
            
            @Parameter(description = "Page number, starting from 0", example = "0")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Number of items per page", example = "10")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "Sort by field (e.g., 'branchName,desc')")
            @RequestParam(defaultValue = "id,asc") String[] sort) {
        
        log.debug("Fetching branches for company ID: {} with page={}, size={}, sort={}", 
            companyId, page, size, sort);
            
        Pageable pageable = PaginationUtil.createPageable(page, size, sort);
        Page<BranchResponse> result = companyService.getBranchesByCompany(companyId, pageable);
        
        log.debug("Found {} branches for company ID: {}", result.getTotalElements(), companyId);
        return ResponseEntity.ok(result);
    }
    


    @Operation(summary = "Get company statistics")
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CompanyStatisticsResponse> getCompanyStatistics() {
        return ResponseEntity.ok(statisticsService.getCompanyStatistics());
    }

    @Operation(summary = "Get company statistics by type")
    @GetMapping("/statistics/type/{companyType}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CompanyStatisticsResponse> getCompanyStatisticsByType(@PathVariable String companyType) {
        return ResponseEntity.ok(statisticsService.getCompanyStatisticsByType(companyType));
    }
}
