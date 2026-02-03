package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsMetricsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsMetricsMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsMetrics;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsMetricsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsMetricsService {
    @Autowired
    private AcademicResourceAnalyticsMetricsRepository academicResourceAnalyticsMetricsRepository;

    @Autowired
    private AcademicResourceAnalyticsMetricsMapper academicResourceAnalyticsMetricsMapper;

    @Transactional
    public AcademicResourceAnalyticsMetricsDTO createAcademicResourceAnalyticsMetrics(AcademicResourceAnalyticsMetricsDTO metricsDTO) {
        AcademicResourceAnalyticsMetrics metrics = academicResourceAnalyticsMetricsMapper.toEntity(metricsDTO);
        AcademicResourceAnalyticsMetrics savedMetrics = academicResourceAnalyticsMetricsRepository.save(metrics);
        return academicResourceAnalyticsMetricsMapper.toDto(savedMetrics);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsMetricsDTO getAcademicResourceAnalyticsMetricsById(Long id) {
        return academicResourceAnalyticsMetricsRepository.findById(id)
                .map(academicResourceAnalyticsMetricsMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsMetricsDTO> getAcademicResourceAnalyticsMetricsByResourceType(String resourceType) {
        return academicResourceAnalyticsMetricsRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsMetricsMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsMetricsDTO updateAcademicResourceAnalyticsMetrics(Long id, AcademicResourceAnalyticsMetricsDTO metricsDTO) {
        AcademicResourceAnalyticsMetrics existingMetrics = academicResourceAnalyticsMetricsRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics metrics not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsMetrics updatedMetrics = academicResourceAnalyticsMetricsMapper.toEntity(metricsDTO);
        updatedMetrics.setId(id);
        
        AcademicResourceAnalyticsMetrics savedMetrics = academicResourceAnalyticsMetricsRepository.save(updatedMetrics);
        return academicResourceAnalyticsMetricsMapper.toDto(savedMetrics);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsMetrics(Long id) {
        if (!academicResourceAnalyticsMetricsRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics metrics not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsMetricsRepository.deleteById(id);
    }
}
