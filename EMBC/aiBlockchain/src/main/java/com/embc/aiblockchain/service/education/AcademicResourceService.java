package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceMapper;
import com.embc.aiblockchain.model.education.AcademicResource;
import com.embc.aiblockchain.repository.education.AcademicResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceService {
    @Autowired
    private AcademicResourceRepository academicResourceRepository;

    @Autowired
    private AcademicResourceMapper academicResourceMapper;

    @Transactional
    public AcademicResourceDTO createAcademicResource(AcademicResourceDTO resourceDTO) {
        AcademicResource resource = academicResourceMapper.toEntity(resourceDTO);
        AcademicResource savedResource = academicResourceRepository.save(resource);
        return academicResourceMapper.toDto(savedResource);
    }

    @Transactional(readOnly = true)
    public AcademicResourceDTO getAcademicResourceById(Long id) {
        return academicResourceRepository.findById(id)
                .map(academicResourceMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceDTO> getAcademicResourcesByType(String resourceType) {
        return academicResourceRepository.findByResourceType(resourceType)
                .stream()
                .map(academicResourceMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceDTO updateAcademicResource(Long id, AcademicResourceDTO resourceDTO) {
        AcademicResource existingResource = academicResourceRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource not found", HttpStatus.NOT_FOUND));

        AcademicResource updatedResource = academicResourceMapper.toEntity(resourceDTO);
        updatedResource.setId(id);
        
        AcademicResource savedResource = academicResourceRepository.save(updatedResource);
        return academicResourceMapper.toDto(savedResource);
    }

    @Transactional
    public void deleteAcademicResource(Long id) {
        if (!academicResourceRepository.existsById(id)) {
            throw new EducationException("Academic resource not found", HttpStatus.NOT_FOUND);
        }
        academicResourceRepository.deleteById(id);
    }
}
