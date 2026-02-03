package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsDashboardReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessMetricsDashboardReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-metrics-dashboard-reports")
public class AcademicResourceAccessMetricsDashboardReportController {
    @Autowired
    private AcademicResourceAccessMetricsDashboardReportService academicResourceAccessMetricsDashboardReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessMetricsDashboardReportDTO> createAcademicResourceAccessMetricsDashboardReport(@RequestBody AcademicResourceAccessMetricsDashboardReportDTO reportDTO) {
        AcademicResourceAccessMetricsDashboardReportDTO createdReport = academicResourceAccessMetricsDashboardReportService.createAcademicResourceAccessMetricsDashboardReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsDashboardReportDTO> getAcademicResourceAccessMetricsDashboardReportById(@PathVariable Long id) {
        AcademicResourceAccessMetricsDashboardReportDTO report = academicResourceAccessMetricsDashboardReportService.getAcademicResourceAccessMetricsDashboardReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAccessMetricsDashboardReportDTO>> getAcademicResourceAccessMetricsDashboardReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAccessMetricsDashboardReportDTO> reports = academicResourceAccessMetricsDashboardReportService.getAcademicResourceAccessMetricsDashboardReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsDashboardReportDTO> updateAcademicResourceAccessMetricsDashboardReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessMetricsDashboardReportDTO reportDTO) {
        AcademicResourceAccessMetricsDashboardReportDTO updatedReport = academicResourceAccessMetricsDashboardReportService.updateAcademicResourceAccessMetricsDashboardReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessMetricsDashboardReport(@PathVariable Long id) {
        academicResourceAccessMetricsDashboardReportService.deleteAcademicResourceAccessMetricsDashboardReport(id);
        return ResponseEntity.noContent().build();
    }
}
