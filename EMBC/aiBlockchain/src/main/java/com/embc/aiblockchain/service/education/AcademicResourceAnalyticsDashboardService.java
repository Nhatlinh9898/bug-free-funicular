package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAnalyticsDashboardDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAnalyticsDashboardMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAnalyticsDashboard;
import com.embc.aiblockchain.repository.education.AcademicResourceAnalyticsDashboardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAnalyticsDashboardService {
    @Autowired
    private AcademicResourceAnalyticsDashboardRepository academicResourceAnalyticsDashboardRepository;

    @Autowired
    private AcademicResourceAnalyticsDashboardMapper academicResourceAnalyticsDashboardMapper;

    @Transactional
    public AcademicResourceAnalyticsDashboardDTO createAcademicResourceAnalyticsDashboard(AcademicResourceAnalyticsDashboardDTO dashboardDTO) {
        AcademicResourceAnalyticsDashboard dashboard = academicResourceAnalyticsDashboardMapper.toEntity(dashboardDTO);
        AcademicResourceAnalyticsDashboard savedDashboard = academicResourceAnalyticsDashboardRepository.save(dashboard);
        return academicResourceAnalyticsDashboardMapper.toDto(savedDashboard);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAnalyticsDashboardDTO getAcademicResourceAnalyticsDashboardById(Long id) {
        return academicResourceAnalyticsDashboardRepository.findById(id)
                .map(academicResourceAnalyticsDashboardMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource analytics dashboard not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAnalyticsDashboardDTO> getAcademicResourceAnalyticsDashboardsByResourceType(String resourceType) {
        return academicResourceAnalyticsDashboardRepository.findByResourceType(resourceType)
                .map(academicResourceAnalyticsDashboardMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAnalyticsDashboardDTO updateAcademicResourceAnalyticsDashboard(Long id, AcademicResourceAnalyticsDashboardDTO dashboardDTO) {
        AcademicResourceAnalyticsDashboard existingDashboard = academicResourceAnalyticsDashboardRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource analytics dashboard not found", HttpStatus.NOT_FOUND));

        AcademicResourceAnalyticsDashboard updatedDashboard = academicResourceAnalyticsDashboardMapper.toEntity(dashboardDTO);
        updatedDashboard.setId(id);
        
        AcademicResourceAnalyticsDashboard savedDashboard = academicResourceAnalyticsDashboardRepository.save(updatedDashboard);
        return academicResourceAnalyticsDashboardMapper.toDto(savedDashboard);
    }

    @Transactional
    public void deleteAcademicResourceAnalyticsDashboard(Long id) {
        if (!academicResourceAnalyticsDashboardRepository.existsById(id)) {
            throw new EducationException("Academic resource analytics dashboard not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAnalyticsDashboardRepository.deleteById(id);
    }
}
