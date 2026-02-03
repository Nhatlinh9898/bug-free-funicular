package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsDashboardReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsDashboardReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsDashboardReport;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsDashboardReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsDashboardReportService {
    @Autowired
    private AcademicResourceAnalyticsDashboardReportRepository academicResourceAnalyticsDashboardReportRepository;

    @Autowired
    private AcademicResourceAnalyticsDashboardReportMapper academicResourceAnalyticsDashboardReportMapper;

    @Transactional
    public AcademicResourceAnalyticsDashboardReportDTO createAcademicResourceAnalyticsDashboardReport(AcademicResourceAnalyticsDashboardReportDTO reportDTO) {
        AcademicResourceAnalyticsDashboardReport report = academicResourceAnalyticsDashboardReportMapper.toEntity(reportDTO);
        AcademicResourceAnalyticsDashboardReport savedReport = academicResourceAnalyticsDashboardReportRepository.save(report);
        return academicResourceAnalyticsDashboardReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsDashboardReportDTO getAcademicResourceAnalyticsDashboardReportById(Long id) {
        return academicResourceAnalyticsDashboardReportRepository.findById(id)
                .map(academicResourceAnalyticsDashboardReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics dashboard report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsDashboardReportDTO> getAcademicResourceAnalyticsDashboardReportsByResourceType(String resourceType) {
        return academicResourceAnalyticsDashboardReportRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsDashboardReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsDashboardReportDTO updateAcademicResourceAnalyticsDashboardReport(Long id, AcademicResourceAnalyticsDashboardReportDTO reportDTO) {
        AcademicResourceAnalyticsDashboardReport existingReport = academicResourceAnalyticsDashboardReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics dashboard report not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsDashboardReport updatedReport = academicResourceAnalyticsDashboardReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceAnalyticsDashboardReport savedReport = academicResourceAnalyticsDashboardReportRepository.save(updatedReport);
        return academicResourceAnalyticsDashboardReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsDashboardReport(Long id) {
        if (!academicResourceAnalyticsDashboardReportRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics dashboard report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsDashboardReportRepository.deleteById(id);
    }
}
