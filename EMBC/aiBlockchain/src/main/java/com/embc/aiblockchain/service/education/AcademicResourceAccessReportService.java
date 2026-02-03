package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessReport;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessReportService {
    @Autowired
    private AcademicResourceAccessReportRepository academicResourceAccessReportRepository;

    @Autowired
    private AcademicResourceAccessReportMapper academicResourceAccessReportMapper;

    @Transactional
    public AcademicResourceAccessReportDTO createAcademicResourceAccessReport(AcademicResourceAccessReportDTO reportDTO) {
        AcademicResourceAccessReport report = academicResourceAccessReportMapper.toEntity(reportDTO);
        AcademicResourceAccessReport savedReport = academicResourceAccessReportRepository.save(report);
        return academicResourceAccessReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessReportDTO getAcademicResourceAccessReportById(Long id) {
        return academicResourceAccessReportRepository.findById(id)
                .map(academicResourceAccessReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessReportDTO> getAcademicResourceAccessReportsByResourceType(String resourceType) {
        return academicResourceAccessReportRepository.findByResourceType(resourceType)
                .map(academicResourceAccessReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessReportDTO updateAcademicResourceAccessReport(Long id, AcademicResourceAccessReportDTO reportDTO) {
        AcademicResourceAccessReport existingReport = academicResourceAccessReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access report not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessReport updatedReport = academicResourceAccessReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceAccessReport savedReport = academicResourceAccessReportRepository.save(updatedReport);
        return academicResourceAccessReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceAccessReport(Long id) {
        if (!academicResourceAccessReportRepository.existsById(id)) {
            throw new EducationException("Academic resource access report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessReportRepository.deleteById(id);
    }
}
