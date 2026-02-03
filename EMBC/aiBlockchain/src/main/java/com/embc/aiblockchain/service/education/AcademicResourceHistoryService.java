package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceHistoryDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceHistoryMapper;
import com.embc.aiblockchain.model.education.AcademicResourceHistory;
import com.embc.aiblockchain.repository.education.AcademicResourceHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceHistoryService {
    @Autowired
    private AcademicResourceHistoryRepository academicResourceHistoryRepository;

    @Autowired
    private AcademicResourceHistoryMapper academicResourceHistoryMapper;

    @Transactional
    public AcademicResourceHistoryDTO createAcademicResourceHistory(AcademicResourceHistoryDTO historyDTO) {
        AcademicResourceHistory history = academicResourceHistoryMapper.toEntity(historyDTO);
        AcademicResourceHistory savedHistory = academicResourceHistoryRepository.save(history);
        return academicResourceHistoryMapper.toDto(savedHistory);
    }

    @Transactional(readOnly = true)
    public AcademicResourceHistoryDTO getAcademicResourceHistoryById(Long id) {
        return academicResourceHistoryRepository.findById(id)
                .map(academicResourceHistoryMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource history not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceHistoryDTO> getAcademicResourceHistoriesByResourceId(Long resourceId) {
        return academicResourceHistoryRepository.findByResourceId(resourceId)
                .map(academicResourceHistoryMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceHistoryDTO updateAcademicResourceHistory(Long id, AcademicResourceHistoryDTO historyDTO) {
        AcademicResourceHistory existingHistory = academicResourceHistoryRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource history not found", HttpStatus.NOT_FOUND));

        AcademicResourceHistory updatedHistory = academicResourceHistoryMapper.toEntity(historyDTO);
        updatedHistory.setId(id);
        
        AcademicResourceHistory savedHistory = academicResourceHistoryRepository.save(updatedHistory);
        return academicResourceHistoryMapper.toDto(savedHistory);
    }

    @Transactional
    public void deleteAcademicResourceHistory(Long id) {
        if (!academicResourceHistoryRepository.existsById(id)) {
            throw new EducationException("Academic resource history not found", HttpStatus.NOT_FOUND);
        }
        academicResourceHistoryRepository.deleteById(id);
    }
}
