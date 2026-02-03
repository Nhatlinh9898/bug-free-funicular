package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessHistoryDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceAccessHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-access-histories")
public class AcademicResourceAccessHistoryController {
    @Autowired
    private AcademicResourceAccessHistoryService academicResourceAccessHistoryService;

    @PostMapping
    public ResponseEntity<AcademicResourceAccessHistoryDTO> createAcademicResourceAccessHistory(@RequestBody AcademicResourceAccessHistoryDTO historyDTO) {
        AcademicResourceAccessHistoryDTO createdHistory = academicResourceAccessHistoryService.createAcademicResourceAccessHistory(historyDTO);
        return new ResponseEntity<>(createdHistory, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessHistoryDTO> getAcademicResourceAccessHistoryById(@PathVariable Long id) {
        AcademicResourceAccessHistoryDTO history = academicResourceAccessHistoryService.getAcademicResourceAccessHistoryById(id);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicResourceAccessHistoryDTO>> getAcademicResourceAccessHistoriesByStudentId(@PathVariable Long studentId) {
        List<AcademicResourceAccessHistoryDTO> histories = academicResourceAccessHistoryService.getAcademicResourceAccessHistoriesByStudentId(studentId);
        return ResponseEntity.ok(histories);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceAccessHistoryDTO> updateAcademicResourceAccessHistory(
            @PathVariable Long id,
            @RequestBody AcademicResourceAccessHistoryDTO historyDTO) {
        AcademicResourceAccessHistoryDTO updatedHistory = academicResourceAccessHistoryService.updateAcademicResourceAccessHistory(id, historyDTO);
        return ResponseEntity.ok(updatedHistory);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceAccessHistory(@PathVariable Long id) {
        academicResourceAccessHistoryService.deleteAcademicResourceAccessHistory(id);
        return ResponseEntity.noContent().build();
    }
}
