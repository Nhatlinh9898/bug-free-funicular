package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.StudentDevelopmentDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.StudentDevelopmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/student-developments")
public class StudentDevelopmentController {
    @Autowired
    private StudentDevelopmentService studentDevelopmentService;

    @PostMapping
    public ResponseEntity<StudentDevelopmentDTO> createStudentDevelopment(@RequestBody StudentDevelopmentDTO developmentDTO) {
        StudentDevelopmentDTO createdDevelopment = studentDevelopmentService.createStudentDevelopment(developmentDTO);
        return new ResponseEntity<>(createdDevelopment, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDevelopmentDTO> getStudentDevelopmentById(@PathVariable Long id) {
        StudentDevelopmentDTO development = studentDevelopmentService.getStudentDevelopmentById(id);
        return ResponseEntity.ok(development);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentDevelopmentDTO>> getStudentDevelopmentsByStudentId(@PathVariable Long studentId) {
        List<StudentDevelopmentDTO> developments = studentDevelopmentService.getStudentDevelopmentsByStudentId(studentId);
        return ResponseEntity.ok(developments);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentDevelopmentDTO> updateStudentDevelopment(
            @PathVariable Long id,
            @RequestBody StudentDevelopmentDTO developmentDTO) {
        StudentDevelopmentDTO updatedDevelopment = studentDevelopmentService.updateStudentDevelopment(id, developmentDTO);
        return ResponseEntity.ok(updatedDevelopment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudentDevelopment(@PathVariable Long id) {
        studentDevelopmentService.deleteStudentDevelopment(id);
        return ResponseEntity.noContent().build();
    }
}
