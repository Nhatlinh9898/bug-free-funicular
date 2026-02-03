package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsLogReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-log-reports")
public class AcademicResourceAnalyticsLogReportController {
    @Autowired
    private AcademicResourceAnalyticsLogReportService academicResourceAnalyticsLogReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsLogReportDTO> createAcademicResourceAnalyticsLogReport(@RequestBody AcademicResourceAnalyticsLogReportDTO reportDTO) {
        AcademicResourceAnalyticsLogReportDTO createdReport = academicResourceAnalyticsLogReportService.createAcademicResourceAnalyticsLogReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsLogReportDTO> getAcademicResourceAnalyticsLogReportById(@PathVariable Long id) {
        AcademicResourceAnalyticsLogReportDTO report = academicResourceAnalyticsLogReportService.getAcademicResourceAnalyticsLogReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsLogReportDTO>> getAcademicResourceAnalyticsLogReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsLogReportDTO> reports = academicResourceAnalyticsLogReportService.getAcademicResourceAnalyticsLogReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsLogReportDTO> updateAcademicResourceAnalyticsLogReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsLogReportDTO reportDTO) {
        AcademicResourceAnalyticsLogReportDTO updatedReport = academicResourceAnalyticsLogReportService.updateAcademicResourceAnalyticsLogReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsLogReport(@PathVariable Long id) {
        academicResourceAnalyticsLogReportService.deleteAcademicResourceAnalyticsLogReport(id);
        return ResponseEntity.noContent().build();
    }
}
