package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageLogReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageLogReport;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageLogReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageLogReportService {
    @Autowired
    private AcademicResourceUsageLogReportRepository academicResourceUsageLogReportRepository;

    @Autowired
    private AcademicResourceUsageLogReportMapper academicResourceUsageLogReportMapper;

    @Transactional
    public AcademicResourceUsageLogReportDTO createAcademicResourceUsageLogReport(AcademicResourceUsageLogReportDTO reportDTO) {
        AcademicResourceUsageLogReport report = academicResourceUsageLogReportMapper.toEntity(reportDTO);
        AcademicResourceUsageLogReport savedReport = academicResourceUsageLogReportRepository.save(report);
        return academicResourceUsageLogReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageLogReportDTO getAcademicResourceUsageLogReportById(Long id) {
        return academicResourceUsageLogReportRepository.findById(id)
                .map(academicResourceUsageLogReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage log report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageLogReportDTO> getAcademicResourceUsageLogReportsByResourceType(String resourceType) {
        return academicResourceUsageLogReportRepository.findByResourceType(resourceType)
                .map(academicResourceUsageLogReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageLogReportDTO updateAcademicResourceUsageLogReport(Long id, AcademicResourceUsageLogReportDTO reportDTO) {
        AcademicResourceUsageLogReport existingReport = academicResourceUsageLogReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage log report not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageLogReport updatedReport = academicResourceUsageLogReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceUsageLogReport savedReport = academicResourceUsageLogReportRepository.save(updatedReport);
        return academicResourceUsageLogReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceUsageLogReport(Long id) {
        if (!academicResourceUsageLogReportRepository.existsById(id)) {
            throw new EducationException("Academic resource usage log report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageLogReportRepository.deleteById(id);
    }
}
