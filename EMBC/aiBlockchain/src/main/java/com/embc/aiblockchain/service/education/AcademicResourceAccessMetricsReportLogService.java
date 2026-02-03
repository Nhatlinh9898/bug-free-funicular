package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsReportLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessMetricsReportLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsReportLog;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessMetricsReportLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessMetricsReportLogService {
    @Autowired
    private AcademicResourceAccessMetricsReportLogRepository academicResourceAccessMetricsReportLogRepository;

    @Autowired
    private AcademicResourceAccessMetricsReportLogMapper academicResourceAccessMetricsReportLogMapper;

    @Transactional
    public AcademicResourceAccessMetricsReportLogDTO createAcademicResourceAccessMetricsReportLog(AcademicResourceAccessMetricsReportLogDTO logDTO) {
        AcademicResourceAccessMetricsReportLog log = academicResourceAccessMetricsReportLogMapper.toEntity(logDTO);
        AcademicResourceAccessMetricsReportLog savedLog = academicResourceAccessMetricsReportLogRepository.save(log);
        return academicResourceAccessMetricsReportLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessMetricsReportLogDTO getAcademicResourceAccessMetricsReportLogById(Long id) {
        return academicResourceAccessMetricsReportLogRepository.findById(id)
                .map(academicResourceAccessMetricsReportLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access metrics report log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessMetricsReportLogDTO> getAcademicResourceAccessMetricsReportLogsByResourceType(String resourceType) {
        return academicResourceAccessMetricsReportLogRepository.findByResourceType(resourceType)
                .map(academicResourceAccessMetricsReportLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessMetricsReportLogDTO updateAcademicResourceAccessMetricsReportLog(Long id, AcademicResourceAccessMetricsReportLogDTO logDTO) {
        AcademicResourceAccessMetricsReportLog existingLog = academicResourceAccessMetricsReportLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access metrics report log not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessMetricsReportLog updatedLog = academicResourceAccessMetricsReportLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceAccessMetricsReportLog savedLog = academicResourceAccessMetricsReportLogRepository.save(updatedLog);
        return academicResourceAccessMetricsReportLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceAccessMetricsReportLog(Long id) {
        if (!academicResourceAccessMetricsReportLogRepository.existsById(id)) {
            throw new EducationException("Academic resource access metrics report log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessMetricsReportLogRepository.deleteById(id);
    }
}
