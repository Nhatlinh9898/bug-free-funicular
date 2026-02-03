package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessMetricsReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-metrics-reports")
public class AcademicResourceAccessMetricsReportController {
    @Autowired
    private AcademicResourceAccessMetricsReportService academicResourceAccessMetricsReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessMetricsReportDTO> createAcademicResourceAccessMetricsReport(@RequestBody AcademicResourceAccessMetricsReportDTO reportDTO) {
        AcademicResourceAccessMetricsReportDTO createdReport = academicResourceAccessMetricsReportService.createAcademicResourceAccessMetricsReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsReportDTO> getAcademicResourceAccessMetricsReportById(@PathVariable Long id) {
        AcademicResourceAccessMetricsReportDTO report = academicResourceAccessMetricsReportService.getAcademicResourceAccessMetricsReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAccessMetricsReportDTO>> getAcademicResourceAccessMetricsReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAccessMetricsReportDTO> reports = academicResourceAccessMetricsReportService.getAcademicResourceAccessMetricsReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsReportDTO> updateAcademicResourceAccessMetricsReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessMetricsReportDTO reportDTO) {
        AcademicResourceAccessMetricsReportDTO updatedReport = academicResourceAccessMetricsReportService.updateAcademicResourceAccessMetricsReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessMetricsReport(@PathVariable Long id) {
        academicResourceAccessMetricsReportService.deleteAcademicResourceAccessMetricsReport(id);
        return ResponseEntity.noContent().build();
    }
}
