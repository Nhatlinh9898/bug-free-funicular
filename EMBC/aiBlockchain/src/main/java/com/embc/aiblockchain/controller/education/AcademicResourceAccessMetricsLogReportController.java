package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessMetricsLogReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-metrics-log-reports")
public class AcademicResourceAccessMetricsLogReportController {
    @Autowired
    private AcademicResourceAccessMetricsLogReportService academicResourceAccessMetricsLogReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessMetricsLogReportDTO> createAcademicResourceAccessMetricsLogReport(@RequestBody AcademicResourceAccessMetricsLogReportDTO reportDTO) {
        AcademicResourceAccessMetricsLogReportDTO createdReport = academicResourceAccessMetricsLogReportService.createAcademicResourceAccessMetricsLogReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsLogReportDTO> getAcademicResourceAccessMetricsLogReportById(@PathVariable Long id) {
        AcademicResourceAccessMetricsLogReportDTO report = academicResourceAccessMetricsLogReportService.getAcademicResourceAccessMetricsLogReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAccessMetricsLogReportDTO>> getAcademicResourceAccessMetricsLogReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAccessMetricsLogReportDTO> reports = academicResourceAccessMetricsLogReportService.getAcademicResourceAccessMetricsLogReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsLogReportDTO> updateAcademicResourceAccessMetricsLogReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessMetricsLogReportDTO reportDTO) {
        AcademicResourceAccessMetricsLogReportDTO updatedReport = academicResourceAccessMetricsLogReportService.updateAcademicResourceAccessMetricsLogReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessMetricsLogReport(@PathVariable Long id) {
        academicResourceAccessMetricsLogReportService.deleteAcademicResourceAccessMetricsLogReport(id);
        return ResponseEntity.noContent().build();
    }
}
