package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.StudentBehaviorDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.StudentBehaviorMapper;
import com.embc.aiblockchain.model.education.StudentBehavior;
import com.embc.aiblockchain.repository.education.StudentBehaviorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentBehaviorService {
    @Autowired
    private StudentBehaviorRepository studentBehaviorRepository;

    @Autowired
    private StudentBehaviorMapper studentBehaviorMapper;

    @Transactional
    public StudentBehaviorDTO createStudentBehavior(StudentBehaviorDTO behaviorDTO) {
        StudentBehavior behavior = studentBehaviorMapper.toEntity(behaviorDTO);
        StudentBehavior savedBehavior = studentBehaviorRepository.save(behavior);
        return studentBehaviorMapper.toDto(savedBehavior);
    }

    @Transactional(readOnly = true)
    public StudentBehaviorDTO getStudentBehaviorById(Long id) {
        return studentBehaviorRepository.findById(id)
                .map(studentBehaviorMapper::toDto)
                .orElseThrow(() -> new EducationException("Student behavior not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<StudentBehaviorDTO> getStudentBehaviorsByStudentId(Long studentId) {
        return studentBehaviorRepository.findByStudentId(studentId)
                .map(studentBehaviorMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentBehaviorDTO updateStudentBehavior(Long id, StudentBehaviorDTO behaviorDTO) {
        StudentBehavior existingBehavior = studentBehaviorRepository.findById(id)
                .orElseThrow(() -> new EducationException("Student behavior not found", HttpStatus.NOT_FOUND));

        StudentBehavior updatedBehavior = studentBehaviorMapper.toEntity(behaviorDTO);
        updatedBehavior.setId(id);
        
        StudentBehavior savedBehavior = studentBehaviorRepository.save(updatedBehavior);
        return studentBehaviorMapper.toDto(savedBehavior);
    }

    @Transactional
    public void deleteStudentBehavior(Long id) {
        if (!studentBehaviorRepository.existsById(id)) {
            throw new EducationException("Student behavior not found", HttpStatus.NOT_FOUND);
        }
        studentBehaviorRepository.deleteById(id);
    }
}
