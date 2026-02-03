package com.ecommerce.service.impl;

import com.ecommerce.model.Course;
import com.ecommerce.dto.CourseDTO;
import com.ecommerce.repository.CourseRepository;
import com.ecommerce.service.CourseService;
import com.ecommerce.exceptions.ResourceNotFoundException;
import com.ecommerce.exceptions.InvalidRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {
    
    @Autowired
    private CourseRepository courseRepository;
    
    @Override
    public CourseDTO createCourse(CourseDTO courseDTO) {
        if (courseRepository.findByTitle(courseDTO.getTitle()).isPresent()) {
            throw new InvalidRequestException("Course title already exists");
        }
        
        Course course = new Course();
        course.setTitle(courseDTO.getTitle());
        course.setDescription(courseDTO.getDescription());
        course.setCategory(courseDTO.getCategory());
        course.setSubject(courseDTO.getSubject());
        course.setPrice(courseDTO.getPrice());
        course.setFree(courseDTO.isFree());
        course.setActive(true);
        
        Course savedCourse = courseRepository.save(course);
        return convertToDTO(savedCourse);
    }
    
    @Override
    public CourseDTO getCourse(String id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));
        return convertToDTO(course);
    }
    
    @Override
    public List<CourseDTO> getAllCourses() {
        return courseRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<CourseDTO> searchCourses(String query) {
        return courseRepository.searchBusinesses(query)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    public CourseDTO updateCourse(String id, CourseDTO courseDTO) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));
        
        course.setTitle(courseDTO.getTitle());
        course.setDescription(courseDTO.getDescription());
        course.setCategory(courseDTO.getCategory());
        course.setSubject(courseDTO.getSubject());
        course.setPrice(courseDTO.getPrice());
        course.setFree(courseDTO.isFree());
        course.setActive(courseDTO.isActive());
        
        Course updatedCourse = courseRepository.save(course);
        return convertToDTO(updatedCourse);
    }
    
    @Override
    public void deleteCourse(String id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));
        courseRepository.delete(course);
    }
    
    @Override
    public CourseDTO enrollUser(String courseId, String userId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", courseId));
        
        course.enrollUser(userId);
        Course updatedCourse = courseRepository.save(course);
        return convertToDTO(updatedCourse);
    }
    
    @Override
    public CourseDTO updateProgress(String courseId, String userId, int progress) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", courseId));
        
        course.updateProgress(userId, progress);
        Course updatedCourse = courseRepository.save(course);
        return convertToDTO(updatedCourse);
    }
    
    private CourseDTO convertToDTO(Course course) {
        CourseDTO courseDTO = new CourseDTO();
        courseDTO.setId(course.getId());
        courseDTO.setTitle(course.getTitle());
        courseDTO.setDescription(course.getDescription());
        courseDTO.setCategory(course.getCategory());
        courseDTO.setSubject(course.getSubject());
        courseDTO.setPrice(course.getPrice());
        courseDTO.setFree(course.isFree());
        courseDTO.setActive(course.isActive());
        courseDTO.setCompletionRate(course.getCompletionRate());
        return courseDTO;
    }
}
