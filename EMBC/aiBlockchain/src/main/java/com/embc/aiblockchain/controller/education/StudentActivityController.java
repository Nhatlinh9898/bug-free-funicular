package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.StudentActivityDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.StudentActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/student-activities")
public class StudentActivityController {
    @Autowired
    private StudentActivityService studentActivityService;

    @PostMapping
    public ResponseEntity<StudentActivityDTO> createStudentActivity(@RequestBody StudentActivityDTO activityDTO) {
        StudentActivityDTO createdActivity = studentActivityService.createStudentActivity(activityDTO);
        return new ResponseEntity<>(createdActivity, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentActivityDTO> getStudentActivityById(@PathVariable Long id) {
        StudentActivityDTO activity = studentActivityService.getStudentActivityById(id);
        return ResponseEntity.ok(activity);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentActivityDTO>> getStudentActivitiesByStudentId(@PathVariable Long studentId) {
        List<StudentActivityDTO> activities = studentActivityService.getStudentActivitiesByStudentId(studentId);
        return ResponseEntity.ok(activities);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentActivityDTO> updateStudentActivity(
            @PathVariable Long id,
            @RequestBody StudentActivityDTO activityDTO) {
        StudentActivityDTO updatedActivity = studentActivityService.updateStudentActivity(id, activityDTO);
        return ResponseEntity.ok(updatedActivity);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudentActivity(@PathVariable Long id) {
        studentActivityService.deleteStudentActivity(id);
        return ResponseEntity.noContent().build();
    }
}
