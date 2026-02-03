package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageMetricsReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-metrics-reports")
public class AcademicResourceUsageMetricsReportController {
    @Autowired
    private AcademicResourceUsageMetricsReportService academicResourceUsageMetricsReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageMetricsReportDTO> createAcademicResourceUsageMetricsReport(@RequestBody AcademicResourceUsageMetricsReportDTO reportDTO) {
        AcademicResourceUsageMetricsReportDTO createdReport = academicResourceUsageMetricsReportService.createAcademicResourceUsageMetricsReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsReportDTO> getAcademicResourceUsageMetricsReportById(@PathVariable Long id) {
        AcademicResourceUsageMetricsReportDTO report = academicResourceUsageMetricsReportService.getAcademicResourceUsageMetricsReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageMetricsReportDTO>> getAcademicResourceUsageMetricsReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageMetricsReportDTO> reports = academicResourceUsageMetricsReportService.getAcademicResourceUsageMetricsReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsReportDTO> updateAcademicResourceUsageMetricsReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageMetricsReportDTO reportDTO) {
        AcademicResourceUsageMetricsReportDTO updatedReport = academicResourceUsageMetricsReportService.updateAcademicResourceUsageMetricsReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageMetricsReport(@PathVariable Long id) {
        academicResourceUsageMetricsReportService.deleteAcademicResourceUsageMetricsReport(id);
        return ResponseEntity.noContent().build();
    }
}
