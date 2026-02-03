package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsDashboardLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageMetricsDashboardLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-metrics-dashboard-logs")
public class AcademicResourceUsageMetricsDashboardLogController {
    @Autowired
    private AcademicResourceUsageMetricsDashboardLogService academicResourceUsageMetricsDashboardLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageMetricsDashboardLogDTO> createAcademicResourceUsageMetricsDashboardLog(@RequestBody AcademicResourceUsageMetricsDashboardLogDTO logDTO) {
        AcademicResourceUsageMetricsDashboardLogDTO createdLog = academicResourceUsageMetricsDashboardLogService.createAcademicResourceUsageMetricsDashboardLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsDashboardLogDTO> getAcademicResourceUsageMetricsDashboardLogById(@PathVariable Long id) {
        AcademicResourceUsageMetricsDashboardLogDTO log = academicResourceUsageMetricsDashboardLogService.getAcademicResourceUsageMetricsDashboardLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageMetricsDashboardLogDTO>> getAcademicResourceUsageMetricsDashboardLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageMetricsDashboardLogDTO> logs = academicResourceUsageMetricsDashboardLogService.getAcademicResourceUsageMetricsDashboardLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsDashboardLogDTO> updateAcademicResourceUsageMetricsDashboardLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageMetricsDashboardLogDTO logDTO) {
        AcademicResourceUsageMetricsDashboardLogDTO updatedLog = academicResourceUsageMetricsDashboardLogService.updateAcademicResourceUsageMetricsDashboardLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageMetricsDashboardLog(@PathVariable Long id) {
        academicResourceUsageMetricsDashboardLogService.deleteAcademicResourceUsageMetricsDashboardLog(id);
        return ResponseEntity.noContent().build();
    }
}
