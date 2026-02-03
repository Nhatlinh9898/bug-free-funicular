package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessLogReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-log-reports")
public class AcademicResourceAccessLogReportController {
    @Autowired
    private AcademicResourceAccessLogReportService academicResourceAccessLogReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessLogReportDTO> createAcademicResourceAccessLogReport(@RequestBody AcademicResourceAccessLogReportDTO reportDTO) {
        AcademicResourceAccessLogReportDTO createdReport = academicResourceAccessLogReportService.createAcademicResourceAccessLogReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessLogReportDTO> getAcademicResourceAccessLogReportById(@PathVariable Long id) {
        AcademicResourceAccessLogReportDTO report = academicResourceAccessLogReportService.getAcademicResourceAccessLogReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAccessLogReportDTO>> getAcademicResourceAccessLogReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAccessLogReportDTO> reports = academicResourceAccessLogReportService.getAcademicResourceAccessLogReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessLogReportDTO> updateAcademicResourceAccessLogReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessLogReportDTO reportDTO) {
        AcademicResourceAccessLogReportDTO updatedReport = academicResourceAccessLogReportService.updateAcademicResourceAccessLogReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessLogReport(@PathVariable Long id) {
        academicResourceAccessLogReportService.deleteAcademicResourceAccessLogReport(id);
        return ResponseEntity.noContent().build();
    }
}
