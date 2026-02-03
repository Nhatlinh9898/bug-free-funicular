package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.CourseMaterialDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.CourseMaterialMapper;
import com.embc.aiblockchain.model.education.CourseMaterial;
import com.embc.aiblockchain.repository.education.CourseMaterialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseMaterialService {
    @Autowired
    private CourseMaterialRepository courseMaterialRepository;

    @Autowired
    private CourseMaterialMapper courseMaterialMapper;

    @Transactional
    public CourseMaterialDTO createCourseMaterial(CourseMaterialDTO materialDTO) {
        CourseMaterial material = courseMaterialMapper.toEntity(materialDTO);
        CourseMaterial savedMaterial = courseMaterialRepository.save(material);
        return courseMaterialMapper.toDto(savedMaterial);
    }

    @Transactional(readOnly = true)
    public CourseMaterialDTO getCourseMaterialById(Long id) {
        return courseMaterialRepository.findById(id)
                .map(courseMaterialMapper::toDto)
                .orElseThrow(() -> new EducationException("Course material not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<CourseMaterialDTO> getCourseMaterialsByCourseId(Long courseId) {
        return courseMaterialRepository.findByCourseId(courseId)
                .map(courseMaterialMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public CourseMaterialDTO updateCourseMaterial(Long id, CourseMaterialDTO materialDTO) {
        CourseMaterial existingMaterial = courseMaterialRepository.findById(id)
                .orElseThrow(() -> new EducationException("Course material not found", HttpStatus.NOT_FOUND));

        CourseMaterial updatedMaterial = courseMaterialMapper.toEntity(materialDTO);
        updatedMaterial.setId(id);
        
        CourseMaterial savedMaterial = courseMaterialRepository.save(updatedMaterial);
        return courseMaterialMapper.toDto(savedMaterial);
    }

    @Transactional
    public void deleteCourseMaterial(Long id) {
        if (!courseMaterialRepository.existsById(id)) {
            throw new EducationException("Course material not found", HttpStatus.NOT_FOUND);
        }
        courseMaterialRepository.deleteById(id);
    }
}
