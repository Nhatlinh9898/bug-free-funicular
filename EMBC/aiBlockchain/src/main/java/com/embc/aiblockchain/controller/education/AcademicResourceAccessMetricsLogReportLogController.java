package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsLogReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessMetricsLogReportLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-metrics-log-report-logs")
public class AcademicResourceAccessMetricsLogReportLogController {
    @Autowired
    private AcademicResourceAccessMetricsLogReportLogService academicResourceAccessMetricsLogReportLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessMetricsLogReportLogDTO> createAcademicResourceAccessMetricsLogReportLog(@RequestBody AcademicResourceAccessMetricsLogReportLogDTO logDTO) {
        AcademicResourceAccessMetricsLogReportLogDTO createdLog = academicResourceAccessMetricsLogReportLogService.createAcademicResourceAccessMetricsLogReportLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsLogReportLogDTO> getAcademicResourceAccessMetricsLogReportLogById(@PathVariable Long id) {
        AcademicResourceAccessMetricsLogReportLogDTO log = academicResourceAccessMetricsLogReportLogService.getAcademicResourceAccessMetricsLogReportLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/type/{resourceType}")
    public ResponseEntity<List<AcademicResourceAccessMetricsLogReportLogDTO>> getAcademicResourceAccessMetricsLogReportLogsByResourceType(@PathVariable String resourceType) {
        List<AcademicResourceAccessMetricsLogReportLogDTO> logs = academicResourceAccessMetricsLogReportLogService.getAcademicResourceAccessMetricsLogReportLogsByResourceType(resourceType);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessMetricsLogReportLogDTO> updateAcademicResourceAccessMetricsLogReportLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessMetricsLogReportLogDTO logDTO) {
        AcademicResourceAccessMetricsLogReportLogDTO updatedLog = academicResourceAccessMetricsLogReportLogService.updateAcademicResourceAccessMetricsLogReportLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessMetricsLogReportLog(@PathVariable Long id) {
        academicResourceAccessMetricsLogReportLogService.deleteAcademicResourceAccessMetricsLogReportLog(id);
        return ResponseEntity.noContent().build();
    }
}
