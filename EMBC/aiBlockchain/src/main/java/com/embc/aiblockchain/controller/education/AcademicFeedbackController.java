package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.AcademicFeedbackDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.AcademicFeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/academic-feedbacks")
public class AcademicFeedbackController {
    @Autowired
    private AcademicFeedbackService academicFeedbackService;

    @PostMapping
    public ResponseEntity<AcademicFeedbackDTO> createAcademicFeedback(@RequestBody AcademicFeedbackDTO feedbackDTO) {
        AcademicFeedbackDTO createdFeedback = academicFeedbackService.createAcademicFeedback(feedbackDTO);
        return new ResponseEntity<>(createdFeedback, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicFeedbackDTO> getAcademicFeedbackById(@PathVariable Long id) {
        AcademicFeedbackDTO feedback = academicFeedbackService.getAcademicFeedbackById(id);
        return ResponseEntity.ok(feedback);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AcademicFeedbackDTO>> getAcademicFeedbacksByStudentId(@PathVariable Long studentId) {
        List<AcademicFeedbackDTO> feedbacks = academicFeedbackService.getAcademicFeedbacksByStudentId(studentId);
        return ResponseEntity.ok(feedbacks);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicFeedbackDTO> updateAcademicFeedback(
            @PathVariable Long id,
            @RequestBody AcademicFeedbackDTO feedbackDTO) {
        AcademicFeedbackDTO updatedFeedback = academicFeedbackService.updateAcademicFeedback(id, feedbackDTO);
        return ResponseEntity.ok(updatedFeedback);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAcademicFeedback(@PathVariable Long id) {
        academicFeedbackService.deleteAcademicFeedback(id);
        return ResponseEntity.noContent().build();
    }
}
