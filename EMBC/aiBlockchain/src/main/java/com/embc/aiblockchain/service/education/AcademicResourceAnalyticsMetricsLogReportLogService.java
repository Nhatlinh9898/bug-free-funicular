package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsLogReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsMetricsLogReportLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsLogReportLog;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsMetricsLogReportLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsMetricsLogReportLogService {
    @Autowired
    private AcademicResourceAnalyticsMetricsLogReportLogRepository academicResourceAnalyticsMetricsLogReportLogRepository;

    @Autowired
    private AcademicResourceAnalyticsMetricsLogReportLogMapper academicResourceAnalyticsMetricsLogReportLogMapper;

    @Transactional
    public AcademicResourceAnalyticsMetricsLogReportLogDTO createAcademicResourceAnalyticsMetricsLogReportLog(AcademicResourceAnalyticsMetricsLogReportLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsLogReportLog log = academicResourceAnalyticsMetricsLogReportLogMapper.toEntity(logDTO);
        AcademicResourceAnalyticsMetricsLogReportLog savedLog = academicResourceAnalyticsMetricsLogReportLogRepository.save(log);
        return academicResourceAnalyticsMetricsLogReportLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsMetricsLogReportLogDTO getAcademicResourceAnalyticsMetricsLogReportLogById(Long id) {
        return academicResourceAnalyticsMetricsLogReportLogRepository.findById(id)
                .map(academicResourceAnalyticsMetricsLogReportLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics log report log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsMetricsLogReportLogDTO> getAcademicResourceAnalyticsMetricsLogReportLogsByResourceType(String resourceType) {
        return academicResourceAnalyticsMetricsLogReportLogRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsMetricsLogReportLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsMetricsLogReportLogDTO updateAcademicResourceAnalyticsMetricsLogReportLog(Long id, AcademicResourceAnalyticsMetricsLogReportLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsLogReportLog existingLog = academicResourceAnalyticsMetricsLogReportLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics log report log not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsMetricsLogReportLog updatedLog = academicResourceAnalyticsMetricsLogReportLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceAnalyticsMetricsLogReportLog savedLog = academicResourceAnalyticsMetricsLogReportLogRepository.save(updatedLog);
        return academicResourceAnalyticsMetricsLogReportLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsMetricsLogReportLog(Long id) {
        if (!academicResourceAnalyticsMetricsLogReportLogRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics metrics log report log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsMetricsLogReportLogRepository.deleteById(id);
    }
}
