package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.StudentScholarshipDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.StudentScholarshipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/student-scholarships")
public class StudentScholarshipController {
    @Autowired
    private StudentScholarshipService studentScholarshipService;

    @PostMapping
    public ResponseEntity<StudentScholarshipDTO> createStudentScholarship(@RequestBody StudentScholarshipDTO scholarshipDTO) {
        StudentScholarshipDTO createdScholarship = studentScholarshipService.createStudentScholarship(scholarshipDTO);
        return new ResponseEntity<>(createdScholarship, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentScholarshipDTO> getStudentScholarshipById(@PathVariable Long id) {
        StudentScholarshipDTO scholarship = studentScholarshipService.getStudentScholarshipById(id);
        return ResponseEntity.ok(scholarship);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentScholarshipDTO>> getStudentScholarshipsByStudentId(@PathVariable Long studentId) {
        List<StudentScholarshipDTO> scholarships = studentScholarshipService.getStudentScholarshipsByStudentId(studentId);
        return ResponseEntity.ok(scholarships);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentScholarshipDTO> updateStudentScholarship(
            @PathVariable Long id,
            @RequestBody StudentScholarshipDTO scholarshipDTO) {
        StudentScholarshipDTO updatedScholarship = studentScholarshipService.updateStudentScholarship(id, scholarshipDTO);
        return ResponseEntity.ok(updatedScholarship);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudentScholarship(@PathVariable Long id) {
        studentScholarshipService.deleteStudentScholarship(id);
        return ResponseEntity.noContent().build();
    }
}
