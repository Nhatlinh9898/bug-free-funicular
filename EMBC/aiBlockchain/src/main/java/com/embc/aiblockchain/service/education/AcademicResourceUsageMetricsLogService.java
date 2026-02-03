package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageMetricsLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsLog;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageMetricsLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageMetricsLogService {
    @Autowired
    private AcademicResourceUsageMetricsLogRepository academicResourceUsageMetricsLogRepository;

    @Autowired
    private AcademicResourceUsageMetricsLogMapper academicResourceUsageMetricsLogMapper;

    @Transactional
    public AcademicResourceUsageMetricsLogDTO createAcademicResourceUsageMetricsLog(AcademicResourceUsageMetricsLogDTO logDTO) {
        AcademicResourceUsageMetricsLog log = academicResourceUsageMetricsLogMapper.toEntity(logDTO);
        AcademicResourceUsageMetricsLog savedLog = academicResourceUsageMetricsLogRepository.save(log);
        return academicResourceUsageMetricsLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageMetricsLogDTO getAcademicResourceUsageMetricsLogById(Long id) {
        return academicResourceUsageMetricsLogRepository.findById(id)
                .map(academicResourceUsageMetricsLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageMetricsLogDTO> getAcademicResourceUsageMetricsLogsByResourceType(String resourceType) {
        return academicResourceUsageMetricsLogRepository.findByResourceType(resourceType)
                .map(academicResourceUsageMetricsLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageMetricsLogDTO updateAcademicResourceUsageMetricsLog(Long id, AcademicResourceUsageMetricsLogDTO logDTO) {
        AcademicResourceUsageMetricsLog existingLog = academicResourceUsageMetricsLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics log not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageMetricsLog updatedLog = academicResourceUsageMetricsLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceUsageMetricsLog savedLog = academicResourceUsageMetricsLogRepository.save(updatedLog);
        return academicResourceUsageMetricsLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceUsageMetricsLog(Long id) {
        if (!academicResourceUsageMetricsLogRepository.existsById(id)) {
            throw new EducationException("Academic resource usage metrics log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageMetricsLogRepository.deleteById(id);
    }
}
