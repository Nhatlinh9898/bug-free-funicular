package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageMetricsReportLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsReportLog;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageMetricsReportLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageMetricsReportLogService {
    @Autowired
    private AcademicResourceUsageMetricsReportLogRepository academicResourceUsageMetricsReportLogRepository;

    @Autowired
    private AcademicResourceUsageMetricsReportLogMapper academicResourceUsageMetricsReportLogMapper;

    @Transactional
    public AcademicResourceUsageMetricsReportLogDTO createAcademicResourceUsageMetricsReportLog(AcademicResourceUsageMetricsReportLogDTO logDTO) {
        AcademicResourceUsageMetricsReportLog log = academicResourceUsageMetricsReportLogMapper.toEntity(logDTO);
        AcademicResourceUsageMetricsReportLog savedLog = academicResourceUsageMetricsReportLogRepository.save(log);
        return academicResourceUsageMetricsReportLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageMetricsReportLogDTO getAcademicResourceUsageMetricsReportLogById(Long id) {
        return academicResourceUsageMetricsReportLogRepository.findById(id)
                .map(academicResourceUsageMetricsReportLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics report log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageMetricsReportLogDTO> getAcademicResourceUsageMetricsReportLogsByResourceType(String resourceType) {
        return academicResourceUsageMetricsReportLogRepository.findByResourceType(resourceType)
                .map(academicResourceUsageMetricsReportLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageMetricsReportLogDTO updateAcademicResourceUsageMetricsReportLog(Long id, AcademicResourceUsageMetricsReportLogDTO logDTO) {
        AcademicResourceUsageMetricsReportLog existingLog = academicResourceUsageMetricsReportLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics report log not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageMetricsReportLog updatedLog = academicResourceUsageMetricsReportLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceUsageMetricsReportLog savedLog = academicResourceUsageMetricsReportLogRepository.save(updatedLog);
        return academicResourceUsageMetricsReportLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceUsageMetricsReportLog(Long id) {
        if (!academicResourceUsageMetricsReportLogRepository.existsById(id)) {
            throw new EducationException("Academic resource usage metrics report log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageMetricsReportLogRepository.deleteById(id);
    }
}
