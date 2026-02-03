package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-reports")
public class AcademicResourceUsageReportController {
    @Autowired
    private AcademicResourceUsageReportService academicResourceUsageReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageReportDTO> createAcademicResourceUsageReport(@RequestBody AcademicResourceUsageReportDTO reportDTO) {
        AcademicResourceUsageReportDTO createdReport = academicResourceUsageReportService.createAcademicResourceUsageReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageReportDTO> getAcademicResourceUsageReportById(@PathVariable Long id) {
        AcademicResourceUsageReportDTO report = academicResourceUsageReportService.getAcademicResourceUsageReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageReportDTO>> getAcademicResourceUsageReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageReportDTO> reports = academicResourceUsageReportService.getAcademicResourceUsageReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageReportDTO> updateAcademicResourceUsageReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageReportDTO reportDTO) {
        AcademicResourceUsageReportDTO updatedReport = academicResourceUsageReportService.updateAcademicResourceUsageReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageReport(@PathVariable Long id) {
        academicResourceUsageReportService.deleteAcademicResourceUsageReport(id);
        return ResponseEntity.noContent().build();
    }
}
