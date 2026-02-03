package com.ecommerce.controller;

import com.ecommerce.service.LearningService;
import com.ecommerce.model.Course;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/learning")
public class LearningController {
    
    @Autowired
    private LearningService learningService;

    @PostMapping("/courses")
    public ResponseEntity<?> createCourse(@RequestBody Course course) {
        return ResponseEntity.ok(learningService.createCourse(course));
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<?> getCourse(@PathVariable String courseId) {
        return ResponseEntity.ok(learningService.getCourse(courseId));
    }

    @PostMapping("/courses/upload-material")
    public ResponseEntity<?> uploadCourseMaterial(@RequestParam String courseId,
                                               @RequestParam("material") MultipartFile material) {
        return ResponseEntity.ok(learningService.uploadCourseMaterial(courseId, material));
    }

    @PostMapping("/courses/enroll")
    public ResponseEntity<?> enrollCourse(@RequestParam String courseId,
                                       @RequestParam String userId) {
        return ResponseEntity.ok(learningService.enrollCourse(courseId, userId));
    }

    @GetMapping("/courses/user/{userId}")
    public ResponseEntity<?> getUserCourses(@PathVariable String userId) {
        return ResponseEntity.ok(learningService.getUserCourses(userId));
    }

    @PostMapping("/courses/recommendations")
    public ResponseEntity<?> getCourseRecommendations(@RequestParam String userId,
                                                   @RequestParam(value = "count", defaultValue = "5") int count) {
        return ResponseEntity.ok(learningService.getCourseRecommendations(userId, count));
    }

    @PostMapping("/courses/progress")
    public ResponseEntity<?> updateCourseProgress(@RequestParam String courseId,
                                               @RequestParam String userId,
                                               @RequestParam int progress) {
        return ResponseEntity.ok(learningService.updateCourseProgress(courseId, userId, progress));
    }

    @GetMapping("/analytics/{userId}")
    public ResponseEntity<?> getLearningAnalytics(@PathVariable String userId) {
        return ResponseEntity.ok(learningService.getLearningAnalytics(userId));
    }
}
