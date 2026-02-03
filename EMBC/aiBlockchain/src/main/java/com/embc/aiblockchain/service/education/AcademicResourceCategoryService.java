package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceCategoryDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceCategoryMapper;
import com.embc.aiblockchain.model.education.AcademicResourceCategory;
import com.embc.aiblockchain.repository.education.AcademicResourceCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceCategoryService {
    @Autowired
    private AcademicResourceCategoryRepository academicResourceCategoryRepository;

    @Autowired
    private AcademicResourceCategoryMapper academicResourceCategoryMapper;

    @Transactional
    public AcademicResourceCategoryDTO createAcademicResourceCategory(AcademicResourceCategoryDTO categoryDTO) {
        AcademicResourceCategory category = academicResourceCategoryMapper.toEntity(categoryDTO);
        AcademicResourceCategory savedCategory = academicResourceCategoryRepository.save(category);
        return academicResourceCategoryMapper.toDto(savedCategory);
    }

    @Transactional(readOnly = true)
    public AcademicResourceCategoryDTO getAcademicResourceCategoryById(Long id) {
        return academicResourceCategoryRepository.findById(id)
                .map(academicResourceCategoryMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource category not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceCategoryDTO> getAcademicResourceCategoriesByParentId(Long parentCategoryId) {
        return academicResourceCategoryRepository.findByParentCategoryId(parentCategoryId)
                .map(academicResourceCategoryMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceCategoryDTO updateAcademicResourceCategory(Long id, AcademicResourceCategoryDTO categoryDTO) {
        AcademicResourceCategory existingCategory = academicResourceCategoryRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource category not found", HttpStatus.NOT_FOUND));

        AcademicResourceCategory updatedCategory = academicResourceCategoryMapper.toEntity(categoryDTO);
        updatedCategory.setId(id);
        
        AcademicResourceCategory savedCategory = academicResourceCategoryRepository.save(updatedCategory);
        return academicResourceCategoryMapper.toDto(savedCategory);
    }

    @Transactional
    public void deleteAcademicResourceCategory(Long id) {
        if (!academicResourceCategoryRepository.existsById(id)) {
            throw new EducationException("Academic resource category not found", HttpStatus.NOT_FOUND);
        }
        academicResourceCategoryRepository.deleteById(id);
    }
}
