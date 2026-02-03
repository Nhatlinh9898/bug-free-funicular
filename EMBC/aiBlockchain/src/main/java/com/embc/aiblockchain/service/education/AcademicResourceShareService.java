package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceShareDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceShareMapper;
import com.embc.aiblockchain.model.education.AcademicResourceShare;
import com.embc.aiblockchain.repository.education.AcademicResourceShareRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceShareService {
    @Autowired
    private AcademicResourceShareRepository academicResourceShareRepository;

    @Autowired
    private AcademicResourceShareMapper academicResourceShareMapper;

    @Transactional
    public AcademicResourceShareDTO createAcademicResourceShare(AcademicResourceShareDTO shareDTO) {
        AcademicResourceShare share = academicResourceShareMapper.toEntity(shareDTO);
        AcademicResourceShare savedShare = academicResourceShareRepository.save(share);
        return academicResourceShareMapper.toDto(savedShare);
    }

    @Transactional(readOnly = true)
    public AcademicResourceShareDTO getAcademicResourceShareById(Long id) {
        return academicResourceShareRepository.findById(id)
                .map(academicResourceShareMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource share not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceShareDTO> getAcademicResourceSharesByResourceId(Long resourceId) {
        return academicResourceShareRepository.findByResourceId(resourceId)
                .map(academicResourceShareMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceShareDTO updateAcademicResourceShare(Long id, AcademicResourceShareDTO shareDTO) {
        AcademicResourceShare existingShare = academicResourceShareRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource share not found", HttpStatus.NOT_FOUND));

        AcademicResourceShare updatedShare = academicResourceShareMapper.toEntity(shareDTO);
        updatedShare.setId(id);
        
        AcademicResourceShare savedShare = academicResourceShareRepository.save(updatedShare);
        return academicResourceShareMapper.toDto(savedShare);
    }

    @Transactional
    public void deleteAcademicResourceShare(Long id) {
        if (!academicResourceShareRepository.existsById(id)) {
            throw new EducationException("Academic resource share not found", HttpStatus.NOT_FOUND);
        }
        academicResourceShareRepository.deleteById(id);
    }
}
