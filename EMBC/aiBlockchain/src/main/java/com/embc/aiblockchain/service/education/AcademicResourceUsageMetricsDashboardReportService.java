package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsDashboardReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageMetricsDashboardReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsDashboardReport;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageMetricsDashboardReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageMetricsDashboardReportService {
    @Autowired
    private AcademicResourceUsageMetricsDashboardReportRepository academicResourceUsageMetricsDashboardReportRepository;

    @Autowired
    private AcademicResourceUsageMetricsDashboardReportMapper academicResourceUsageMetricsDashboardReportMapper;

    @Transactional
    public AcademicResourceUsageMetricsDashboardReportDTO createAcademicResourceUsageMetricsDashboardReport(AcademicResourceUsageMetricsDashboardReportDTO reportDTO) {
        AcademicResourceUsageMetricsDashboardReport report = academicResourceUsageMetricsDashboardReportMapper.toEntity(reportDTO);
        AcademicResourceUsageMetricsDashboardReport savedReport = academicResourceUsageMetricsDashboardReportRepository.save(report);
        return academicResourceUsageMetricsDashboardReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageMetricsDashboardReportDTO getAcademicResourceUsageMetricsDashboardReportById(Long id) {
        return academicResourceUsageMetricsDashboardReportRepository.findById(id)
                .map(academicResourceUsageMetricsDashboardReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics dashboard report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageMetricsDashboardReportDTO> getAcademicResourceUsageMetricsDashboardReportsByResourceType(String resourceType) {
        return academicResourceUsageMetricsDashboardReportRepository.findByResourceType(resourceType)
                .map(academicResourceUsageMetricsDashboardReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageMetricsDashboardReportDTO updateAcademicResourceUsageMetricsDashboardReport(Long id, AcademicResourceUsageMetricsDashboardReportDTO reportDTO) {
        AcademicResourceUsageMetricsDashboardReport existingReport = academicResourceUsageMetricsDashboardReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics dashboard report not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageMetricsDashboardReport updatedReport = academicResourceUsageMetricsDashboardReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceUsageMetricsDashboardReport savedReport = academicResourceUsageMetricsDashboardReportRepository.save(updatedReport);
        return academicResourceUsageMetricsDashboardReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceUsageMetricsDashboardReport(Long id) {
        if (!academicResourceUsageMetricsDashboardReportRepository.existsById(id)) {
            throw new EducationException("Academic resource usage metrics dashboard report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageMetricsDashboardReportRepository.deleteById(id);
    }
}
