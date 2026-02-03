package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsLogReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsMetricsLogReportLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-metrics-log-report-logs")
public class AcademicResourceAnalyticsMetricsLogReportLogController {
    @Autowired
    private AcademicResourceAnalyticsMetricsLogReportLogService academicResourceAnalyticsMetricsLogReportLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsMetricsLogReportLogDTO> createAcademicResourceAnalyticsMetricsLogReportLog(@RequestBody AcademicResourceAnalyticsMetricsLogReportLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsLogReportLogDTO createdLog = academicResourceAnalyticsMetricsLogReportLogService.createAcademicResourceAnalyticsMetricsLogReportLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsLogReportLogDTO> getAcademicResourceAnalyticsMetricsLogReportLogById(@PathVariable Long id) {
        AcademicResourceAnalyticsMetricsLogReportLogDTO log = academicResourceAnalyticsMetricsLogReportLogService.getAcademicResourceAnalyticsMetricsLogReportLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsMetricsLogReportLogDTO>> getAcademicResourceAnalyticsMetricsLogReportLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsMetricsLogReportLogDTO> logs = academicResourceAnalyticsMetricsLogReportLogService.getAcademicResourceAnalyticsMetricsLogReportLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsLogReportLogDTO> updateAcademicResourceAnalyticsMetricsLogReportLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsMetricsLogReportLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsLogReportLogDTO updatedLog = academicResourceAnalyticsMetricsLogReportLogService.updateAcademicResourceAnalyticsMetricsLogReportLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsMetricsLogReportLog(@PathVariable Long id) {
        academicResourceAnalyticsMetricsLogReportLogService.deleteAcademicResourceAnalyticsMetricsLogReportLog(id);
        return ResponseEntity.noContent().build();
    }
}
