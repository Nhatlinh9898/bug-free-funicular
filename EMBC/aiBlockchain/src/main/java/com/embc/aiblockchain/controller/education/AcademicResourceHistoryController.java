package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicResourceHistoryDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicResourceHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/resource-histories")
public class AcademicResourceHistoryController {
    @Autowired
    private AcademicResourceHistoryService academicResourceHistoryService;

    @PostMapping
    public ResponseEntity<AcademicResourceHistoryDTO> createAcademicResourceHistory(@RequestBody AcademicResourceHistoryDTO historyDTO) {
        AcademicResourceHistoryDTO createdHistory = academicResourceHistoryService.createAcademicResourceHistory(historyDTO);
        return new ResponseEntity<>(createdHistory, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicResourceHistoryDTO> getAcademicResourceHistoryById(@PathVariable Long id) {
        AcademicResourceHistoryDTO history = academicResourceHistoryService.getAcademicResourceHistoryById(id);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/resource/{resourceId}")
    public ResponseEntity<List<AcademicResourceHistoryDTO>> getAcademicResourceHistoriesByResourceId(@PathVariable Long resourceId) {
        List<AcademicResourceHistoryDTO> histories = academicResourceHistoryService.getAcademicResourceHistoriesByResourceId(resourceId);
        return ResponseEntity.ok(histories);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicResourceHistoryDTO> updateAcademicResourceHistory(
            @PathVariable Long id,
            @RequestBody AcademicResourceHistoryDTO historyDTO) {
        AcademicResourceHistoryDTO updatedHistory = academicResourceHistoryService.updateAcademicResourceHistory(id, historyDTO);
        return ResponseEntity.ok(updatedHistory);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicResourceHistory(@PathVariable Long id) {
        academicResourceHistoryService.deleteAcademicResourceHistory(id);
        return ResponseEntity.noContent().build();
    }
}
