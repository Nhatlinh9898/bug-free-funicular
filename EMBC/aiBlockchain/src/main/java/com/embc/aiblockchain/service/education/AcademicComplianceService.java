package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicComplianceDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicComplianceMapper;
import com.embc.aiblockchain.model.education.AcademicCompliance;
import com.embc.aiblockchain.repository.education.AcademicComplianceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicComplianceService {
    @Autowired
    private AcademicComplianceRepository academicComplianceRepository;

    @Autowired
    private AcademicComplianceMapper academicComplianceMapper;

    @Transactional
    public AcademicComplianceDTO createAcademicCompliance(AcademicComplianceDTO complianceDTO) {
        AcademicCompliance compliance = academicComplianceMapper.toEntity(complianceDTO);
        AcademicCompliance savedCompliance = academicComplianceRepository.save(compliance);
        return academicComplianceMapper.toDto(savedCompliance);
    }

    @Transactional(readOnly = true)
    public AcademicComplianceDTO getAcademicComplianceById(Long id) {
        return academicComplianceRepository.findById(id)
                .map(academicComplianceMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic compliance not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicComplianceDTO> getAcademicCompliancesByStudentId(Long studentId) {
        return academicComplianceRepository.findByStudentId(studentId)
                .map(academicComplianceMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicComplianceDTO updateAcademicCompliance(Long id, AcademicComplianceDTO complianceDTO) {
        AcademicCompliance existingCompliance = academicComplianceRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic compliance not found", HttpStatus.NOT_FOUND));

        AcademicCompliance updatedCompliance = academicComplianceMapper.toEntity(complianceDTO);
        updatedCompliance.setId(id);
        
        AcademicCompliance savedCompliance = academicComplianceRepository.save(updatedCompliance);
        return academicComplianceMapper.toDto(savedCompliance);
    }

    @Transactional
    public void deleteAcademicCompliance(Long id) {
        if (!academicComplianceRepository.existsById(id)) {
            throw new EducationException("Academic compliance not found", HttpStatus.NOT_FOUND);
        }
        academicComplianceRepository.deleteById(id);
    }
}
