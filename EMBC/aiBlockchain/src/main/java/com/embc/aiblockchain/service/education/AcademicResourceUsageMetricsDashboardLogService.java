package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsDashboardLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageMetricsDashboardLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsDashboardLog;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageMetricsDashboardLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageMetricsDashboardLogService {
    @Autowired
    private AcademicResourceUsageMetricsDashboardLogRepository academicResourceUsageMetricsDashboardLogRepository;

    @Autowired
    private AcademicResourceUsageMetricsDashboardLogMapper academicResourceUsageMetricsDashboardLogMapper;

    @Transactional
    public AcademicResourceUsageMetricsDashboardLogDTO createAcademicResourceUsageMetricsDashboardLog(AcademicResourceUsageMetricsDashboardLogDTO logDTO) {
        AcademicResourceUsageMetricsDashboardLog log = academicResourceUsageMetricsDashboardLogMapper.toEntity(logDTO);
        AcademicResourceUsageMetricsDashboardLog savedLog = academicResourceUsageMetricsDashboardLogRepository.save(log);
        return academicResourceUsageMetricsDashboardLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageMetricsDashboardLogDTO getAcademicResourceUsageMetricsDashboardLogById(Long id) {
        return academicResourceUsageMetricsDashboardLogRepository.findById(id)
                .map(academicResourceUsageMetricsDashboardLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics dashboard log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageMetricsDashboardLogDTO> getAcademicResourceUsageMetricsDashboardLogsByResourceType(String resourceType) {
        return academicResourceUsageMetricsDashboardLogRepository.findByResourceType(resourceType)
                .map(academicResourceUsageMetricsDashboardLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageMetricsDashboardLogDTO updateAcademicResourceUsageMetricsDashboardLog(Long id, AcademicResourceUsageMetricsDashboardLogDTO logDTO) {
        AcademicResourceUsageMetricsDashboardLog existingLog = academicResourceUsageMetricsDashboardLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics dashboard log not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageMetricsDashboardLog updatedLog = academicResourceUsageMetricsDashboardLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceUsageMetricsDashboardLog savedLog = academicResourceUsageMetricsDashboardLogRepository.save(updatedLog);
        return academicResourceUsageMetricsDashboardLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceUsageMetricsDashboardLog(Long id) {
        if (!academicResourceUsageMetricsDashboardLogRepository.existsById(id)) {
            throw new EducationException("Academic resource usage metrics dashboard log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageMetricsDashboardLogRepository.deleteById(id);
    }
}
