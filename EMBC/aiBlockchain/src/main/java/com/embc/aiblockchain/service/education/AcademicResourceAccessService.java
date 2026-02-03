package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccess;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessService {
    @Autowired
    private AcademicResourceAccessRepository academicResourceAccessRepository;

    @Autowired
    private AcademicResourceAccessMapper academicResourceAccessMapper;

    @Transactional
    public AcademicResourceAccessDTO createAcademicResourceAccess(AcademicResourceAccessDTO accessDTO) {
        AcademicResourceAccess access = academicResourceAccessMapper.toEntity(accessDTO);
        AcademicResourceAccess savedAccess = academicResourceAccessRepository.save(access);
        return academicResourceAccessMapper.toDto(savedAccess);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessDTO getAcademicResourceAccessById(Long id) {
        return academicResourceAccessRepository.findById(id)
                .map(academicResourceAccessMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessDTO> getAcademicResourceAccessesByStudentId(Long studentId) {
        return academicResourceAccessRepository.findByStudentId(studentId)
                .map(academicResourceAccessMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessDTO updateAcademicResourceAccess(Long id, AcademicResourceAccessDTO accessDTO) {
        AcademicResourceAccess existingAccess = academicResourceAccessRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccess updatedAccess = academicResourceAccessMapper.toEntity(accessDTO);
        updatedAccess.setId(id);
        
        AcademicResourceAccess savedAccess = academicResourceAccessRepository.save(updatedAccess);
        return academicResourceAccessMapper.toDto(savedAccess);
    }

    @Transactional
    public void deleteAcademicResourceAccess(Long id) {
        if (!academicResourceAccessRepository.existsById(id)) {
            throw new EducationException("Academic resource access not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessRepository.deleteById(id);
    }
}
