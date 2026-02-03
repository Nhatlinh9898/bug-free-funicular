package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessMetricsReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsReport;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessMetricsReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessMetricsReportService {
    @Autowired
    private AcademicResourceAccessMetricsReportRepository academicResourceAccessMetricsReportRepository;

    @Autowired
    private AcademicResourceAccessMetricsReportMapper academicResourceAccessMetricsReportMapper;

    @Transactional
    public AcademicResourceAccessMetricsReportDTO createAcademicResourceAccessMetricsReport(AcademicResourceAccessMetricsReportDTO reportDTO) {
        AcademicResourceAccessMetricsReport report = academicResourceAccessMetricsReportMapper.toEntity(reportDTO);
        AcademicResourceAccessMetricsReport savedReport = academicResourceAccessMetricsReportRepository.save(report);
        return academicResourceAccessMetricsReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessMetricsReportDTO getAcademicResourceAccessMetricsReportById(Long id) {
        return academicResourceAccessMetricsReportRepository.findById(id)
                .map(academicResourceAccessMetricsReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access metrics report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessMetricsReportDTO> getAcademicResourceAccessMetricsReportsByResourceType(String resourceType) {
        return academicResourceAccessMetricsReportRepository.findByResourceType(resourceType)
                .map(academicResourceAccessMetricsReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessMetricsReportDTO updateAcademicResourceAccessMetricsReport(Long id, AcademicResourceAccessMetricsReportDTO reportDTO) {
        AcademicResourceAccessMetricsReport existingReport = academicResourceAccessMetricsReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access metrics report not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessMetricsReport updatedReport = academicResourceAccessMetricsReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceAccessMetricsReport savedReport = academicResourceAccessMetricsReportRepository.save(updatedReport);
        return academicResourceAccessMetricsReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceAccessMetricsReport(Long id) {
        if (!academicResourceAccessMetricsReportRepository.existsById(id)) {
            throw new EducationException("Academic resource access metrics report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessMetricsReportRepository.deleteById(id);
    }
}
