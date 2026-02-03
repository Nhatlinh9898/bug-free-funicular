package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicFeedbackDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicFeedbackMapper;
import com.embc.aiblockchain.model.education.AcademicFeedback;
import com.embc.aiblockchain.repository.education.AcademicFeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicFeedbackService {
    @Autowired
    private AcademicFeedbackRepository academicFeedbackRepository;

    @Autowired
    private AcademicFeedbackMapper academicFeedbackMapper;

    @Transactional
    public AcademicFeedbackDTO createAcademicFeedback(AcademicFeedbackDTO feedbackDTO) {
        AcademicFeedback feedback = academicFeedbackMapper.toEntity(feedbackDTO);
        AcademicFeedback savedFeedback = academicFeedbackRepository.save(feedback);
        return academicFeedbackMapper.toDto(savedFeedback);
    }

    @Transactional(readOnly = true)
    public AcademicFeedbackDTO getAcademicFeedbackById(Long id) {
        return academicFeedbackRepository.findById(id)
                .map(academicFeedbackMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic feedback not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicFeedbackDTO> getAcademicFeedbacksByStudentId(Long studentId) {
        return academicFeedbackRepository.findByStudentId(studentId)
                .map(academicFeedbackMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicFeedbackDTO updateAcademicFeedback(Long id, AcademicFeedbackDTO feedbackDTO) {
        AcademicFeedback existingFeedback = academicFeedbackRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic feedback not found", HttpStatus.NOT_FOUND));

        AcademicFeedback updatedFeedback = academicFeedbackMapper.toEntity(feedbackDTO);
        updatedFeedback.setId(id);
        
        AcademicFeedback savedFeedback = academicFeedbackRepository.save(updatedFeedback);
        return academicFeedbackMapper.toDto(savedFeedback);
    }

    @Transactional
    public void deleteAcademicFeedback(Long id) {
        if (!academicFeedbackRepository.existsById(id)) {
            throw new EducationException("Academic feedback not found", HttpStatus.NOT_FOUND);
        }
        academicFeedbackRepository.deleteById(id);
    }
}
