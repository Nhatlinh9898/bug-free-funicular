package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsDashboardLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsMetricsDashboardLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-metrics-dashboard-logs")
public class AcademicResourceAnalyticsMetricsDashboardLogController {
    @Autowired
    private AcademicResourceAnalyticsMetricsDashboardLogService academicResourceAnalyticsMetricsDashboardLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsMetricsDashboardLogDTO> createAcademicResourceAnalyticsMetricsDashboardLog(@RequestBody AcademicResourceAnalyticsMetricsDashboardLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsDashboardLogDTO createdLog = academicResourceAnalyticsMetricsDashboardLogService.createAcademicResourceAnalyticsMetricsDashboardLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsDashboardLogDTO> getAcademicResourceAnalyticsMetricsDashboardLogById(@PathVariable Long id) {
        AcademicResourceAnalyticsMetricsDashboardLogDTO log = academicResourceAnalyticsMetricsDashboardLogService.getAcademicResourceAnalyticsMetricsDashboardLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsMetricsDashboardLogDTO>> getAcademicResourceAnalyticsMetricsDashboardLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsMetricsDashboardLogDTO> logs = academicResourceAnalyticsMetricsDashboardLogService.getAcademicResourceAnalyticsMetricsDashboardLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsMetricsDashboardLogDTO> updateAcademicResourceAnalyticsMetricsDashboardLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsMetricsDashboardLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsDashboardLogDTO updatedLog = academicResourceAnalyticsMetricsDashboardLogService.updateAcademicResourceAnalyticsMetricsDashboardLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsMetricsDashboardLog(@PathVariable Long id) {
        academicResourceAnalyticsMetricsDashboardLogService.deleteAcademicResourceAnalyticsMetricsDashboardLog(id);
        return ResponseEntity.noContent().build();
    }
}
