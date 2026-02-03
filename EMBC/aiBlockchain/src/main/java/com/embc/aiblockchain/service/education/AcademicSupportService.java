package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicSupportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicSupportMapper;
import com.embc.aiblockchain.model.education.AcademicSupport;
import com.embc.aiblockchain.repository.education.AcademicSupportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicSupportService {
    @Autowired
    private AcademicSupportRepository academicSupportRepository;

    @Autowired
    private AcademicSupportMapper academicSupportMapper;

    @Transactional
    public AcademicSupportDTO createAcademicSupport(AcademicSupportDTO supportDTO) {
        AcademicSupport support = academicSupportMapper.toEntity(supportDTO);
        AcademicSupport savedSupport = academicSupportRepository.save(support);
        return academicSupportMapper.toDto(savedSupport);
    }

    @Transactional(readOnly = true)
    public AcademicSupportDTO getAcademicSupportById(Long id) {
        return academicSupportRepository.findById(id)
                .map(academicSupportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic support not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicSupportDTO> getAcademicSupportsByStudentId(Long studentId) {
        return academicSupportRepository.findByStudentId(studentId)
                .map(academicSupportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicSupportDTO updateAcademicSupport(Long id, AcademicSupportDTO supportDTO) {
        AcademicSupport existingSupport = academicSupportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic support not found", HttpStatus.NOT_FOUND));

        AcademicSupport updatedSupport = academicSupportMapper.toEntity(supportDTO);
        updatedSupport.setId(id);
        
        AcademicSupport savedSupport = academicSupportRepository.save(updatedSupport);
        return academicSupportMapper.toDto(savedSupport);
    }

    @Transactional
    public void deleteAcademicSupport(Long id) {
        if (!academicSupportRepository.existsById(id)) {
            throw new EducationException("Academic support not found", HttpStatus.NOT_FOUND);
        }
        academicSupportRepository.deleteById(id);
    }
}
