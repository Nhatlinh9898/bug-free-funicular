package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.StudentScholarshipDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.StudentScholarshipMapper;
import com.embc.aiblockchain.model.education.StudentScholarship;
import com.embc.aiblockchain.repository.education.StudentScholarshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentScholarshipService {
    @Autowired
    private StudentScholarshipRepository studentScholarshipRepository;

    @Autowired
    private StudentScholarshipMapper studentScholarshipMapper;

    @Transactional
    public StudentScholarshipDTO createStudentScholarship(StudentScholarshipDTO scholarshipDTO) {
        StudentScholarship scholarship = studentScholarshipMapper.toEntity(scholarshipDTO);
        StudentScholarship savedScholarship = studentScholarshipRepository.save(scholarship);
        return studentScholarshipMapper.toDto(savedScholarship);
    }

    @Transactional(readOnly = true)
    public StudentScholarshipDTO getStudentScholarshipById(Long id) {
        return studentScholarshipRepository.findById(id)
                .map(studentScholarshipMapper::toDto)
                .orElseThrow(() -> new EducationException("Student scholarship not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<StudentScholarshipDTO> getStudentScholarshipsByStudentId(Long studentId) {
        return studentScholarshipRepository.findByStudentId(studentId)
                .map(studentScholarshipMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentScholarshipDTO updateStudentScholarship(Long id, StudentScholarshipDTO scholarshipDTO) {
        StudentScholarship existingScholarship = studentScholarshipRepository.findById(id)
                .orElseThrow(() -> new EducationException("Student scholarship not found", HttpStatus.NOT_FOUND));

        StudentScholarship updatedScholarship = studentScholarshipMapper.toEntity(scholarshipDTO);
        updatedScholarship.setId(id);
        
        StudentScholarship savedScholarship = studentScholarshipRepository.save(updatedScholarship);
        return studentScholarshipMapper.toDto(savedScholarship);
    }

    @Transactional
    public void deleteStudentScholarship(Long id) {
        if (!studentScholarshipRepository.existsById(id)) {
            throw new EducationException("Student scholarship not found", HttpStatus.NOT_FOUND);
        }
        studentScholarshipRepository.deleteById(id);
    }
}
