package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsMetricsLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsLog;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsMetricsLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsMetricsLogService {
    @Autowired
    private AcademicResourceAnalyticsMetricsLogRepository academicResourceAnalyticsMetricsLogRepository;

    @Autowired
    private AcademicResourceAnalyticsMetricsLogMapper academicResourceAnalyticsMetricsLogMapper;

    @Transactional
    public AcademicResourceAnalyticsMetricsLogDTO createAcademicResourceAnalyticsMetricsLog(AcademicResourceAnalyticsMetricsLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsLog log = academicResourceAnalyticsMetricsLogMapper.toEntity(logDTO);
        AcademicResourceAnalyticsMetricsLog savedLog = academicResourceAnalyticsMetricsLogRepository.save(log);
        return academicResourceAnalyticsMetricsLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsMetricsLogDTO getAcademicResourceAnalyticsMetricsLogById(Long id) {
        return academicResourceAnalyticsMetricsLogRepository.findById(id)
                .map(academicResourceAnalyticsMetricsLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsMetricsLogDTO> getAcademicResourceAnalyticsMetricsLogsByResourceType(String resourceType) {
        return academicResourceAnalyticsMetricsLogRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsMetricsLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsMetricsLogDTO updateAcademicResourceAnalyticsMetricsLog(Long id, AcademicResourceAnalyticsMetricsLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsLog existingLog = academicResourceAnalyticsMetricsLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics log not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsMetricsLog updatedLog = academicResourceAnalyticsMetricsLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceAnalyticsMetricsLog savedLog = academicResourceAnalyticsMetricsLogRepository.save(updatedLog);
        return academicResourceAnalyticsMetricsLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsMetricsLog(Long id) {
        if (!academicResourceAnalyticsMetricsLogRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics metrics log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsMetricsLogRepository.deleteById(id);
    }
}
