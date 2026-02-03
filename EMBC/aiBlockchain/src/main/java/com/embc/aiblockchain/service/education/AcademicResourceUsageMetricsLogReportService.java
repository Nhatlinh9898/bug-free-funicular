package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageMetricsLogReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsLogReport;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageMetricsLogReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageMetricsLogReportService {
    @Autowired
    private AcademicResourceUsageMetricsLogReportRepository academicResourceUsageMetricsLogReportRepository;

    @Autowired
    private AcademicResourceUsageMetricsLogReportMapper academicResourceUsageMetricsLogReportMapper;

    @Transactional
    public AcademicResourceUsageMetricsLogReportDTO createAcademicResourceUsageMetricsLogReport(AcademicResourceUsageMetricsLogReportDTO reportDTO) {
        AcademicResourceUsageMetricsLogReport report = academicResourceUsageMetricsLogReportMapper.toEntity(reportDTO);
        AcademicResourceUsageMetricsLogReport savedReport = academicResourceUsageMetricsLogReportRepository.save(report);
        return academicResourceUsageMetricsLogReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageMetricsLogReportDTO getAcademicResourceUsageMetricsLogReportById(Long id) {
        return academicResourceUsageMetricsLogReportRepository.findById(id)
                .map(academicResourceUsageMetricsLogReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics log report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageMetricsLogReportDTO> getAcademicResourceUsageMetricsLogReportsByResourceType(String resourceType) {
        return academicResourceUsageMetricsLogReportRepository.findByResourceType(resourceType)
                .map(academicResourceUsageMetricsLogReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageMetricsLogReportDTO updateAcademicResourceUsageMetricsLogReport(Long id, AcademicResourceUsageMetricsLogReportDTO reportDTO) {
        AcademicResourceUsageMetricsLogReport existingReport = academicResourceUsageMetricsLogReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics log report not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageMetricsLogReport updatedReport = academicResourceUsageMetricsLogReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceUsageMetricsLogReport savedReport = academicResourceUsageMetricsLogReportRepository.save(updatedReport);
        return academicResourceUsageMetricsLogReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceUsageMetricsLogReport(Long id) {
        if (!academicResourceUsageMetricsLogReportRepository.existsById(id)) {
            throw new EducationException("Academic resource usage metrics log report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageMetricsLogReportRepository.deleteById(id);
    }
}
