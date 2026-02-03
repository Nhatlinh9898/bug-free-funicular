package com.embc.aiblockchain.controller.company;

import com.embc.aiblockchain.dto.company.CompanyStatisticsResponse;
import com.embc.aiblockchain.service.company.CompanyStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/company-statistics")
@Tag(name = "Company Statistics", description = "APIs for company and branch statistics")
public class CompanyStatisticsController {

    private final CompanyStatisticsService statisticsService;

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get overall company statistics",
            description = "Retrieves comprehensive statistics about companies and branches")
    public ResponseEntity<CompanyStatisticsResponse> getCompanyStatistics() {
        log.info("Fetching company statistics");
        return ResponseEntity.ok(statisticsService.getCompanyStatistics());
    }

    @GetMapping("/type/{companyType}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get statistics by company type",
            description = "Retrieves statistics for companies of a specific type")
    public ResponseEntity<CompanyStatisticsResponse> getCompanyStatisticsByType(
            @Parameter(description = "Type of company to filter by", required = true)
            @PathVariable String companyType) {
        log.info("Fetching statistics for company type: {}", companyType);
        return ResponseEntity.ok(statisticsService.getCompanyStatisticsByType(companyType));
    }

    @GetMapping("/growth")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get company growth statistics",
            description = "Retrieves growth statistics for companies over a time period")
    public ResponseEntity<Map<String, Object>> getCompanyGrowthStatistics(
            @Parameter(description = "Start date (yyyy-MM-dd)", required = true, example = "2023-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (yyyy-MM-dd)", required = true, example = "2023-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Grouping period (DAY, WEEK, MONTH, YEAR)", example = "MONTH")
            @RequestParam(defaultValue = "MONTH") String groupBy) {
        log.info("Fetching company growth statistics from {} to {} grouped by {}", startDate, endDate, groupBy);
        return ResponseEntity.ok(statisticsService.getCompanyGrowthStatistics(startDate, endDate, groupBy.toUpperCase()));
    }

    @GetMapping("/branch-stats")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get branch statistics by company type",
            description = "Retrieves branch statistics grouped by company type")
    public ResponseEntity<Map<String, Object>> getBranchStatisticsByCompanyType() {
        log.info("Fetching branch statistics by company type");
        return ResponseEntity.ok(statisticsService.getBranchStatisticsByCompanyType());
    }

    @GetMapping("/registrations")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get new company registrations",
            description = "Retrieves statistics about new company registrations")
    public ResponseEntity<Map<String, Object>> getNewCompanyRegistrations(
            @Parameter(description = "Start date (yyyy-MM-dd)", required = true, example = "2023-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (yyyy-MM-dd)", required = true, example = "2023-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Fetching new company registrations from {} to {}", startDate, endDate);
        return ResponseEntity.ok(statisticsService.getNewCompanyRegistrations(startDate, endDate));
    }

    @GetMapping("/status-changes")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get company status changes",
            description = "Retrieves statistics about company status changes (activations/deactivations)")
    public ResponseEntity<Map<String, Object>> getCompanyStatusChanges(
            @Parameter(description = "Start date (yyyy-MM-dd)", required = true, example = "2023-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (yyyy-MM-dd)", required = true, example = "2023-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        log.info("Fetching company status changes from {} to {}", startDate, endDate);
        return ResponseEntity.ok(statisticsService.getCompanyStatusChanges(startDate, endDate));
    }
}
