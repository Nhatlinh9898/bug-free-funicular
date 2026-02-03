package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceSearchDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceSearchMapper;
import com.embc.aiblockchain.model.education.AcademicResourceSearch;
import com.embc.aiblockchain.repository.education.AcademicResourceSearchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceSearchService {
    @Autowired
    private AcademicResourceSearchRepository academicResourceSearchRepository;

    @Autowired
    private AcademicResourceSearchMapper academicResourceSearchMapper;

    @Transactional
    public AcademicResourceSearchDTO createAcademicResourceSearch(AcademicResourceSearchDTO searchDTO) {
        AcademicResourceSearch search = academicResourceSearchMapper.toEntity(searchDTO);
        AcademicResourceSearch savedSearch = academicResourceSearchRepository.save(search);
        return academicResourceSearchMapper.toDto(savedSearch);
    }

    @Transactional(readOnly = true)
    public AcademicResourceSearchDTO getAcademicResourceSearchById(Long id) {
        return academicResourceSearchRepository.findById(id)
                .map(academicResourceSearchMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource search not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceSearchDTO> getAcademicResourceSearchesByStudentId(Long studentId) {
        return academicResourceSearchRepository.findByStudentId(studentId)
                .map(academicResourceSearchMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceSearchDTO updateAcademicResourceSearch(Long id, AcademicResourceSearchDTO searchDTO) {
        AcademicResourceSearch existingSearch = academicResourceSearchRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource search not found", HttpStatus.NOT_FOUND));

        AcademicResourceSearch updatedSearch = academicResourceSearchMapper.toEntity(searchDTO);
        updatedSearch.setId(id);
        
        AcademicResourceSearch savedSearch = academicResourceSearchRepository.save(updatedSearch);
        return academicResourceSearchMapper.toDto(savedSearch);
    }

    @Transactional
    public void deleteAcademicResourceSearch(Long id) {
        if (!academicResourceSearchRepository.existsById(id)) {
            throw new EducationException("Academic resource search not found", HttpStatus.NOT_FOUND);
        }
        academicResourceSearchRepository.deleteById(id);
    }
}
