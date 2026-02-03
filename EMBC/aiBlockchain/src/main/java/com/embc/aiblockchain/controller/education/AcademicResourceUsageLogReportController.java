package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageLogReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-log-reports")
public class AcademicResourceUsageLogReportController {
    @Autowired
    private AcademicResourceUsageLogReportService academicResourceUsageLogReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageLogReportDTO> createAcademicResourceUsageLogReport(@RequestBody AcademicResourceUsageLogReportDTO reportDTO) {
        AcademicResourceUsageLogReportDTO createdReport = academicResourceUsageLogReportService.createAcademicResourceUsageLogReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageLogReportDTO> getAcademicResourceUsageLogReportById(@PathVariable Long id) {
        AcademicResourceUsageLogReportDTO report = academicResourceUsageLogReportService.getAcademicResourceUsageLogReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageLogReportDTO>> getAcademicResourceUsageLogReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageLogReportDTO> reports = academicResourceUsageLogReportService.getAcademicResourceUsageLogReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageLogReportDTO> updateAcademicResourceUsageLogReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageLogReportDTO reportDTO) {
        AcademicResourceUsageLogReportDTO updatedReport = academicResourceUsageLogReportService.updateAcademicResourceUsageLogReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageLogReport(@PathVariable Long id) {
        academicResourceUsageLogReportService.deleteAcademicResourceUsageLogReport(id);
        return ResponseEntity.noContent().build();
    }
}
