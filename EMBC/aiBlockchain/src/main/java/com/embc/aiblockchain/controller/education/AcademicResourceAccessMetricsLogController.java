package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessMetricsLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-metrics-logs")
public class AcademicResourceAccessMetricsLogController {
    @Autowired
    private AcademicResourceAccessMetricsLogService academicResourceAccessMetricsLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessMetricsLogDTO> createAcademicResourceAccessMetricsLog(@RequestBody AcademicResourceAccessMetricsLogDTO logDTO) {
        AcademicResourceAccessMetricsLogDTO createdLog = academicResourceAccessMetricsLogService.createAcademicResourceAccessMetricsLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsLogDTO> getAcademicResourceAccessMetricsLogById(@PathVariable Long id) {
        AcademicResourceAccessMetricsLogDTO log = academicResourceAccessMetricsLogService.getAcademicResourceAccessMetricsLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAccessMetricsLogDTO>> getAcademicResourceAccessMetricsLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAccessMetricsLogDTO> logs = academicResourceAccessMetricsLogService.getAcademicResourceAccessMetricsLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsLogDTO> updateAcademicResourceAccessMetricsLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessMetricsLogDTO logDTO) {
        AcademicResourceAccessMetricsLogDTO updatedLog = academicResourceAccessMetricsLogService.updateAcademicResourceAccessMetricsLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessMetricsLog(@PathVariable Long id) {
        academicResourceAccessMetricsLogService.deleteAcademicResourceAccessMetricsLog(id);
        return ResponseEntity.noContent().build();
    }
}
