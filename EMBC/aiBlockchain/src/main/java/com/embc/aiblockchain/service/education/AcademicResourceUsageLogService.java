package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceUsageLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceUsageLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceUsageLog;
import com.embc.aiblockchain.repository.education.AcademicResourceUsageLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceUsageLogService {
    @Autowired
    private AcademicResourceUsageLogRepository academicResourceUsageLogRepository;

    @Autowired
    private AcademicResourceUsageLogMapper academicResourceUsageLogMapper;

    @Transactional
    public AcademicResourceUsageLogDTO createAcademicResourceUsageLog(AcademicResourceUsageLogDTO logDTO) {
        AcademicResourceUsageLog log = academicResourceUsageLogMapper.toEntity(logDTO);
        AcademicResourceUsageLog savedLog = academicResourceUsageLogRepository.save(log);
        return academicResourceUsageLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceUsageLogDTO getAcademicResourceUsageLogById(Long id) {
        return academicResourceUsageLogRepository.findById(id)
                .map(academicResourceUsageLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource usage log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceUsageLogDTO> getAcademicResourceUsageLogsByResourceType(String resourceType) {
        return academicResourceUsageLogRepository.findByResourceType(resourceType)
                .map(academicResourceUsageLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceUsageLogDTO updateAcademicResourceUsageLog(Long id, AcademicResourceUsageLogDTO logDTO) {
        AcademicResourceUsageLog existingLog = academicResourceUsageLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource usage log not found", HttpStatus.NOT_FOUND));

        AcademicResourceUsageLog updatedLog = academicResourceUsageLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceUsageLog savedLog = academicResourceUsageLogRepository.save(updatedLog);
        return academicResourceUsageLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceUsageLog(Long id) {
        if (!academicResourceUsageLogRepository.existsById(id)) {
            throw new EducationException("Academic resource usage log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceUsageLogRepository.deleteById(id);
    }
}
