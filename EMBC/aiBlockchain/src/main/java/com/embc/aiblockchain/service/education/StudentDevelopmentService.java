package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.StudentDevelopmentDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.StudentDevelopmentMapper;
import com.embc.aiblockchain.model.education.StudentDevelopment;
import com.embc.aiblockchain.repository.education.StudentDevelopmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentDevelopmentService {
    @Autowired
    private StudentDevelopmentRepository studentDevelopmentRepository;

    @Autowired
    private StudentDevelopmentMapper studentDevelopmentMapper;

    @Transactional
    public StudentDevelopmentDTO createStudentDevelopment(StudentDevelopmentDTO developmentDTO) {
        StudentDevelopment development = studentDevelopmentMapper.toEntity(developmentDTO);
        StudentDevelopment savedDevelopment = studentDevelopmentRepository.save(development);
        return studentDevelopmentMapper.toDto(savedDevelopment);
    }

    @Transactional(readOnly = true)
    public StudentDevelopmentDTO getStudentDevelopmentById(Long id) {
        return studentDevelopmentRepository.findById(id)
                .map(studentDevelopmentMapper::toDto)
                .orElseThrow(() -> new EducationException("Student development not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<StudentDevelopmentDTO> getStudentDevelopmentsByStudentId(Long studentId) {
        return studentDevelopmentRepository.findByStudentId(studentId)
                .map(studentDevelopmentMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentDevelopmentDTO updateStudentDevelopment(Long id, StudentDevelopmentDTO developmentDTO) {
        StudentDevelopment existingDevelopment = studentDevelopmentRepository.findById(id)
                .orElseThrow(() -> new EducationException("Student development not found", HttpStatus.NOT_FOUND));

        StudentDevelopment updatedDevelopment = studentDevelopmentMapper.toEntity(developmentDTO);
        updatedDevelopment.setId(id);
        
        StudentDevelopment savedDevelopment = studentDevelopmentRepository.save(updatedDevelopment);
        return studentDevelopmentMapper.toDto(savedDevelopment);
    }

    @Transactional
    public void deleteStudentDevelopment(Long id) {
        if (!studentDevelopmentRepository.existsById(id)) {
            throw new EducationException("Student development not found", HttpStatus.NOT_FOUND);
        }
        studentDevelopmentRepository.deleteById(id);
    }
}
