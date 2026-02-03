package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.CourseRegistrationDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.service.education.CourseRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/course-registrations")
public class CourseRegistrationController {
    @Autowired
    private CourseRegistrationService courseRegistrationService;

    @PostMapping
    public ResponseEntity<CourseRegistrationDTO> createCourseRegistration(@RequestBody CourseRegistrationDTO registrationDTO) {
        CourseRegistrationDTO createdRegistration = courseRegistrationService.createCourseRegistration(registrationDTO);
        return new ResponseEntity<>(createdRegistration, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseRegistrationDTO> getCourseRegistrationById(@PathVariable Long id) {
        CourseRegistrationDTO registration = courseRegistrationService.getCourseRegistrationById(id);
        return ResponseEntity.ok(registration);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<CourseRegistrationDTO>> getCourseRegistrationsByStudentId(@PathVariable Long studentId) {
        List<CourseRegistrationDTO> registrations = courseRegistrationService.getCourseRegistrationsByStudentId(studentId);
        return ResponseEntity.ok(registrations);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CourseRegistrationDTO> updateCourseRegistration(
            @PathVariable Long id,
            @RequestBody CourseRegistrationDTO registrationDTO) {
        CourseRegistrationDTO updatedRegistration = courseRegistrationService.updateCourseRegistration(id, registrationDTO);
        return ResponseEntity.ok(updatedRegistration);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourseRegistration(@PathVariable Long id) {
        courseRegistrationService.deleteCourseRegistration(id);
        return ResponseEntity.noContent().build();
    }
}
