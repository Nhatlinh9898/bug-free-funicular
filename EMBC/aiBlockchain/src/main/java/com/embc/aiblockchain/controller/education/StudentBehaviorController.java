package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.StudentBehaviorDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.StudentBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/student-behaviors")
public class StudentBehaviorController {
    @Autowired
    private StudentBehaviorService studentBehaviorService;

    @PostMapping
    public ResponseEntity<StudentBehaviorDTO> createStudentBehavior(@RequestBody StudentBehaviorDTO behaviorDTO) {
        StudentBehaviorDTO createdBehavior = studentBehaviorService.createStudentBehavior(behaviorDTO);
        return new ResponseEntity<>(createdBehavior, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentBehaviorDTO> getStudentBehaviorById(@PathVariable Long id) {
        StudentBehaviorDTO behavior = studentBehaviorService.getStudentBehaviorById(id);
        return ResponseEntity.ok(behavior);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentBehaviorDTO>> getStudentBehaviorsByStudentId(@PathVariable Long studentId) {
        List<StudentBehaviorDTO> behaviors = studentBehaviorService.getStudentBehaviorsByStudentId(studentId);
        return ResponseEntity.ok(behaviors);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentBehaviorDTO> updateStudentBehavior(
            @PathVariable Long id,
            @RequestBody StudentBehaviorDTO behaviorDTO) {
        StudentBehaviorDTO updatedBehavior = studentBehaviorService.updateStudentBehavior(id, behaviorDTO);
        return ResponseEntity.ok(updatedBehavior);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudentBehavior(@PathVariable Long id) {
        studentBehaviorService.deleteStudentBehavior(id);
        return ResponseEntity.noContent().build();
    }
}
