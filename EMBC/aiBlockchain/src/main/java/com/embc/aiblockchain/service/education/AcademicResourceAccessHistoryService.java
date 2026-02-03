package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessHistoryDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessHistoryMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessHistory;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessHistoryService {
    @Autowired
    private AcademicResourceAccessHistoryRepository academicResourceAccessHistoryRepository;

    @Autowired
    private AcademicResourceAccessHistoryMapper academicResourceAccessHistoryMapper;

    @Transactional
    public AcademicResourceAccessHistoryDTO createAcademicResourceAccessHistory(AcademicResourceAccessHistoryDTO historyDTO) {
        AcademicResourceAccessHistory history = academicResourceAccessHistoryMapper.toEntity(historyDTO);
        AcademicResourceAccessHistory savedHistory = academicResourceAccessHistoryRepository.save(history);
        return academicResourceAccessHistoryMapper.toDto(savedHistory);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessHistoryDTO getAcademicResourceAccessHistoryById(Long id) {
        return academicResourceAccessHistoryRepository.findById(id)
                .map(academicResourceAccessHistoryMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access history not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessHistoryDTO> getAcademicResourceAccessHistoriesByStudentId(Long studentId) {
        return academicResourceAccessHistoryRepository.findByStudentId(studentId)
                .map(academicResourceAccessHistoryMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessHistoryDTO updateAcademicResourceAccessHistory(Long id, AcademicResourceAccessHistoryDTO historyDTO) {
        AcademicResourceAccessHistory existingHistory = academicResourceAccessHistoryRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access history not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessHistory updatedHistory = academicResourceAccessHistoryMapper.toEntity(historyDTO);
        updatedHistory.setId(id);
        
        AcademicResourceAccessHistory savedHistory = academicResourceAccessHistoryRepository.save(updatedHistory);
        return academicResourceAccessHistoryMapper.toDto(savedHistory);
    }

    @Transactional
    public void deleteAcademicResourceAccessHistory(Long id) {
        if (!academicResourceAccessHistoryRepository.existsById(id)) {
            throw new EducationException("Academic resource access history not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessHistoryRepository.deleteById(id);
    }
}
