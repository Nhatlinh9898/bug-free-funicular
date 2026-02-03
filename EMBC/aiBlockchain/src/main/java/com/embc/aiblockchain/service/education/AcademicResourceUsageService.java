package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsage;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageService {
    @Autowired
    private AcademicResourceUsageRepository academicResourceUsageRepository;

    @Autowired
    private AcademicResourceUsageMapper academicResourceUsageMapper;

    @Transactional
    public AcademicResourceUsageDTO createAcademicResourceUsage(AcademicResourceUsageDTO usageDTO) {
        AcademicResourceUsage usage = academicResourceUsageMapper.toEntity(usageDTO);
        AcademicResourceUsage savedUsage = academicResourceUsageRepository.save(usage);
        return academicResourceUsageMapper.toDto(savedUsage);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageDTO getAcademicResourceUsageById(Long id) {
        return academicResourceUsageRepository.findById(id)
                .map(academicResourceUsageMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageDTO> getAcademicResourceUsagesByResourceType(String resourceType) {
        return academicResourceUsageRepository.findByResourceType(resourceType)
                .map(academicResourceUsageMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageDTO updateAcademicResourceUsage(Long id, AcademicResourceUsageDTO usageDTO) {
        AcademicResourceUsage existingUsage = academicResourceUsageRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsage updatedUsage = academicResourceUsageMapper.toEntity(usageDTO);
        updatedUsage.setId(id);
        
        AcademicResourceUsage savedUsage = academicResourceUsageRepository.save(updatedUsage);
        return academicResourceUsageMapper.toDto(savedUsage);
    }

    @Transactional
    public void deleteAcademicResourceUsage(Long id) {
        if (!academicResourceUsageRepository.existsById(id)) {
            throw new EducationException("Academic resource usage not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageRepository.deleteById(id);
    }
}
