package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessAnalyticsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessAnalyticsMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessAnalytics;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessAnalyticsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessAnalyticsService {
    @Autowired
    private AcademicResourceAccessAnalyticsRepository academicResourceAccessAnalyticsRepository;

    @Autowired
    private AcademicResourceAccessAnalyticsMapper academicResourceAccessAnalyticsMapper;

    @Transactional
    public AcademicResourceAccessAnalyticsDTO createAcademicResourceAccessAnalytics(AcademicResourceAccessAnalyticsDTO analyticsDTO) {
        AcademicResourceAccessAnalytics analytics = academicResourceAccessAnalyticsMapper.toEntity(analyticsDTO);
        AcademicResourceAccessAnalytics savedAnalytics = academicResourceAccessAnalyticsRepository.save(analytics);
        return academicResourceAccessAnalyticsMapper.toDto(savedAnalytics);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessAnalyticsDTO getAcademicResourceAccessAnalyticsById(Long id) {
        return academicResourceAccessAnalyticsRepository.findById(id)
                .map(academicResourceAccessAnalyticsMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access analytics not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessAnalyticsDTO> getAcademicResourceAccessAnalyticsByResourceType(String resourceType) {
        return academicResourceAccessAnalyticsRepository.findByResourceType(resourceType)
                .map(academicResourceAccessAnalyticsMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessAnalyticsDTO updateAcademicResourceAccessAnalytics(Long id, AcademicResourceAccessAnalyticsDTO analyticsDTO) {
        AcademicResourceAccessAnalytics existingAnalytics = academicResourceAccessAnalyticsRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access analytics not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessAnalytics updatedAnalytics = academicResourceAccessAnalyticsMapper.toEntity(analyticsDTO);
        updatedAnalytics.setId(id);
        
        AcademicResourceAccessAnalytics savedAnalytics = academicResourceAccessAnalyticsRepository.save(updatedAnalytics);
        return academicResourceAccessAnalyticsMapper.toDto(savedAnalytics);
    }

    @Transactional
    public void deleteAcademicResourceAccessAnalytics(Long id) {
        if (!academicResourceAccessAnalyticsRepository.existsById(id)) {
            throw new EducationException("Academic resource access analytics not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessAnalyticsRepository.deleteById(id);
    }
}
