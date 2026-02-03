package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicAssessmentDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicAssessmentMapper;
import com.embc.aiblockchain.model.education.AcademicAssessment;
import com.embc.aiblockchain.repository.education.AcademicAssessmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicAssessmentService {
    @Autowired
    private AcademicAssessmentRepository academicAssessmentRepository;

    @Autowired
    private AcademicAssessmentMapper academicAssessmentMapper;

    @Transactional
    public AcademicAssessmentDTO createAcademicAssessment(AcademicAssessmentDTO assessmentDTO) {
        AcademicAssessment assessment = academicAssessmentMapper.toEntity(assessmentDTO);
        AcademicAssessment savedAssessment = academicAssessmentRepository.save(assessment);
        return academicAssessmentMapper.toDto(savedAssessment);
    }

    @Transactional(readOnly = true)
    public AcademicAssessmentDTO getAcademicAssessmentById(Long id) {
        return academicAssessmentRepository.findById(id)
                .map(academicAssessmentMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic assessment not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicAssessmentDTO> getAcademicAssessmentsByStudentId(Long studentId) {
        return academicAssessmentRepository.findByStudentId(studentId)
                .map(academicAssessmentMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicAssessmentDTO updateAcademicAssessment(Long id, AcademicAssessmentDTO assessmentDTO) {
        AcademicAssessment existingAssessment = academicAssessmentRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic assessment not found", HttpStatus.NOT_FOUND));

        AcademicAssessment updatedAssessment = academicAssessmentMapper.toEntity(assessmentDTO);
        updatedAssessment.setId(id);
        
        AcademicAssessment savedAssessment = academicAssessmentRepository.save(updatedAssessment);
        return academicAssessmentMapper.toDto(savedAssessment);
    }

    @Transactional
    public void deleteAcademicAssessment(Long id) {
        if (!academicAssessmentRepository.existsById(id)) {
            throw new EducationException("Academic assessment not found", HttpStatus.NOT_FOUND);
        }
        academicAssessmentRepository.deleteById(id);
    }
}
