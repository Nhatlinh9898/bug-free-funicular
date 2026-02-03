package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessLogReportDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessLogReportMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessLogReport;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessLogReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessLogReportService {
    @Autowired
    private AcademicResourceAccessLogReportRepository academicResourceAccessLogReportRepository;

    @Autowired
    private AcademicResourceAccessLogReportMapper academicResourceAccessLogReportMapper;

    @Transactional
    public AcademicResourceAccessLogReportDTO createAcademicResourceAccessLogReport(AcademicResourceAccessLogReportDTO reportDTO) {
        AcademicResourceAccessLogReport report = academicResourceAccessLogReportMapper.toEntity(reportDTO);
        AcademicResourceAccessLogReport savedReport = academicResourceAccessLogReportRepository.save(report);
        return academicResourceAccessLogReportMapper.toDto(savedReport);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessLogReportDTO getAcademicResourceAccessLogReportById(Long id) {
        return academicResourceAccessLogReportRepository.findById(id)
                .map(academicResourceAccessLogReportMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access log report not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessLogReportDTO> getAcademicResourceAccessLogReportsByResourceType(String resourceType) {
        return academicResourceAccessLogReportRepository.findByResourceType(resourceType)
                .map(academicResourceAccessLogReportMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessLogReportDTO updateAcademicResourceAccessLogReport(Long id, AcademicResourceAccessLogReportDTO reportDTO) {
        AcademicResourceAccessLogReport existingReport = academicResourceAccessLogReportRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access log report not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessLogReport updatedReport = academicResourceAccessLogReportMapper.toEntity(reportDTO);
        updatedReport.setId(id);
        
        AcademicResourceAccessLogReport savedReport = academicResourceAccessLogReportRepository.save(updatedReport);
        return academicResourceAccessLogReportMapper.toDto(savedReport);
    }

    @Transactional
    public void deleteAcademicResourceAccessLogReport(Long id) {
        if (!academicResourceAccessLogReportRepository.existsById(id)) {
            throw new EducationException("Academic resource access log report not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessLogReportRepository.deleteById(id);
    }
}
