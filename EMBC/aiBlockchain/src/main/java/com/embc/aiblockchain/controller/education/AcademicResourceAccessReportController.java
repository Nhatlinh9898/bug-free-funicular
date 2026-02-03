package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-reports")
public class AcademicResourceAccessReportController {
    @Autowired
    private AcademicResourceAccessReportService academicResourceAccessReportService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessReportDTO> createAcademicResourceAccessReport(@RequestBody AcademicResourceAccessReportDTO reportDTO) {
        AcademicResourceAccessReportDTO createdReport = academicResourceAccessReportService.createAcademicResourceAccessReport(reportDTO);
        return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessReportDTO> getAcademicResourceAccessReportById(@PathVariable Long id) {
        AcademicResourceAccessReportDTO report = academicResourceAccessReportService.getAcademicResourceAccessReportById(id);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAccessReportDTO>> getAcademicResourceAccessReportsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAccessReportDTO> reports = academicResourceAccessReportService.getAcademicResourceAccessReportsByResourceType(resourceType);
        return ResponseEntity.ok(reports);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessReportDTO> updateAcademicResourceAccessReport(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessReportDTO reportDTO) {
        AcademicResourceAccessReportDTO updatedReport = academicResourceAccessReportService.updateAcademicResourceAccessReport(id, reportDTO);
        return ResponseEntity.ok(updatedReport);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessReport(@PathVariable Long id) {
        academicResourceAccessReportService.deleteAcademicResourceAccessReport(id);
        return ResponseEntity.noContent().build();
    }
}
