package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicProgressDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicProgressMapper;
import com.embc.aiblockchain.model.education.AcademicProgress;
import com.embc.aiblockchain.repository.education.AcademicProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicProgressService {
    @Autowired
    private AcademicProgressRepository academicProgressRepository;

    @Autowired
    private AcademicProgressMapper academicProgressMapper;

    @Transactional
    public AcademicProgressDTO createAcademicProgress(AcademicProgressDTO progressDTO) {
        AcademicProgress progress = academicProgressMapper.toEntity(progressDTO);
        AcademicProgress savedProgress = academicProgressRepository.save(progress);
        return academicProgressMapper.toDto(savedProgress);
    }

    @Transactional(readOnly = true)
    public AcademicProgressDTO getAcademicProgressById(Long id) {
        return academicProgressRepository.findById(id)
                .map(academicProgressMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic progress not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicProgressDTO> getAcademicProgressesByStudentId(Long studentId) {
        return academicProgressRepository.findByStudentId(studentId)
                .map(academicProgressMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicProgressDTO updateAcademicProgress(Long id, AcademicProgressDTO progressDTO) {
        AcademicProgress existingProgress = academicProgressRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic progress not found", HttpStatus.NOT_FOUND));

        AcademicProgress updatedProgress = academicProgressMapper.toEntity(progressDTO);
        updatedProgress.setId(id);
        
        AcademicProgress savedProgress = academicProgressRepository.save(updatedProgress);
        return academicProgressMapper.toDto(savedProgress);
    }

    @Transactional
    public void deleteAcademicProgress(Long id) {
        if (!academicProgressRepository.existsById(id)) {
            throw new EducationException("Academic progress not found", HttpStatus.NOT_FOUND);
        }
        academicProgressRepository.deleteById(id);
    }
}
