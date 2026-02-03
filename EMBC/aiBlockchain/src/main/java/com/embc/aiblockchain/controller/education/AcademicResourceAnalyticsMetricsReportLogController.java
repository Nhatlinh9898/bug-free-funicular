package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsMetricsReportLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-metrics-report-logs")
public class AcademicResourceAnalyticsMetricsReportLogController {
    @Autowired
    private AcademicResourceAnalyticsMetricsReportLogService academicResourceAnalyticsMetricsReportLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsMetricsReportLogDTO> createAcademicResourceAnalyticsMetricsReportLog(@RequestBody AcademicResourceAnalyticsMetricsReportLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsReportLogDTO createdLog = academicResourceAnalyticsMetricsReportLogService.createAcademicResourceAnalyticsMetricsReportLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsReportLogDTO> getAcademicResourceAnalyticsMetricsReportLogById(@PathVariable Long id) {
        AcademicResourceAnalyticsMetricsReportLogDTO log = academicResourceAnalyticsMetricsReportLogService.getAcademicResourceAnalyticsMetricsReportLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsMetricsReportLogDTO>> getAcademicResourceAnalyticsMetricsReportLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsMetricsReportLogDTO> logs = academicResourceAnalyticsMetricsReportLogService.getAcademicResourceAnalyticsMetricsReportLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsReportLogDTO> updateAcademicResourceAnalyticsMetricsReportLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsMetricsReportLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsReportLogDTO updatedLog = academicResourceAnalyticsMetricsReportLogService.updateAcademicResourceAnalyticsMetricsReportLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsMetricsReportLog(@PathVariable Long id) {
        academicResourceAnalyticsMetricsReportLogService.deleteAcademicResourceAnalyticsMetricsReportLog(id);
        return ResponseEntity.noContent().build();
    }
}
