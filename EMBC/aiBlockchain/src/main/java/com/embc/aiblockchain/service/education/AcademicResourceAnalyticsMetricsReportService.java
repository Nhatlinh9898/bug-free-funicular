package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsMetricsReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsReport;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsMetricsReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsMetricsReportService {
    @Autowired
    private AcademicResourceAnalyticsMetricsReportRepository academicResourceAnalyticsMetricsReportRepository;

    @Autowired
    private AcademicResourceAnalyticsMetricsReportMapper academicResourceAnalyticsMetricsReportMapper;

    @Transactional
    public AcademicResourceAnalyticsMetricsReportDTO createAcademicResourceAnalyticsMetricsReport(AcademicResourceAnalyticsMetricsReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsReport report = academicResourceAnalyticsMetricsReportMapper.toEntity(reportDTO);
        AcademicResourceAnalyticsMetricsReport savedReport = academicResourceAnalyticsMetricsReportRepository.save(report);
        return academicResourceAnalyticsMetricsReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsMetricsReportDTO getAcademicResourceAnalyticsMetricsReportById(Long id) {
        return academicResourceAnalyticsMetricsReportRepository.findById(id)
                .map(academicResourceAnalyticsMetricsReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsMetricsReportDTO> getAcademicResourceAnalyticsMetricsReportsByResourceType(String resourceType) {
        return academicResourceAnalyticsMetricsReportRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsMetricsReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsMetricsReportDTO updateAcademicResourceAnalyticsMetricsReport(Long id, AcademicResourceAnalyticsMetricsReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsReport existingReport = academicResourceAnalyticsMetricsReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics report not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsMetricsReport updatedReport = academicResourceAnalyticsMetricsReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceAnalyticsMetricsReport savedReport = academicResourceAnalyticsMetricsReportRepository.save(updatedReport);
        return academicResourceAnalyticsMetricsReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsMetricsReport(Long id) {
        if (!academicResourceAnalyticsMetricsReportRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics metrics report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsMetricsReportRepository.deleteById(id);
    }
}
