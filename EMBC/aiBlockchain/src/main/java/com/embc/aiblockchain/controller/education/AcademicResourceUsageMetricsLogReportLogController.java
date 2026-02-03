package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsLogReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageMetricsLogReportLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-metrics-log-report-logs")
public class AcademicResourceUsageMetricsLogReportLogController {
    @Autowired
    private AcademicResourceUsageMetricsLogReportLogService academicResourceUsageMetricsLogReportLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageMetricsLogReportLogDTO> createAcademicResourceUsageMetricsLogReportLog(@RequestBody AcademicResourceUsageMetricsLogReportLogDTO logDTO) {
        AcademicResourceUsageMetricsLogReportLogDTO createdLog = academicResourceUsageMetricsLogReportLogService.createAcademicResourceUsageMetricsLogReportLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsLogReportLogDTO> getAcademicResourceUsageMetricsLogReportLogById(@PathVariable Long id) {
        AcademicResourceUsageMetricsLogReportLogDTO log = academicResourceUsageMetricsLogReportLogService.getAcademicResourceUsageMetricsLogReportLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageMetricsLogReportLogDTO>> getAcademicResourceUsageMetricsLogReportLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageMetricsLogReportLogDTO> logs = academicResourceUsageMetricsLogReportLogService.getAcademicResourceUsageMetricsLogReportLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsLogReportLogDTO> updateAcademicResourceUsageMetricsLogReportLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageMetricsLogReportLogDTO logDTO) {
        AcademicResourceUsageMetricsLogReportLogDTO updatedLog = academicResourceUsageMetricsLogReportLogService.updateAcademicResourceUsageMetricsLogReportLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageMetricsLogReportLog(@PathVariable Long id) {
        academicResourceUsageMetricsLogReportLogService.deleteAcademicResourceUsageMetricsLogReportLog(id);
        return ResponseEntity.noContent().build();
    }
}
