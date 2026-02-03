package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsDashboardReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsMetricsDashboardReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-metrics-dashboard-reports")
public class AcademicResourceAnalyticsMetricsDashboardReportController {
    @Autowired
    private AcademicResourceAnalyticsMetricsDashboardReportService academicResourceAnalyticsMetricsDashboardReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsMetricsDashboardReportDTO> createAcademicResourceAnalyticsMetricsDashboardReport(@RequestBody AcademicResourceAnalyticsMetricsDashboardReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsDashboardReportDTO createdReport = academicResourceAnalyticsMetricsDashboardReportService.createAcademicResourceAnalyticsMetricsDashboardReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsDashboardReportDTO> getAcademicResourceAnalyticsMetricsDashboardReportById(@PathVariable Long id) {
        AcademicResourceAnalyticsMetricsDashboardReportDTO report = academicResourceAnalyticsMetricsDashboardReportService.getAcademicResourceAnalyticsMetricsDashboardReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsMetricsDashboardReportDTO>> getAcademicResourceAnalyticsMetricsDashboardReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsMetricsDashboardReportDTO> reports = academicResourceAnalyticsMetricsDashboardReportService.getAcademicResourceAnalyticsMetricsDashboardReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsDashboardReportDTO> updateAcademicResourceAnalyticsMetricsDashboardReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsMetricsDashboardReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsDashboardReportDTO updatedReport = academicResourceAnalyticsMetricsDashboardReportService.updateAcademicResourceAnalyticsMetricsDashboardReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsMetricsDashboardReport(@PathVariable Long id) {
        academicResourceAnalyticsMetricsDashboardReportService.deleteAcademicResourceAnalyticsMetricsDashboardReport(id);
        return ResponseEntity.noContent().build();
    }
}
