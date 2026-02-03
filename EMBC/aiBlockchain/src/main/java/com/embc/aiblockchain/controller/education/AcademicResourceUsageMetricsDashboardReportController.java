package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsDashboardReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageMetricsDashboardReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-metrics-dashboard-reports")
public class AcademicResourceUsageMetricsDashboardReportController {
    @Autowired
    private AcademicResourceUsageMetricsDashboardReportService academicResourceUsageMetricsDashboardReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageMetricsDashboardReportDTO> createAcademicResourceUsageMetricsDashboardReport(@RequestBody AcademicResourceUsageMetricsDashboardReportDTO reportDTO) {
        AcademicResourceUsageMetricsDashboardReportDTO createdReport = academicResourceUsageMetricsDashboardReportService.createAcademicResourceUsageMetricsDashboardReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsDashboardReportDTO> getAcademicResourceUsageMetricsDashboardReportById(@PathVariable Long id) {
        AcademicResourceUsageMetricsDashboardReportDTO report = academicResourceUsageMetricsDashboardReportService.getAcademicResourceUsageMetricsDashboardReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageMetricsDashboardReportDTO>> getAcademicResourceUsageMetricsDashboardReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageMetricsDashboardReportDTO> reports = academicResourceUsageMetricsDashboardReportService.getAcademicResourceUsageMetricsDashboardReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsDashboardReportDTO> updateAcademicResourceUsageMetricsDashboardReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageMetricsDashboardReportDTO reportDTO) {
        AcademicResourceUsageMetricsDashboardReportDTO updatedReport = academicResourceUsageMetricsDashboardReportService.updateAcademicResourceUsageMetricsDashboardReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageMetricsDashboardReport(@PathVariable Long id) {
        academicResourceUsageMetricsDashboardReportService.deleteAcademicResourceUsageMetricsDashboardReport(id);
        return ResponseEntity.noContent().build();
    }
}
