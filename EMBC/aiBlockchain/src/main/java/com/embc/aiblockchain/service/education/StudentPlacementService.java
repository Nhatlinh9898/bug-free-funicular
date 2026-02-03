package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.StudentPlacementDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.StudentPlacementMapper;
import com.embc.aiblockchain.model.education.StudentPlacement;
import com.embc.aiblockchain.repository.education.StudentPlacementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentPlacementService {
    @Autowired
    private StudentPlacementRepository studentPlacementRepository;

    @Autowired
    private StudentPlacementMapper studentPlacementMapper;

    @Transactional
    public StudentPlacementDTO createStudentPlacement(StudentPlacementDTO placementDTO) {
        StudentPlacement placement = studentPlacementMapper.toEntity(placementDTO);
        StudentPlacement savedPlacement = studentPlacementRepository.save(placement);
        return studentPlacementMapper.toDto(savedPlacement);
    }

    @Transactional(readOnly = true)
    public StudentPlacementDTO getStudentPlacementById(Long id) {
        return studentPlacementRepository.findById(id)
                .map(studentPlacementMapper::toDto)
                .orElseThrow(() -> new EducationException("Student placement not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<StudentPlacementDTO> getStudentPlacementsByStudentId(Long studentId) {
        return studentPlacementRepository.findByStudentId(studentId)
                .map(studentPlacementMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentPlacementDTO updateStudentPlacement(Long id, StudentPlacementDTO placementDTO) {
        StudentPlacement existingPlacement = studentPlacementRepository.findById(id)
                .orElseThrow(() -> new EducationException("Student placement not found", HttpStatus.NOT_FOUND));

        StudentPlacement updatedPlacement = studentPlacementMapper.toEntity(placementDTO);
        updatedPlacement.setId(id);
        
        StudentPlacement savedPlacement = studentPlacementRepository.save(updatedPlacement);
        return studentPlacementMapper.toDto(savedPlacement);
    }

    @Transactional
    public void deleteStudentPlacement(Long id) {
        if (!studentPlacementRepository.existsById(id)) {
            throw new EducationException("Student placement not found", HttpStatus.NOT_FOUND);
        }
        studentPlacementRepository.deleteById(id);
    }
}
