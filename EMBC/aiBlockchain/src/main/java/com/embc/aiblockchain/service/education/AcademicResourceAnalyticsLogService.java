package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsLog;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsLogService {
    @Autowired
    private AcademicResourceAnalyticsLogRepository academicResourceAnalyticsLogRepository;

    @Autowired
    private AcademicResourceAnalyticsLogMapper academicResourceAnalyticsLogMapper;

    @Transactional
    public AcademicResourceAnalyticsLogDTO createAcademicResourceAnalyticsLog(AcademicResourceAnalyticsLogDTO logDTO) {
        AcademicResourceAnalyticsLog log = academicResourceAnalyticsLogMapper.toEntity(logDTO);
        AcademicResourceAnalyticsLog savedLog = academicResourceAnalyticsLogRepository.save(log);
        return academicResourceAnalyticsLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsLogDTO getAcademicResourceAnalyticsLogById(Long id) {
        return academicResourceAnalyticsLogRepository.findById(id)
                .map(academicResourceAnalyticsLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsLogDTO> getAcademicResourceAnalyticsLogsByResourceType(String resourceType) {
        return academicResourceAnalyticsLogRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsLogDTO updateAcademicResourceAnalyticsLog(Long id, AcademicResourceAnalyticsLogDTO logDTO) {
        AcademicResourceAnalyticsLog existingLog = academicResourceAnalyticsLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics log not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsLog updatedLog = academicResourceAnalyticsLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceAnalyticsLog savedLog = academicResourceAnalyticsLogRepository.save(updatedLog);
        return academicResourceAnalyticsLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsLog(Long id) {
        if (!academicResourceAnalyticsLogRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsLogRepository.deleteById(id);
    }
}
