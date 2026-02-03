package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageMetricsLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-metrics-logs")
public class AcademicResourceUsageMetricsLogController {
    @Autowired
    private AcademicResourceUsageMetricsLogService academicResourceUsageMetricsLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageMetricsLogDTO> createAcademicResourceUsageMetricsLog(@RequestBody AcademicResourceUsageMetricsLogDTO logDTO) {
        AcademicResourceUsageMetricsLogDTO createdLog = academicResourceUsageMetricsLogService.createAcademicResourceUsageMetricsLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsLogDTO> getAcademicResourceUsageMetricsLogById(@PathVariable Long id) {
        AcademicResourceUsageMetricsLogDTO log = academicResourceUsageMetricsLogService.getAcademicResourceUsageMetricsLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageMetricsLogDTO>> getAcademicResourceUsageMetricsLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageMetricsLogDTO> logs = academicResourceUsageMetricsLogService.getAcademicResourceUsageMetricsLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageMetricsLogDTO> updateAcademicResourceUsageMetricsLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageMetricsLogDTO logDTO) {
        AcademicResourceUsageMetricsLogDTO updatedLog = academicResourceUsageMetricsLogService.updateAcademicResourceUsageMetricsLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageMetricsLog(@PathVariable Long id) {
        academicResourceUsageMetricsLogService.deleteAcademicResourceUsageMetricsLog(id);
        return ResponseEntity.noContent().build();
    }
}
