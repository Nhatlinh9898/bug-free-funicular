package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsDashboardReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsMetricsDashboardReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetricsDashboardReport;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsMetricsDashboardReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsMetricsDashboardReportService {
    @Autowired
    private AcademicResourceAnalyticsMetricsDashboardReportRepository academicResourceAnalyticsMetricsDashboardReportRepository;

    @Autowired
    private AcademicResourceAnalyticsMetricsDashboardReportMapper academicResourceAnalyticsMetricsDashboardReportMapper;

    @Transactional
    public AcademicResourceAnalyticsMetricsDashboardReportDTO createAcademicResourceAnalyticsMetricsDashboardReport(AcademicResourceAnalyticsMetricsDashboardReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsDashboardReport report = academicResourceAnalyticsMetricsDashboardReportMapper.toEntity(reportDTO);
        AcademicResourceAnalyticsMetricsDashboardReport savedReport = academicResourceAnalyticsMetricsDashboardReportRepository.save(report);
        return academicResourceAnalyticsMetricsDashboardReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsMetricsDashboardReportDTO getAcademicResourceAnalyticsMetricsDashboardReportById(Long id) {
        return academicResourceAnalyticsMetricsDashboardReportRepository.findById(id)
                .map(academicResourceAnalyticsMetricsDashboardReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics dashboard report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsMetricsDashboardReportDTO> getAcademicResourceAnalyticsMetricsDashboardReportsByResourceType(String resourceType) {
        return academicResourceAnalyticsMetricsDashboardReportRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsMetricsDashboardReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsMetricsDashboardReportDTO updateAcademicResourceAnalyticsMetricsDashboardReport(Long id, AcademicResourceAnalyticsMetricsDashboardReportDTO reportDTO) {
        AcademicResourceAnalyticsMetricsDashboardReport existingReport = academicResourceAnalyticsMetricsDashboardReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics dashboard report not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsMetricsDashboardReport updatedReport = academicResourceAnalyticsMetricsDashboardReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceAnalyticsMetricsDashboardReport savedReport = academicResourceAnalyticsMetricsDashboardReportRepository.save(updatedReport);
        return academicResourceAnalyticsMetricsDashboardReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsMetricsDashboardReport(Long id) {
        if (!academicResourceAnalyticsMetricsDashboardReportRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics metrics dashboard report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsMetricsDashboardReportRepository.deleteById(id);
    }
}
