package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessMetricsReportLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-metrics-report-logs")
public class AcademicResourceAccessMetricsReportLogController {
    @Autowired
    private AcademicResourceAccessMetricsReportLogService academicResourceAccessMetricsReportLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessMetricsReportLogDTO> createAcademicResourceAccessMetricsReportLog(@RequestBody AcademicResourceAccessMetricsReportLogDTO logDTO) {
        AcademicResourceAccessMetricsReportLogDTO createdLog = academicResourceAccessMetricsReportLogService.createAcademicResourceAccessMetricsReportLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsReportLogDTO> getAcademicResourceAccessMetricsReportLogById(@PathVariable Long id) {
        AcademicResourceAccessMetricsReportLogDTO log = academicResourceAccessMetricsReportLogService.getAcademicResourceAccessMetricsReportLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAccessMetricsReportLogDTO>> getAcademicResourceAccessMetricsReportLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAccessMetricsReportLogDTO> logs = academicResourceAccessMetricsReportLogService.getAcademicResourceAccessMetricsReportLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsReportLogDTO> updateAcademicResourceAccessMetricsReportLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessMetricsReportLogDTO logDTO) {
        AcademicResourceAccessMetricsReportLogDTO updatedLog = academicResourceAccessMetricsReportLogService.updateAcademicResourceAccessMetricsReportLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessMetricsReportLog(@PathVariable Long id) {
        academicResourceAccessMetricsReportLogService.deleteAcademicResourceAccessMetricsReportLog(id);
        return ResponseEntity.noContent().build();
    }
}
