package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsReport;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsReportService {
    @Autowired
    private AcademicResourceAnalyticsReportRepository academicResourceAnalyticsReportRepository;

    @Autowired
    private AcademicResourceAnalyticsReportMapper academicResourceAnalyticsReportMapper;

    @Transactional
    public AcademicResourceAnalyticsReportDTO createAcademicResourceAnalyticsReport(AcademicResourceAnalyticsReportDTO reportDTO) {
        AcademicResourceAnalyticsReport report = academicResourceAnalyticsReportMapper.toEntity(reportDTO);
        AcademicResourceAnalyticsReport savedReport = academicResourceAnalyticsReportRepository.save(report);
        return academicResourceAnalyticsReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsReportDTO getAcademicResourceAnalyticsReportById(Long id) {
        return academicResourceAnalyticsReportRepository.findById(id)
                .map(academicResourceAnalyticsReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsReportDTO> getAcademicResourceAnalyticsReportsByResourceType(String resourceType) {
        return academicResourceAnalyticsReportRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsReportDTO updateAcademicResourceAnalyticsReport(Long id, AcademicResourceAnalyticsReportDTO reportDTO) {
        AcademicResourceAnalyticsReport existingReport = academicResourceAnalyticsReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics report not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsReport updatedReport = academicResourceAnalyticsReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceAnalyticsReport savedReport = academicResourceAnalyticsReportRepository.save(updatedReport);
        return academicResourceAnalyticsReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsReport(Long id) {
        if (!academicResourceAnalyticsReportRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsReportRepository.deleteById(id);
    }
}
