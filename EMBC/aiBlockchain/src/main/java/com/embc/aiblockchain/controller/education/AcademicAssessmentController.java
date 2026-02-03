package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicAssessmentDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicAssessmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/academic-assessments")
public class AcademicAssessmentController {
    @Autowired
    private AcademicAssessmentService academicAssessmentService;

    @PostMapping
    public ResponseEntity<AcademicAssessmentDTO> createAcademicAssessment(@RequestBody AcademicAssessmentDTO assessmentDTO) {
        AcademicAssessmentDTO createdAssessment = academicAssessmentService.createAcademicAssessment(assessmentDTO);
        return new ResponseEntity<>(createdAssessment, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicAssessmentDTO> getAcademicAssessmentById(@PathVariable Long id) {
        AcademicAssessmentDTO assessment = academicAssessmentService.getAcademicAssessmentById(id);
        return ResponseEntity.ok(assessment);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicAssessmentDTO>> getAcademicAssessmentsByStudentId(@PathVariable Long studentId) {
        List<AcademicAssessmentDTO> assessments = academicAssessmentService.getAcademicAssessmentsByStudentId(studentId);
        return ResponseEntity.ok(assessments);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicAssessmentDTO> updateAcademicAssessment(
            @PathVariable Long id,
            @RequestBody AcademicAssessmentDTO assessmentDTO) {
        AcademicAssessmentDTO updatedAssessment = academicAssessmentService.updateAcademicAssessment(id, assessmentDTO);
        return ResponseEntity.ok(updatedAssessment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicAssessment(@PathVariable Long id) {
        academicAssessmentService.deleteAcademicAssessment(id);
        return ResponseEntity.noContent().build();
    }
}
