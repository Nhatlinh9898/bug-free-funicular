package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessMetricsLogReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessMetricsLogReport;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessMetricsLogReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessMetricsLogReportService {
    @Autowired
    private AcademicResourceAccessMetricsLogReportRepository academicResourceAccessMetricsLogReportRepository;

    @Autowired
    private AcademicResourceAccessMetricsLogReportMapper academicResourceAccessMetricsLogReportMapper;

    @Transactional
    public AcademicResourceAccessMetricsLogReportDTO createAcademicResourceAccessMetricsLogReport(AcademicResourceAccessMetricsLogReportDTO reportDTO) {
        AcademicResourceAccessMetricsLogReport report = academicResourceAccessMetricsLogReportMapper.toEntity(reportDTO);
        AcademicResourceAccessMetricsLogReport savedReport = academicResourceAccessMetricsLogReportRepository.save(report);
        return academicResourceAccessMetricsLogReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessMetricsLogReportDTO getAcademicResourceAccessMetricsLogReportById(Long id) {
        return academicResourceAccessMetricsLogReportRepository.findById(id)
                .map(academicResourceAccessMetricsLogReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access metrics log report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessMetricsLogReportDTO> getAcademicResourceAccessMetricsLogReportsByResourceType(String resourceType) {
        return academicResourceAccessMetricsLogReportRepository.findByResourceType(resourceType)
                .map(academicResourceAccessMetricsLogReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessMetricsLogReportDTO updateAcademicResourceAccessMetricsLogReport(Long id, AcademicResourceAccessMetricsLogReportDTO reportDTO) {
        AcademicResourceAccessMetricsLogReport existingReport = academicResourceAccessMetricsLogReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access metrics log report not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessMetricsLogReport updatedReport = academicResourceAccessMetricsLogReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceAccessMetricsLogReport savedReport = academicResourceAccessMetricsLogReportRepository.save(updatedReport);
        return academicResourceAccessMetricsLogReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceAccessMetricsLogReport(Long id) {
        if (!academicResourceAccessMetricsLogReportRepository.existsById(id)) {
            throw new EducationException("Academic resource access metrics log report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessMetricsLogReportRepository.deleteById(id);
    }
}
