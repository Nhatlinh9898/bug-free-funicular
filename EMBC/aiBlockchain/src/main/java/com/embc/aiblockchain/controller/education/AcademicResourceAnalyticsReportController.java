package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-reports")
public class AcademicResourceAnalyticsReportController {
    @Autowired
    private AcademicResourceAnalyticsReportService academicResourceAnalyticsReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsReportDTO> createAcademicResourceAnalyticsReport(@RequestBody AcademicResourceAnalyticsReportDTO reportDTO) {
        AcademicResourceAnalyticsReportDTO createdReport = academicResourceAnalyticsReportService.createAcademicResourceAnalyticsReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsReportDTO> getAcademicResourceAnalyticsReportById(@PathVariable Long id) {
        AcademicResourceAnalyticsReportDTO report = academicResourceAnalyticsReportService.getAcademicResourceAnalyticsReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsReportDTO>> getAcademicResourceAnalyticsReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsReportDTO> reports = academicResourceAnalyticsReportService.getAcademicResourceAnalyticsReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsReportDTO> updateAcademicResourceAnalyticsReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsReportDTO reportDTO) {
        AcademicResourceAnalyticsReportDTO updatedReport = academicResourceAnalyticsReportService.updateAcademicResourceAnalyticsReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsReport(@PathVariable Long id) {
        academicResourceAnalyticsReportService.deleteAcademicResourceAnalyticsReport(id);
        return ResponseEntity.noContent().build();
    }
}
