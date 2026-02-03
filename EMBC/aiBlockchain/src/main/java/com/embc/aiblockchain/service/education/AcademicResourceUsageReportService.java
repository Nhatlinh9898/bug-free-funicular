package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageReport;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageReportService {
    @Autowired
    private AcademicResourceUsageReportRepository academicResourceUsageReportRepository;

    @Autowired
    private AcademicResourceUsageReportMapper academicResourceUsageReportMapper;

    @Transactional
    public AcademicResourceUsageReportDTO createAcademicResourceUsageReport(AcademicResourceUsageReportDTO reportDTO) {
        AcademicResourceUsageReport report = academicResourceUsageReportMapper.toEntity(reportDTO);
        AcademicResourceUsageReport savedReport = academicResourceUsageReportRepository.save(report);
        return academicResourceUsageReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageReportDTO getAcademicResourceUsageReportById(Long id) {
        return academicResourceUsageReportRepository.findById(id)
                .map(academicResourceUsageReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageReportDTO> getAcademicResourceUsageReportsByResourceType(String resourceType) {
        return academicResourceUsageReportRepository.findByResourceType(resourceType)
                .map(academicResourceUsageReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageReportDTO updateAcademicResourceUsageReport(Long id, AcademicResourceUsageReportDTO reportDTO) {
        AcademicResourceUsageReport existingReport = academicResourceUsageReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage report not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageReport updatedReport = academicResourceUsageReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceUsageReport savedReport = academicResourceUsageReportRepository.save(updatedReport);
        return academicResourceUsageReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceUsageReport(Long id) {
        if (!academicResourceUsageReportRepository.existsById(id)) {
            throw new EducationException("Academic resource usage report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageReportRepository.deleteById(id);
    }
}
