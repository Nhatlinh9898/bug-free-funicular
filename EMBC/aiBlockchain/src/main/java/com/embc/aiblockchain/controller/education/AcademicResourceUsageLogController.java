package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceUsageLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-usage-logs")
public class AcademicResourceUsageLogController {
    @Autowired
    private AcademicResourceUsageLogService academicResourceUsageLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceUsageLogDTO> createAcademicResourceUsageLog(@RequestBody AcademicResourceUsageLogDTO logDTO) {
        AcademicResourceUsageLogDTO createdLog = academicResourceUsageLogService.createAcademicResourceUsageLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageLogDTO> getAcademicResourceUsageLogById(@PathVariable Long id) {
        AcademicResourceUsageLogDTO log = academicResourceUsageLogService.getAcademicResourceUsageLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceUsageLogDTO>> getAcademicResourceUsageLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceUsageLogDTO> logs = academicResourceUsageLogService.getAcademicResourceUsageLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceUsageLogDTO> updateAcademicResourceUsageLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceUsageLogDTO logDTO) {
        AcademicResourceUsageLogDTO updatedLog = academicResourceUsageLogService.updateAcademicResourceUsageLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceUsageLog(@PathVariable Long id) {
        academicResourceUsageLogService.deleteAcademicResourceUsageLog(id);
        return ResponseEntity.noContent().build();
    }
}
