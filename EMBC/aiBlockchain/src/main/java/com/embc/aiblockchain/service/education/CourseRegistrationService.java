package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.CourseRegistrationDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.CourseRegistrationMapper;
import com.embc.aiblockchain.model.education.CourseRegistration;
import com.embc.aiblockchain.repository.education.CourseRegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseRegistrationService {
    @Autowired
    private CourseRegistrationRepository courseRegistrationRepository;

    @Autowired
    private CourseRegistrationMapper courseRegistrationMapper;

    @Transactional
    public CourseRegistrationDTO createCourseRegistration(CourseRegistrationDTO registrationDTO) {
        CourseRegistration registration = courseRegistrationMapper.toEntity(registrationDTO);
        CourseRegistration savedRegistration = courseRegistrationRepository.save(registration);
        return courseRegistrationMapper.toDto(savedRegistration);
    }

    @Transactional(readOnly = true)
    public CourseRegistrationDTO getCourseRegistrationById(Long id) {
        return courseRegistrationRepository.findById(id)
                .map(courseRegistrationMapper::toDto)
                .orElseThrow(() -> new EducationException("Course registration not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<CourseRegistrationDTO> getCourseRegistrationsByStudentId(Long studentId) {
        return courseRegistrationRepository.findByStudentId(studentId)
                .map(courseRegistrationMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public CourseRegistrationDTO updateCourseRegistration(Long id, CourseRegistrationDTO registrationDTO) {
        CourseRegistration existingRegistration = courseRegistrationRepository.findById(id)
                .orElseThrow(() -> new EducationException("Course registration not found", HttpStatus.NOT_FOUND));

        CourseRegistration updatedRegistration = courseRegistrationMapper.toEntity(registrationDTO);
        updatedRegistration.setId(id);
        
        CourseRegistration savedRegistration = courseRegistrationRepository.save(updatedRegistration);
        return courseRegistrationMapper.toDto(savedRegistration);
    }

    @Transactional
    public void deleteCourseRegistration(Long id) {
        if (!courseRegistrationRepository.existsById(id)) {
            throw new EducationException("Course registration not found", HttpStatus.NOT_FOUND);
        }
        courseRegistrationRepository.deleteById(id);
    }
}
