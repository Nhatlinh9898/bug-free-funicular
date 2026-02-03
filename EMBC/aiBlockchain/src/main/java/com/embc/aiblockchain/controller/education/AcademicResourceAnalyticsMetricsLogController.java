package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsMetricsLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-metrics-logs")
public class AcademicResourceAnalyticsMetricsLogController {
    @Autowired
    private AcademicResourceAnalyticsMetricsLogService academicResourceAnalyticsMetricsLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsMetricsLogDTO> createAcademicResourceAnalyticsMetricsLog(@RequestBody AcademicResourceAnalyticsMetricsLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsLogDTO createdLog = academicResourceAnalyticsMetricsLogService.createAcademicResourceAnalyticsMetricsLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsLogDTO> getAcademicResourceAnalyticsMetricsLogById(@PathVariable Long id) {
        AcademicResourceAnalyticsMetricsLogDTO log = academicResourceAnalyticsMetricsLogService.getAcademicResourceAnalyticsMetricsLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsMetricsLogDTO>> getAcademicResourceAnalyticsMetricsLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsMetricsLogDTO> logs = academicResourceAnalyticsMetricsLogService.getAcademicResourceAnalyticsMetricsLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsLogDTO> updateAcademicResourceAnalyticsMetricsLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsMetricsLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsLogDTO updatedLog = academicResourceAnalyticsMetricsLogService.updateAcademicResourceAnalyticsMetricsLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsMetricsLog(@PathVariable Long id) {
        academicResourceAnalyticsMetricsLogService.deleteAcademicResourceAnalyticsMetricsLog(id);
        return ResponseEntity.noContent().build();
    }
}
