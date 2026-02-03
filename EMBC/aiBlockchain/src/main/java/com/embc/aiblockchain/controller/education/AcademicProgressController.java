package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicProgressDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/academic-progresses")
public class AcademicProgressController {
    @Autowired
    private AcademicProgressService academicProgressService;

    @PostMapping
    public ResponseEntity<AcademicProgressDTO> createAcademicProgress(@RequestBody AcademicProgressDTO progressDTO) {
        AcademicProgressDTO createdProgress = academicProgressService.createAcademicProgress(progressDTO);
        return new ResponseEntity<>(createdProgress, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicProgressDTO> getAcademicProgressById(@PathVariable Long id) {
        AcademicProgressDTO progress = academicProgressService.getAcademicProgressById(id);
        return ResponseEntity.ok(progress);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicProgressDTO>> getAcademicProgressesByStudentId(@PathVariable Long studentId) {
        List<AcademicProgressDTO> progresses = academicProgressService.getAcademicProgressesByStudentId(studentId);
        return ResponseEntity.ok(progresses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicProgressDTO> updateAcademicProgress(
            @PathVariable Long id,
            @RequestBody AcademicProgressDTO progressDTO) {
        AcademicProgressDTO updatedProgress = academicProgressService.updateAcademicProgress(id, progressDTO);
        return ResponseEntity.ok(updatedProgress);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicProgress(@PathVariable Long id) {
        academicProgressService.deleteAcademicProgress(id);
        return ResponseEntity.noContent().build();
    }
}
