package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsDashboardLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessMetricsDashboardLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsDashboardLog;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessMetricsDashboardLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessMetricsDashboardLogService {
    @Autowired
    private AcademicResourceAccessMetricsDashboardLogRepository academicResourceAccessMetricsDashboardLogRepository;

    @Autowired
    private AcademicResourceAccessMetricsDashboardLogMapper academicResourceAccessMetricsDashboardLogMapper;

    @Transactional
    public AcademicResourceAccessMetricsDashboardLogDTO createAcademicResourceAccessMetricsDashboardLog(AcademicResourceAccessMetricsDashboardLogDTO logDTO) {
        AcademicResourceAccessMetricsDashboardLog log = academicResourceAccessMetricsDashboardLogMapper.toEntity(logDTO);
        AcademicResourceAccessMetricsDashboardLog savedLog = academicResourceAccessMetricsDashboardLogRepository.save(log);
        return academicResourceAccessMetricsDashboardLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessMetricsDashboardLogDTO getAcademicResourceAccessMetricsDashboardLogById(Long id) {
        return academicResourceAccessMetricsDashboardLogRepository.findById(id)
                .map(academicResourceAccessMetricsDashboardLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access metrics dashboard log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessMetricsDashboardLogDTO> getAcademicResourceAccessMetricsDashboardLogsByResourceType(String resourceType) {
        return academicResourceAccessMetricsDashboardLogRepository.findByResourceType(resourceType)
                .map(academicResourceAccessMetricsDashboardLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessMetricsDashboardLogDTO updateAcademicResourceAccessMetricsDashboardLog(Long id, AcademicResourceAccessMetricsDashboardLogDTO logDTO) {
        AcademicResourceAccessMetricsDashboardLog existingLog = academicResourceAccessMetricsDashboardLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access metrics dashboard log not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessMetricsDashboardLog updatedLog = academicResourceAccessMetricsDashboardLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceAccessMetricsDashboardLog savedLog = academicResourceAccessMetricsDashboardLogRepository.save(updatedLog);
        return academicResourceAccessMetricsDashboardLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceAccessMetricsDashboardLog(Long id) {
        if (!academicResourceAccessMetricsDashboardLogRepository.existsById(id)) {
            throw new EducationException("Academic resource access metrics dashboard log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessMetricsDashboardLogRepository.deleteById(id);
    }
}
