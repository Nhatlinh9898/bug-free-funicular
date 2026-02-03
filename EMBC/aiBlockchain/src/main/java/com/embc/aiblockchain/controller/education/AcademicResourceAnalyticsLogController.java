package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAnalyticsLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-analytics-logs")
public class AcademicResourceAnalyticsLogController {
    @Autowired
    private AcademicResourceAnalyticsLogService academicResourceAnalyticsLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceAnalyticsLogDTO> createAcademicResourceAnalyticsLog(@RequestBody AcademicResourceAnalyticsLogDTO logDTO) {
        AcademicResourceAnalyticsLogDTO createdLog = academicResourceAnalyticsLogService.createAcademicResourceAnalyticsLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsLogDTO> getAcademicResourceAnalyticsLogById(@PathVariable Long id) {
        AcademicResourceAnalyticsLogDTO log = academicResourceAnalyticsLogService.getAcademicResourceAnalyticsLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAnalyticsLogDTO>> getAcademicResourceAnalyticsLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAnalyticsLogDTO> logs = academicResourceAnalyticsLogService.getAcademicResourceAnalyticsLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAnalyticsLogDTO> updateAcademicResourceAnalyticsLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceAnalyticsLogDTO logDTO) {
        AcademicResourceAnalyticsLogDTO updatedLog = academicResourceAnalyticsLogService.updateAcademicResourceAnalyticsLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAnalyticsLog(@PathVariable Long id) {
        academicResourceAnalyticsLogService.deleteAcademicResourceAnalyticsLog(id);
        return ResponseEntity.noContent().build();
    }
}
