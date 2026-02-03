package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-logs")
public class AcademicResourceAccessLogController {
    @Autowired
    private AcademicResourceAccessLogService academicResourceAccessLogService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessLogDTO> createAcademicResourceAccessLog(@RequestBody AcademicResourceAccessLogDTO logDTO) {
        AcademicResourceAccessLogDTO createdLog = academicResourceAccessLogService.createAcademicResourceAccessLog(logDTO);
        return new ResponseEntity<>(createdLog, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessLogDTO> getAcademicResourceAccessLogById(@PathVariable Long id) {
        AcademicResourceAccessLogDTO log = academicResourceAccessLogService.getAcademicResourceAccessLogById(id);
        return ResponseEntity.ok(log);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicResourceAccessLogDTO>> getAcademicResourceAccessLogsByStudentId(@PathVariable Long studentId) {
        List<AcademicResourceAccessLogDTO> logs = academicResourceAccessLogService.getAcademicResourceAccessLogsByStudentId(studentId);
        return ResponseEntity.ok(logs);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessLogDTO> updateAcademicResourceAccessLog(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessLogDTO logDTO) {
        AcademicResourceAccessLogDTO updatedLog = academicResourceAccessLogService.updateAcademicResourceAccessLog(id, logDTO);
        return ResponseEntity.ok(updatedLog);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessLog(@PathVariable Long id) {
        academicResourceAccessLogService.deleteAcademicResourceAccessLog(id);
        return ResponseEntity.noContent().build();
    }
}
