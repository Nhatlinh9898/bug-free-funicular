package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageMetricsReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageMetricsReport;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageMetricsReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageMetricsReportService {
    @Autowired
    private AcademicResourceUsageMetricsReportRepository academicResourceUsageMetricsReportRepository;

    @Autowired
    private AcademicResourceUsageMetricsReportMapper academicResourceUsageMetricsReportMapper;

    @Transactional
    public AcademicResourceUsageMetricsReportDTO createAcademicResourceUsageMetricsReport(AcademicResourceUsageMetricsReportDTO reportDTO) {
        AcademicResourceUsageMetricsReport report = academicResourceUsageMetricsReportMapper.toEntity(reportDTO);
        AcademicResourceUsageMetricsReport savedReport = academicResourceUsageMetricsReportRepository.save(report);
        return academicResourceUsageMetricsReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageMetricsReportDTO getAcademicResourceUsageMetricsReportById(Long id) {
        return academicResourceUsageMetricsReportRepository.findById(id)
                .map(academicResourceUsageMetricsReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageMetricsReportDTO> getAcademicResourceUsageMetricsReportsByResourceType(String resourceType) {
        return academicResourceUsageMetricsReportRepository.findByResourceType(resourceType)
                .map(academicResourceUsageMetricsReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageMetricsReportDTO updateAcademicResourceUsageMetricsReport(Long id, AcademicResourceUsageMetricsReportDTO reportDTO) {
        AcademicResourceUsageMetricsReport existingReport = academicResourceUsageMetricsReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics report not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageMetricsReport updatedReport = academicResourceUsageMetricsReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceUsageMetricsReport savedReport = academicResourceUsageMetricsReportRepository.save(updatedReport);
        return academicResourceUsageMetricsReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceUsageMetricsReport(Long id) {
        if (!academicResourceUsageMetricsReportRepository.existsById(id)) {
            throw new EducationException("Academic resource usage metrics report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageMetricsReportRepository.deleteById(id);
    }
}
