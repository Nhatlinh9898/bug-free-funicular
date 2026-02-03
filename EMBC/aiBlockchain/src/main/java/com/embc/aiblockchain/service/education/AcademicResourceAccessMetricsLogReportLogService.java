package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsLogReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessMetricsLogReportLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsLogReportLog;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessMetricsLogReportLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessMetricsLogReportLogService {
    @Autowired
    private AcademicResourceAccessMetricsLogReportLogRepository academicResourceAccessMetricsLogReportLogRepository;

    @Autowired
    private AcademicResourceAccessMetricsLogReportLogMapper academicResourceAccessMetricsLogReportLogMapper;

    @Transactional
    public AcademicResourceAccessMetricsLogReportLogDTO createAcademicResourceAccessMetricsLogReportLog(AcademicResourceAccessMetricsLogReportLogDTO logDTO) {
        AcademicResourceAccessMetricsLogReportLog log = academicResourceAccessMetricsLogReportLogMapper.toEntity(logDTO);
        AcademicResourceAccessMetricsLogReportLog savedLog = academicResourceAccessMetricsLogReportLogRepository.save(log);
        return academicResourceAccessMetricsLogReportLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessMetricsLogReportLogDTO getAcademicResourceAccessMetricsLogReportLogById(Long id) {
        return academicResourceAccessMetricsLogReportLogRepository.findById(id)
                .map(academicResourceAccessMetricsLogReportLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access metrics log report log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessMetricsLogReportLogDTO> getAcademicResourceAccessMetricsLogReportLogsByResourceType(String resourceType) {
        return academicResourceAccessMetricsLogReportLogRepository.findByResourceType(resourceType)
                .map(academicResourceAccessMetricsLogReportLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessMetricsLogReportLogDTO updateAcademicResourceAccessMetricsLogReportLog(Long id, AcademicResourceAccessMetricsLogReportLogDTO logDTO) {
        AcademicResourceAccessMetricsLogReportLog existingLog = academicResourceAccessMetricsLogReportLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access metrics log report log not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessMetricsLogReportLog updatedLog = academicResourceAccessMetricsLogReportLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceAccessMetricsLogReportLog savedLog = academicResourceAccessMetricsLogReportLogRepository.save(updatedLog);
        return academicResourceAccessMetricsLogReportLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceAccessMetricsLogReportLog(Long id) {
        if (!academicResourceAccessMetricsLogReportLogRepository.existsById(id)) {
            throw new EducationException("Academic resource access metrics log report log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessMetricsLogReportLogRepository.deleteById(id);
    }
}
