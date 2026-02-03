package com.ecommerce.service;

import com.ecommerce.model.Course;
import com.ecommerce.repository.CourseRepository;
import com.ecommerce.commerce_ai.RecommendationAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class LearningService {
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Autowired
    private RecommendationAI recommendationAI;

    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    public Course getCourse(String courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
    }

    public Course uploadCourseMaterial(String courseId, MultipartFile material) {
        Course course = getCourse(courseId);
        // Implement material upload logic
        return courseRepository.save(course);
    }

    public Course enrollCourse(String courseId, String userId) {
        Course course = getCourse(courseId);
        course.enrollUser(userId);
        return courseRepository.save(course);
    }

    public List<Course> getUserCourses(String userId) {
        return courseRepository.findByUserId(userId);
    }

    public List<Course> getCourseRecommendations(String userId, int count) {
        return recommendationAI.getCourseRecommendations(userId, count);
    }

    public Course updateCourseProgress(String courseId, String userId, int progress) {
        Course course = getCourse(courseId);
        course.updateProgress(userId, progress);
        return courseRepository.save(course);
    }

    public Map<String, Object> getLearningAnalytics(String userId) {
        List<Course> courses = getUserCourses(userId);
        Map<String, Object> analytics = new HashMap<>();
        
        analytics.put("totalCourses", courses.size());
        analytics.put("completedCourses", courses.stream()
                .filter(c -> c.getProgress(userId) == 100)
                .count());
        analytics.put("averageProgress", courses.stream()
                .mapToInt(c -> c.getProgress(userId))
                .average()
                .orElse(0));
        analytics.put("favoriteSubjects", getFavoriteSubjects(userId));
        analytics.put("learningSpeed", getLearningSpeed(userId));
        
        return analytics;
    }

    private List<String> getFavoriteSubjects(String userId) {
        List<Course> courses = getUserCourses(userId);
        return courses.stream()
                .map(Course::getSubject)
                .distinct()
                .toList();
    }

    private double getLearningSpeed(String userId) {
        List<Course> courses = getUserCourses(userId);
        return courses.stream()
                .mapToDouble(c -> c.getProgress(userId))
                .average()
                .orElse(0) / courses.size();
    }
}
