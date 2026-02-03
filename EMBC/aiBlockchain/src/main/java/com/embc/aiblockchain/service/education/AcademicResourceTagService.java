package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceTagDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceTagMapper;
import com.embc.aiblockchain.model.education.AcademicResourceTag;
import com.embc.aiblockchain.repository.education.AcademicResourceTagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceTagService {
    @Autowired
    private AcademicResourceTagRepository academicResourceTagRepository;

    @Autowired
    private AcademicResourceTagMapper academicResourceTagMapper;

    @Transactional
    public AcademicResourceTagDTO createAcademicResourceTag(AcademicResourceTagDTO tagDTO) {
        AcademicResourceTag tag = academicResourceTagMapper.toEntity(tagDTO);
        AcademicResourceTag savedTag = academicResourceTagRepository.save(tag);
        return academicResourceTagMapper.toDto(savedTag);
    }

    @Transactional(readOnly = true)
    public AcademicResourceTagDTO getAcademicResourceTagById(Long id) {
        return academicResourceTagRepository.findById(id)
                .map(academicResourceTagMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource tag not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceTagDTO> getAcademicResourceTagsByResourceId(Long resourceId) {
        return academicResourceTagRepository.findByResourceId(resourceId)
                .map(academicResourceTagMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceTagDTO updateAcademicResourceTag(Long id, AcademicResourceTagDTO tagDTO) {
        AcademicResourceTag existingTag = academicResourceTagRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource tag not found", HttpStatus.NOT_FOUND));

        AcademicResourceTag updatedTag = academicResourceTagMapper.toEntity(tagDTO);
        updatedTag.setId(id);
        
        AcademicResourceTag savedTag = academicResourceTagRepository.save(updatedTag);
        return academicResourceTagMapper.toDto(savedTag);
    }

    @Transactional
    public void deleteAcademicResourceTag(Long id) {
        if (!academicResourceTagRepository.existsById(id)) {
            throw new EducationException("Academic resource tag not found", HttpStatus.NOT_FOUND);
        }
        academicResourceTagRepository.deleteById(id);
    }
}
