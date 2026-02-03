package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageMetricsReportLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-metrics-report-logs")
public class AcademicResourceUsageMetricsReportLogController {
    @Autowired
    private AcademicResourceUsageMetricsReportLogService academicResourceUsageMetricsReportLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageMetricsReportLogDTO> createAcademicResourceUsageMetricsReportLog(@RequestBody AcademicResourceUsageMetricsReportLogDTO logDTO) {
        AcademicResourceUsageMetricsReportLogDTO createdLog = academicResourceUsageMetricsReportLogService.createAcademicResourceUsageMetricsReportLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsReportLogDTO> getAcademicResourceUsageMetricsReportLogById(@PathVariable Long id) {
        AcademicResourceUsageMetricsReportLogDTO log = academicResourceUsageMetricsReportLogService.getAcademicResourceUsageMetricsReportLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageMetricsReportLogDTO>> getAcademicResourceUsageMetricsReportLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageMetricsReportLogDTO> logs = academicResourceUsageMetricsReportLogService.getAcademicResourceUsageMetricsReportLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsReportLogDTO> updateAcademicResourceUsageMetricsReportLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageMetricsReportLogDTO logDTO) {
        AcademicResourceUsageMetricsReportLogDTO updatedLog = academicResourceUsageMetricsReportLogService.updateAcademicResourceUsageMetricsReportLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageMetricsReportLog(@PathVariable Long id) {
        academicResourceUsageMetricsReportLogService.deleteAcademicResourceUsageMetricsReportLog(id);
        return ResponseEntity.noContent().build();
    }
}
