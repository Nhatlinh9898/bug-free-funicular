package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsDashboardLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessMetricsDashboardLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-metrics-dashboard-logs")
public class AcademicResourceAccessMetricsDashboardLogController {
    @Autowired
    private AcademicResourceAccessMetricsDashboardLogService academicResourceAccessMetricsDashboardLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessMetricsDashboardLogDTO> createAcademicResourceAccessMetricsDashboardLog(@RequestBody AcademicResourceAccessMetricsDashboardLogDTO logDTO) {
        AcademicResourceAccessMetricsDashboardLogDTO createdLog = academicResourceAccessMetricsDashboardLogService.createAcademicResourceAccessMetricsDashboardLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsDashboardLogDTO> getAcademicResourceAccessMetricsDashboardLogById(@PathVariable Long id) {
        AcademicResourceAccessMetricsDashboardLogDTO log = academicResourceAccessMetricsDashboardLogService.getAcademicResourceAccessMetricsDashboardLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAccessMetricsDashboardLogDTO>> getAcademicResourceAccessMetricsDashboardLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAccessMetricsDashboardLogDTO> logs = academicResourceAccessMetricsDashboardLogService.getAcademicResourceAccessMetricsDashboardLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsDashboardLogDTO> updateAcademicResourceAccessMetricsDashboardLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessMetricsDashboardLogDTO logDTO) {
        AcademicResourceAccessMetricsDashboardLogDTO updatedLog = academicResourceAccessMetricsDashboardLogService.updateAcademicResourceAccessMetricsDashboardLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessMetricsDashboardLog(@PathVariable Long id) {
        academicResourceAccessMetricsDashboardLogService.deleteAcademicResourceAccessMetricsDashboardLog(id);
        return ResponseEntity.noContent().build();
    }
}
