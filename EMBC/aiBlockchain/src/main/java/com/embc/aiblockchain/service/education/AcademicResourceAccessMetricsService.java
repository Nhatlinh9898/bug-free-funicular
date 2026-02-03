package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessMetricsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessMetricsMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessMetrics;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessMetricsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessMetricsService {
    @Autowired
    private AcademicResourceAccessMetricsRepository academicResourceAccessMetricsRepository;

    @Autowired
    private AcademicResourceAccessMetricsMapper academicResourceAccessMetricsMapper;

    @Transactional
    public AcademicResourceAccessMetricsDTO createAcademicResourceAccessMetrics(AcademicResourceAccessMetricsDTO metricsDTO) {
        AcademicResourceAccessMetrics metrics = academicResourceAccessMetricsMapper.toEntity(metricsDTO);
        AcademicResourceAccessMetrics savedMetrics = academicResourceAccessMetricsRepository.save(metrics);
        return academicResourceAccessMetricsMapper.toDto(savedMetrics);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessMetricsDTO getAcademicResourceAccessMetricsById(Long id) {
        return academicResourceAccessMetricsRepository.findById(id)
                .map(academicResourceAccessMetricsMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access metrics not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessMetricsDTO> getAcademicResourceAccessMetricsByResourceType(String resourceType) {
        return academicResourceAccessMetricsRepository.findByResourceType(resourceType)
                .map(academicResourceAccessMetricsMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessMetricsDTO updateAcademicResourceAccessMetrics(Long id, AcademicResourceAccessMetricsDTO metricsDTO) {
        AcademicResourceAccessMetrics existingMetrics = academicResourceAccessMetricsRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access metrics not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessMetrics updatedMetrics = academicResourceAccessMetricsMapper.toEntity(metricsDTO);
        updatedMetrics.setId(id);
        
        AcademicResourceAccessMetrics savedMetrics = academicResourceAccessMetricsRepository.save(updatedMetrics);
        return academicResourceAccessMetricsMapper.toDto(savedMetrics);
    }

    @Transactional
    public void deleteAcademicResourceAccessMetrics(Long id) {
        if (!academicResourceAccessMetricsRepository.existsById(id)) {
            throw new EducationException("Academic resource access metrics not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessMetricsRepository.deleteById(id);
    }
}
