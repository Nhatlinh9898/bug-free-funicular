package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsMetricsLogReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-metrics-log-reports")
public class AcademicResourceAnalyticsMetricsLogReportController {
    @Autowired
    private AcademicResourceAnalyticsMetricsLogReportService academicResourceAnalyticsMetricsLogReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsMetricsLogReportDTO> createAcademicResourceAnalyticsMetricsLogReport(@RequestBody AcademicResourceAnalyticsMetricsLogReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsLogReportDTO createdReport = academicResourceAnalyticsMetricsLogReportService.createAcademicResourceAnalyticsMetricsLogReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsLogReportDTO> getAcademicResourceAnalyticsMetricsLogReportById(@PathVariable Long id) {
        AcademicResourceAnalyticsMetricsLogReportDTO report = academicResourceAnalyticsMetricsLogReportService.getAcademicResourceAnalyticsMetricsLogReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsMetricsLogReportDTO>> getAcademicResourceAnalyticsMetricsLogReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsMetricsLogReportDTO> reports = academicResourceAnalyticsMetricsLogReportService.getAcademicResourceAnalyticsMetricsLogReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsLogReportDTO> updateAcademicResourceAnalyticsMetricsLogReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsMetricsLogReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsLogReportDTO updatedReport = academicResourceAnalyticsMetricsLogReportService.updateAcademicResourceAnalyticsMetricsLogReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsMetricsLogReport(@PathVariable Long id) {
        academicResourceAnalyticsMetricsLogReportService.deleteAcademicResourceAnalyticsMetricsLogReport(id);
        return ResponseEntity.noContent().build();
    }
}
