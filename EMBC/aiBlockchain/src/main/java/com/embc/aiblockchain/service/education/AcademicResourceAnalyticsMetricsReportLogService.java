package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsMetricsReportLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsReportLog;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsMetricsReportLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsMetricsReportLogService {
    @Autowired
    private AcademicResourceAnalyticsMetricsReportLogRepository academicResourceAnalyticsMetricsReportLogRepository;

    @Autowired
    private AcademicResourceAnalyticsMetricsReportLogMapper academicResourceAnalyticsMetricsReportLogMapper;

    @Transactional
    public AcademicResourceAnalyticsMetricsReportLogDTO createAcademicResourceAnalyticsMetricsReportLog(AcademicResourceAnalyticsMetricsReportLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsReportLog log = academicResourceAnalyticsMetricsReportLogMapper.toEntity(logDTO);
        AcademicResourceAnalyticsMetricsReportLog savedLog = academicResourceAnalyticsMetricsReportLogRepository.save(log);
        return academicResourceAnalyticsMetricsReportLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsMetricsReportLogDTO getAcademicResourceAnalyticsMetricsReportLogById(Long id) {
        return academicResourceAnalyticsMetricsReportLogRepository.findById(id)
                .map(academicResourceAnalyticsMetricsReportLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics report log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsMetricsReportLogDTO> getAcademicResourceAnalyticsMetricsReportLogsByResourceType(String resourceType) {
        return academicResourceAnalyticsMetricsReportLogRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsMetricsReportLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsMetricsReportLogDTO updateAcademicResourceAnalyticsMetricsReportLog(Long id, AcademicResourceAnalyticsMetricsReportLogDTO logDTO) {
        AcademicResourceAnalyticsMetricsReportLog existingLog = academicResourceAnalyticsMetricsReportLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics report log not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsMetricsReportLog updatedLog = academicResourceAnalyticsMetricsReportLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceAnalyticsMetricsReportLog savedLog = academicResourceAnalyticsMetricsReportLogRepository.save(updatedLog);
        return academicResourceAnalyticsMetricsReportLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsMetricsReportLog(Long id) {
        if (!academicResourceAnalyticsMetricsReportLogRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics metrics report log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsMetricsReportLogRepository.deleteById(id);
    }
}
