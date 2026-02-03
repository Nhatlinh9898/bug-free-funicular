package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageAnalyticsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageAnalyticsMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageAnalytics;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageAnalyticsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageAnalyticsService {
    @Autowired
    private AcademicResourceUsageAnalyticsRepository academicResourceUsageAnalyticsRepository;

    @Autowired
    private AcademicResourceUsageAnalyticsMapper academicResourceUsageAnalyticsMapper;

    @Transactional
    public AcademicResourceUsageAnalyticsDTO createAcademicResourceUsageAnalytics(AcademicResourceUsageAnalyticsDTO analyticsDTO) {
        AcademicResourceUsageAnalytics analytics = academicResourceUsageAnalyticsMapper.toEntity(analyticsDTO);
        AcademicResourceUsageAnalytics savedAnalytics = academicResourceUsageAnalyticsRepository.save(analytics);
        return academicResourceUsageAnalyticsMapper.toDto(savedAnalytics);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageAnalyticsDTO getAcademicResourceUsageAnalyticsById(Long id) {
        return academicResourceUsageAnalyticsRepository.findById(id)
                .map(academicResourceUsageAnalyticsMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage analytics not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageAnalyticsDTO> getAcademicResourceUsageAnalyticsByResourceType(String resourceType) {
        return academicResourceUsageAnalyticsRepository.findByResourceType(resourceType)
                .map(academicResourceUsageAnalyticsMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageAnalyticsDTO updateAcademicResourceUsageAnalytics(Long id, AcademicResourceUsageAnalyticsDTO analyticsDTO) {
        AcademicResourceUsageAnalytics existingAnalytics = academicResourceUsageAnalyticsRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage analytics not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageAnalytics updatedAnalytics = academicResourceUsageAnalyticsMapper.toEntity(analyticsDTO);
        updatedAnalytics.setId(id);
        
        AcademicResourceUsageAnalytics savedAnalytics = academicResourceUsageAnalyticsRepository.save(updatedAnalytics);
        return academicResourceUsageAnalyticsMapper.toDto(savedAnalytics);
    }

    @Transactional
    public void deleteAcademicResourceUsageAnalytics(Long id) {
        if (!academicResourceUsageAnalyticsRepository.existsById(id)) {
            throw new EducationException("Academic resource usage analytics not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageAnalyticsRepository.deleteById(id);
    }
}
