package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageMetricsLogReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-metrics-log-reports")
public class AcademicResourceUsageMetricsLogReportController {
    @Autowired
    private AcademicResourceUsageMetricsLogReportService academicResourceUsageMetricsLogReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageMetricsLogReportDTO> createAcademicResourceUsageMetricsLogReport(@RequestBody AcademicResourceUsageMetricsLogReportDTO reportDTO) {
        AcademicResourceUsageMetricsLogReportDTO createdReport = academicResourceUsageMetricsLogReportService.createAcademicResourceUsageMetricsLogReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsLogReportDTO> getAcademicResourceUsageMetricsLogReportById(@PathVariable Long id) {
        AcademicResourceUsageMetricsLogReportDTO report = academicResourceUsageMetricsLogReportService.getAcademicResourceUsageMetricsLogReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageMetricsLogReportDTO>> getAcademicResourceUsageMetricsLogReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageMetricsLogReportDTO> reports = academicResourceUsageMetricsLogReportService.getAcademicResourceUsageMetricsLogReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsLogReportDTO> updateAcademicResourceUsageMetricsLogReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageMetricsLogReportDTO reportDTO) {
        AcademicResourceUsageMetricsLogReportDTO updatedReport = academicResourceUsageMetricsLogReportService.updateAcademicResourceUsageMetricsLogReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageMetricsLogReport(@PathVariable Long id) {
        academicResourceUsageMetricsLogReportService.deleteAcademicResourceUsageMetricsLogReport(id);
        return ResponseEntity.noContent().build();
    }
}
