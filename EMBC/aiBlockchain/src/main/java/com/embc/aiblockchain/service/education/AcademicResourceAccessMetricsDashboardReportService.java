package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsDashboardReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessMetricsDashboardReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsDashboardReport;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessMetricsDashboardReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessMetricsDashboardReportService {
    @Autowired
    private AcademicResourceAccessMetricsDashboardReportRepository academicResourceAccessMetricsDashboardReportRepository;

    @Autowired
    private AcademicResourceAccessMetricsDashboardReportMapper academicResourceAccessMetricsDashboardReportMapper;

    @Transactional
    public AcademicResourceAccessMetricsDashboardReportDTO createAcademicResourceAccessMetricsDashboardReport(AcademicResourceAccessMetricsDashboardReportDTO reportDTO) {
        AcademicResourceAccessMetricsDashboardReport report = academicResourceAccessMetricsDashboardReportMapper.toEntity(reportDTO);
        AcademicResourceAccessMetricsDashboardReport savedReport = academicResourceAccessMetricsDashboardReportRepository.save(report);
        return academicResourceAccessMetricsDashboardReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessMetricsDashboardReportDTO getAcademicResourceAccessMetricsDashboardReportById(Long id) {
        return academicResourceAccessMetricsDashboardReportRepository.findById(id)
                .map(academicResourceAccessMetricsDashboardReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access metrics dashboard report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessMetricsDashboardReportDTO> getAcademicResourceAccessMetricsDashboardReportsByResourceType(String resourceType) {
        return academicResourceAccessMetricsDashboardReportRepository.findByResourceType(resourceType)
                .map(academicResourceAccessMetricsDashboardReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessMetricsDashboardReportDTO updateAcademicResourceAccessMetricsDashboardReport(Long id, AcademicResourceAccessMetricsDashboardReportDTO reportDTO) {
        AcademicResourceAccessMetricsDashboardReport existingReport = academicResourceAccessMetricsDashboardReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access metrics dashboard report not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessMetricsDashboardReport updatedReport = academicResourceAccessMetricsDashboardReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceAccessMetricsDashboardReport savedReport = academicResourceAccessMetricsDashboardReportRepository.save(updatedReport);
        return academicResourceAccessMetricsDashboardReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceAccessMetricsDashboardReport(Long id) {
        if (!academicResourceAccessMetricsDashboardReportRepository.existsById(id)) {
            throw new EducationException("Academic resource access metrics dashboard report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessMetricsDashboardReportRepository.deleteById(id);
    }
}
