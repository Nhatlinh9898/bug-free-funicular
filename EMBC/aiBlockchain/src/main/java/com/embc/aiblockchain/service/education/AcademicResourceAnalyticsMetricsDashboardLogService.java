package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsDashboardLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsMetricsDashboardLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsDashboardLog;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsMetricsDashboardLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsMetricsDashboardLogService {
    @Autowired
    private AcademicResourceAnalyticsMetricsDashboardLogRepository academicResourceAnalyticsMetricsDashboardLogRepository;

    @Autowired
    private AcademicResourceAnalyticsMetricsDashboardLogMapper academicResourceAnalyticsMetricsDashboardLogMapper;

    @Transactional
    public AcademicResourceAnalyticsMetricsDashboardLogDTO createAcademicResourceAnalyticsMetricsDashboardLog(AcademicResourceAnalyticsMetricsDashboardLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsDashboardLog log = academicResourceAnalyticsMetricsDashboardLogMapper.toEntity(logDTO);
        AcademicResourceAnalyticsMetricsDashboardLog savedLog = academicResourceAnalyticsMetricsDashboardLogRepository.save(log);
        return academicResourceAnalyticsMetricsDashboardLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsMetricsDashboardLogDTO getAcademicResourceAnalyticsMetricsDashboardLogById(Long id) {
        return academicResourceAnalyticsMetricsDashboardLogRepository.findById(id)
                .map(academicResourceAnalyticsMetricsDashboardLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics dashboard log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsMetricsDashboardLogDTO> getAcademicResourceAnalyticsMetricsDashboardLogsByResourceType(String resourceType) {
        return academicResourceAnalyticsMetricsDashboardLogRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsMetricsDashboardLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsMetricsDashboardLogDTO updateAcademicResourceAnalyticsMetricsDashboardLog(Long id, AcademicResourceAnalyticsMetricsDashboardLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsDashboardLog existingLog = academicResourceAnalyticsMetricsDashboardLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics dashboard log not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsMetricsDashboardLog updatedLog = academicResourceAnalyticsMetricsDashboardLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceAnalyticsMetricsDashboardLog savedLog = academicResourceAnalyticsMetricsDashboardLogRepository.save(updatedLog);
        return academicResourceAnalyticsMetricsDashboardLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsMetricsDashboardLog(Long id) {
        if (!academicResourceAnalyticsMetricsDashboardLogRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics metrics dashboard log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsMetricsDashboardLogRepository.deleteById(id);
    }
}
