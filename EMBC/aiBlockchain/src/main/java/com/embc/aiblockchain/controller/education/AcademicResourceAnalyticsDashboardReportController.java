package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsDashboardReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsDashboardReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-dashboard-reports")
public class AcademicResourceAnalyticsDashboardReportController {
    @Autowired
    private AcademicResourceAnalyticsDashboardReportService academicResourceAnalyticsDashboardReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsDashboardReportDTO> createAcademicResourceAnalyticsDashboardReport(@RequestBody AcademicResourceAnalyticsDashboardReportDTO reportDTO) {
        AcademicResourceAnalyticsDashboardReportDTO createdReport = academicResourceAnalyticsDashboardReportService.createAcademicResourceAnalyticsDashboardReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsDashboardReportDTO> getAcademicResourceAnalyticsDashboardReportById(@PathVariable Long id) {
        AcademicResourceAnalyticsDashboardReportDTO report = academicResourceAnalyticsDashboardReportService.getAcademicResourceAnalyticsDashboardReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsDashboardReportDTO>> getAcademicResourceAnalyticsDashboardReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsDashboardReportDTO> reports = academicResourceAnalyticsDashboardReportService.getAcademicResourceAnalyticsDashboardReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsDashboardReportDTO> updateAcademicResourceAnalyticsDashboardReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsDashboardReportDTO reportDTO) {
        AcademicResourceAnalyticsDashboardReportDTO updatedReport = academicResourceAnalyticsDashboardReportService.updateAcademicResourceAnalyticsDashboardReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsDashboardReport(@PathVariable Long id) {
        academicResourceAnalyticsDashboardReportService.deleteAcademicResourceAnalyticsDashboardReport(id);
        return ResponseEntity.noContent().build();
    }
}
