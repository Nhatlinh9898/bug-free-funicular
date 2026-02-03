package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.StudentActivityDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.StudentActivityMapper;
import com.embc.aiblockchain.model.education.StudentActivity;
import com.embc.aiblockchain.repository.education.StudentActivityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentActivityService {
    @Autowired
    private StudentActivityRepository studentActivityRepository;

    @Autowired
    private StudentActivityMapper studentActivityMapper;

    @Transactional
    public StudentActivityDTO createStudentActivity(StudentActivityDTO activityDTO) {
        StudentActivity activity = studentActivityMapper.toEntity(activityDTO);
        StudentActivity savedActivity = studentActivityRepository.save(activity);
        return studentActivityMapper.toDto(savedActivity);
    }

    @Transactional(readOnly = true)
    public StudentActivityDTO getStudentActivityById(Long id) {
        return studentActivityRepository.findById(id)
                .map(studentActivityMapper::toDto)
                .orElseThrow(() -> new EducationException("Student activity not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<StudentActivityDTO> getStudentActivitiesByStudentId(Long studentId) {
        return studentActivityRepository.findByStudentId(studentId)
                .map(studentActivityMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentActivityDTO updateStudentActivity(Long id, StudentActivityDTO activityDTO) {
        StudentActivity existingActivity = studentActivityRepository.findById(id)
                .orElseThrow(() -> new EducationException("Student activity not found", HttpStatus.NOT_FOUND));

        StudentActivity updatedActivity = studentActivityMapper.toEntity(activityDTO);
        updatedActivity.setId(id);
        
        StudentActivity savedActivity = studentActivityRepository.save(updatedActivity);
        return studentActivityMapper.toDto(savedActivity);
    }

    @Transactional
    public void deleteStudentActivity(Long id) {
        if (!studentActivityRepository.existsById(id)) {
            throw new EducationException("Student activity not found", HttpStatus.NOT_FOUND);
        }
        studentActivityRepository.deleteById(id);
    }
}
