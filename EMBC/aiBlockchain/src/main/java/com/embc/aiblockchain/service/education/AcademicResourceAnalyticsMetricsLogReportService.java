package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsMetricsLogReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsLogReport;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsMetricsLogReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsMetricsLogReportService {
    @Autowired
    private AcademicResourceAnalyticsMetricsLogReportRepository academicResourceAnalyticsMetricsLogReportRepository;

    @Autowired
    private AcademicResourceAnalyticsMetricsLogReportMapper academicResourceAnalyticsMetricsLogReportMapper;

    @Transactional
    public AcademicResourceAnalyticsMetricsLogReportDTO createAcademicResourceAnalyticsMetricsLogReport(AcademicResourceAnalyticsMetricsLogReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsLogReport report = academicResourceAnalyticsMetricsLogReportMapper.toEntity(reportDTO);
        AcademicResourceAnalyticsMetricsLogReport savedReport = academicResourceAnalyticsMetricsLogReportRepository.save(report);
        return academicResourceAnalyticsMetricsLogReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsMetricsLogReportDTO getAcademicResourceAnalyticsMetricsLogReportById(Long id) {
        return academicResourceAnalyticsMetricsLogReportRepository.findById(id)
                .map(academicResourceAnalyticsMetricsLogReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics log report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsMetricsLogReportDTO> getAcademicResourceAnalyticsMetricsLogReportsByResourceType(String resourceType) {
        return academicResourceAnalyticsMetricsLogReportRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsMetricsLogReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsMetricsLogReportDTO updateAcademicResourceAnalyticsMetricsLogReport(Long id, AcademicResourceAnalyticsMetricsLogReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsLogReport existingReport = academicResourceAnalyticsMetricsLogReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics log report not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsMetricsLogReport updatedReport = academicResourceAnalyticsMetricsLogReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceAnalyticsMetricsLogReport savedReport = academicResourceAnalyticsMetricsLogReportRepository.save(updatedReport);
        return academicResourceAnalyticsMetricsLogReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsMetricsLogReport(Long id) {
        if (!academicResourceAnalyticsMetricsLogReportRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics metrics log report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsMetricsLogReportRepository.deleteById(id);
    }
}
