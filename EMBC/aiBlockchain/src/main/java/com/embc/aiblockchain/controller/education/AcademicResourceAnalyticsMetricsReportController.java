package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsMetricsReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-metrics-reports")
public class AcademicResourceAnalyticsMetricsReportController {
    @Autowired
    private AcademicResourceAnalyticsMetricsReportService academicResourceAnalyticsMetricsReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsMetricsReportDTO> createAcademicResourceAnalyticsMetricsReport(@RequestBody AcademicResourceAnalyticsMetricsReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsReportDTO createdReport = academicResourceAnalyticsMetricsReportService.createAcademicResourceAnalyticsMetricsReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsReportDTO> getAcademicResourceAnalyticsMetricsReportById(@PathVariable Long id) {
        AcademicResourceAnalyticsMetricsReportDTO report = academicResourceAnalyticsMetricsReportService.getAcademicResourceAnalyticsMetricsReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsMetricsReportDTO>> getAcademicResourceAnalyticsMetricsReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsMetricsReportDTO> reports = academicResourceAnalyticsMetricsReportService.getAcademicResourceAnalyticsMetricsReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsReportDTO> updateAcademicResourceAnalyticsMetricsReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsMetricsReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsReportDTO updatedReport = academicResourceAnalyticsMetricsReportService.updateAcademicResourceAnalyticsMetricsReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsMetricsReport(@PathVariable Long id) {
        academicResourceAnalyticsMetricsReportService.deleteAcademicResourceAnalyticsMetricsReport(id);
        return ResponseEntity.noContent().build();
    }
}
