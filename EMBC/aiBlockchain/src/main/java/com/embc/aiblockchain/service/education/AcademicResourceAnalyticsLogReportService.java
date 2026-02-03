package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsLogReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsLogReport;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsLogReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsLogReportService {
    @Autowired
    private AcademicResourceAnalyticsLogReportRepository academicResourceAnalyticsLogReportRepository;

    @Autowired
    private AcademicResourceAnalyticsLogReportMapper academicResourceAnalyticsLogReportMapper;

    @Transactional
    public AcademicResourceAnalyticsLogReportDTO createAcademicResourceAnalyticsLogReport(AcademicResourceAnalyticsLogReportDTO reportDTO) {
        AcademicResourceAnalyticsLogReport report = academicResourceAnalyticsLogReportMapper.toEntity(reportDTO);
        AcademicResourceAnalyticsLogReport savedReport = academicResourceAnalyticsLogReportRepository.save(report);
        return academicResourceAnalyticsLogReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsLogReportDTO getAcademicResourceAnalyticsLogReportById(Long id) {
        return academicResourceAnalyticsLogReportRepository.findById(id)
                .map(academicResourceAnalyticsLogReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics log report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsLogReportDTO> getAcademicResourceAnalyticsLogReportsByResourceType(String resourceType) {
        return academicResourceAnalyticsLogReportRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsLogReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsLogReportDTO updateAcademicResourceAnalyticsLogReport(Long id, AcademicResourceAnalyticsLogReportDTO reportDTO) {
        AcademicResourceAnalyticsLogReport existingReport = academicResourceAnalyticsLogReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics log report not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsLogReport updatedReport = academicResourceAnalyticsLogReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceAnalyticsLogReport savedReport = academicResourceAnalyticsLogReportRepository.save(updatedReport);
        return academicResourceAnalyticsLogReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsLogReport(Long id) {
        if (!academicResourceAnalyticsLogReportRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics log report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsLogReportRepository.deleteById(id);
    }
}
