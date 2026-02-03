package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessMetricsLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsLog;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessMetricsLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessMetricsLogService {
    @Autowired
    private AcademicResourceAccessMetricsLogRepository academicResourceAccessMetricsLogRepository;

    @Autowired
    private AcademicResourceAccessMetricsLogMapper academicResourceAccessMetricsLogMapper;

    @Transactional
    public AcademicResourceAccessMetricsLogDTO createAcademicResourceAccessMetricsLog(AcademicResourceAccessMetricsLogDTO logDTO) {
        AcademicResourceAccessMetricsLog log = academicResourceAccessMetricsLogMapper.toEntity(logDTO);
        AcademicResourceAccessMetricsLog savedLog = academicResourceAccessMetricsLogRepository.save(log);
        return academicResourceAccessMetricsLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessMetricsLogDTO getAcademicResourceAccessMetricsLogById(Long id) {
        return academicResourceAccessMetricsLogRepository.findById(id)
                .map(academicResourceAccessMetricsLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access metrics log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessMetricsLogDTO> getAcademicResourceAccessMetricsLogsByResourceType(String resourceType) {
        return academicResourceAccessMetricsLogRepository.findByResourceType(resourceType)
                .map(academicResourceAccessMetricsLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessMetricsLogDTO updateAcademicResourceAccessMetricsLog(Long id, AcademicResourceAccessMetricsLogDTO logDTO) {
        AcademicResourceAccessMetricsLog existingLog = academicResourceAccessMetricsLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access metrics log not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessMetricsLog updatedLog = academicResourceAccessMetricsLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceAccessMetricsLog savedLog = academicResourceAccessMetricsLogRepository.save(updatedLog);
        return academicResourceAccessMetricsLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceAccessMetricsLog(Long id) {
        if (!academicResourceAccessMetricsLogRepository.existsById(id)) {
            throw new EducationException("Academic resource access metrics log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessMetricsLogRepository.deleteById(id);
    }
}
