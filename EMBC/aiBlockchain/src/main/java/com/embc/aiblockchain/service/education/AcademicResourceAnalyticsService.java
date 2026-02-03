package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalytics;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsService {
    @Autowired
    private AcademicResourceAnalyticsRepository academicResourceAnalyticsRepository;

    @Autowired
    private AcademicResourceAnalyticsMapper academicResourceAnalyticsMapper;

    @Transactional
    public AcademicResourceAnalyticsDTO createAcademicResourceAnalytics(AcademicResourceAnalyticsDTO analyticsDTO) {
        AcademicResourceAnalytics analytics = academicResourceAnalyticsMapper.toEntity(analyticsDTO);
        AcademicResourceAnalytics savedAnalytics = academicResourceAnalyticsRepository.save(analytics);
        return academicResourceAnalyticsMapper.toDto(savedAnalytics);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsDTO getAcademicResourceAnalyticsById(Long id) {
        return academicResourceAnalyticsRepository.findById(id)
                .map(academicResourceAnalyticsMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsDTO> getAcademicResourceAnalyticsByResourceType(String resourceType) {
        return academicResourceAnalyticsRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsDTO updateAcademicResourceAnalytics(Long id, AcademicResourceAnalyticsDTO analyticsDTO) {
        AcademicResourceAnalytics existingAnalytics = academicResourceAnalyticsRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalytics updatedAnalytics = academicResourceAnalyticsMapper.toEntity(analyticsDTO);
        updatedAnalytics.setId(id);
        
        AcademicResourceAnalytics savedAnalytics = academicResourceAnalyticsRepository.save(updatedAnalytics);
        return academicResourceAnalyticsMapper.toDto(savedAnalytics);
    }

    @Transactional
    public void deleteAcademicResourceAnalytics(Long id) {
        if (!academicResourceAnalyticsRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsRepository.deleteById(id);
    }
}
