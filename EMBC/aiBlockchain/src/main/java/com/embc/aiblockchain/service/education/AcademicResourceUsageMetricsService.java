package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageMetricsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageMetricsMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageMetrics;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageMetricsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageMetricsService {
    @Autowired
    private AcademicResourceUsageMetricsRepository academicResourceUsageMetricsRepository;

    @Autowired
    private AcademicResourceUsageMetricsMapper academicResourceUsageMetricsMapper;

    @Transactional
    public AcademicResourceUsageMetricsDTO createAcademicResourceUsageMetrics(AcademicResourceUsageMetricsDTO metricsDTO) {
        AcademicResourceUsageMetrics metrics = academicResourceUsageMetricsMapper.toEntity(metricsDTO);
        AcademicResourceUsageMetrics savedMetrics = academicResourceUsageMetricsRepository.save(metrics);
        return academicResourceUsageMetricsMapper.toDto(savedMetrics);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageMetricsDTO getAcademicResourceUsageMetricsById(Long id) {
        return academicResourceUsageMetricsRepository.findById(id)
                .map(academicResourceUsageMetricsMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageMetricsDTO> getAcademicResourceUsageMetricsByResourceType(String resourceType) {
        return academicResourceUsageMetricsRepository.findByResourceType(resourceType)
                .map(academicResourceUsageMetricsMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageMetricsDTO updateAcademicResourceUsageMetrics(Long id, AcademicResourceUsageMetricsDTO metricsDTO) {
        AcademicResourceUsageMetrics existingMetrics = academicResourceUsageMetricsRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage metrics not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageMetrics updatedMetrics = academicResourceUsageMetricsMapper.toEntity(metricsDTO);
        updatedMetrics.setId(id);
        
        AcademicResourceUsageMetrics savedMetrics = academicResourceUsageMetricsRepository.save(updatedMetrics);
        return academicResourceUsageMetricsMapper.toDto(savedMetrics);
    }

    @Transactional
    public void deleteAcademicResourceUsageMetrics(Long id) {
        if (!academicResourceUsageMetricsRepository.existsById(id)) {
            throw new EducationException("Academic resource usage metrics not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageMetricsRepository.deleteById(id);
    }
}
