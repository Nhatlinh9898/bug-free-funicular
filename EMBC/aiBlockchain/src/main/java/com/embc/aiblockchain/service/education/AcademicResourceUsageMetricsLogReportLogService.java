package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsLogReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageMetricsLogReportLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsLogReportLog;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageMetricsLogReportLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageMetricsLogReportLogService {
    @Autowired
    private AcademicResourceUsageMetricsLogReportLogRepository academicResourceUsageMetricsLogReportLogRepository;

    @Autowired
    private AcademicResourceUsageMetricsLogReportLogMapper academicResourceUsageMetricsLogReportLogMapper;

    @Transactional
    public AcademicResourceUsageMetricsLogReportLogDTO createAcademicResourceUsageMetricsLogReportLog(AcademicResourceUsageMetricsLogReportLogDTO logDTO) {
        AcademicResourceUsageMetricsLogReportLog log = academicResourceUsageMetricsLogReportLogMapper.toEntity(logDTO);
        AcademicResourceUsageMetricsLogReportLog savedLog = academicResourceUsageMetricsLogReportLogRepository.save(log);
        return academicResourceUsageMetricsLogReportLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageMetricsLogReportLogDTO getAcademicResourceUsageMetricsLogReportLogById(Long id) {
        return academicResourceUsageMetricsLogReportLogRepository.findById(id)
                .map(academicResourceUsageMetricsLogReportLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics log report log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageMetricsLogReportLogDTO> getAcademicResourceUsageMetricsLogReportLogsByResourceType(String resourceType) {
        return academicResourceUsageMetricsLogReportLogRepository.findByResourceType(resourceType)
                .map(academicResourceUsageMetricsLogReportLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageMetricsLogReportLogDTO updateAcademicResourceUsageMetricsLogReportLog(Long id, AcademicResourceUsageMetricsLogReportLogDTO logDTO) {
        AcademicResourceUsageMetricsLogReportLog existingLog = academicResourceUsageMetricsLogReportLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics log report log not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageMetricsLogReportLog updatedLog = academicResourceUsageMetricsLogReportLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceUsageMetricsLogReportLog savedLog = academicResourceUsageMetricsLogReportLogRepository.save(updatedLog);
        return academicResourceUsageMetricsLogReportLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceUsageMetricsLogReportLog(Long id) {
        if (!academicResourceUsageMetricsLogReportLogRepository.existsById(id)) {
            throw new EducationException("Academic resource usage metrics log report log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageMetricsLogReportLogRepository.deleteById(id);
    }
}
