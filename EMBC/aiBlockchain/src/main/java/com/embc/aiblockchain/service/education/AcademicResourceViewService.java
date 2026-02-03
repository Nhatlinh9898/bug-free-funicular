package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceViewDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceViewMapper;
import com.embc.aiblockchain.model.education.AcademicResourceView;
import com.embc.aiblockchain.repository.education.AcademicResourceViewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceViewService {
    @Autowired
    private AcademicResourceViewRepository academicResourceViewRepository;

    @Autowired
    private AcademicResourceViewMapper academicResourceViewMapper;

    @Transactional
    public AcademicResourceViewDTO createAcademicResourceView(AcademicResourceViewDTO viewDTO) {
        AcademicResourceView view = academicResourceViewMapper.toEntity(viewDTO);
        AcademicResourceView savedView = academicResourceViewRepository.save(view);
        return academicResourceViewMapper.toDto(savedView);
    }

    @Transactional(readOnly = true)
    public AcademicResourceViewDTO getAcademicResourceViewById(Long id) {
        return academicResourceViewRepository.findById(id)
                .map(academicResourceViewMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource view not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceViewDTO> getAcademicResourceViewsByResourceId(Long resourceId) {
        return academicResourceViewRepository.findByResourceId(resourceId)
                .map(academicResourceViewMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceViewDTO updateAcademicResourceView(Long id, AcademicResourceViewDTO viewDTO) {
        AcademicResourceView existingView = academicResourceViewRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource view not found", HttpStatus.NOT_FOUND));

        AcademicResourceView updatedView = academicResourceViewMapper.toEntity(viewDTO);
        updatedView.setId(id);
        
        AcademicResourceView savedView = academicResourceViewRepository.save(updatedView);
        return academicResourceViewMapper.toDto(savedView);
    }

    @Transactional
    public void deleteAcademicResourceView(Long id) {
        if (!academicResourceViewRepository.existsById(id)) {
            throw new EducationException("Academic resource view not found", HttpStatus.NOT_FOUND);
        }
        academicResourceViewRepository.deleteById(id);
    }
}
