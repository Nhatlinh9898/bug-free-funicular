package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicResourceAccessLogDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicResourceAccessLogMapper;
import com.embc.aiblockchain.model.education.AcademicResourceAccessLog;
import com.embc.aiblockchain.repository.education.AcademicResourceAccessLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicResourceAccessLogService {
    @Autowired
    private AcademicResourceAccessLogRepository academicResourceAccessLogRepository;

    @Autowired
    private AcademicResourceAccessLogMapper academicResourceAccessLogMapper;

    @Transactional
    public AcademicResourceAccessLogDTO createAcademicResourceAccessLog(AcademicResourceAccessLogDTO logDTO) {
        AcademicResourceAccessLog log = academicResourceAccessLogMapper.toEntity(logDTO);
        AcademicResourceAccessLog savedLog = academicResourceAccessLogRepository.save(log);
        return academicResourceAccessLogMapper.toDto(savedLog);
    }

    @Transactional(readOnly = true)
    public AcademicResourceAccessLogDTO getAcademicResourceAccessLogById(Long id) {
        return academicResourceAccessLogRepository.findById(id)
                .map(academicResourceAccessLogMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic resource access log not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicResourceAccessLogDTO> getAcademicResourceAccessLogsByStudentId(Long studentId) {
        return academicResourceAccessLogRepository.findByStudentId(studentId)
                .map(academicResourceAccessLogMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicResourceAccessLogDTO updateAcademicResourceAccessLog(Long id, AcademicResourceAccessLogDTO logDTO) {
        AcademicResourceAccessLog existingLog = academicResourceAccessLogRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic resource access log not found", HttpStatus.NOT_FOUND));

        AcademicResourceAccessLog updatedLog = academicResourceAccessLogMapper.toEntity(logDTO);
        updatedLog.setId(id);
        
        AcademicResourceAccessLog savedLog = academicResourceAccessLogRepository.save(updatedLog);
        return academicResourceAccessLogMapper.toDto(savedLog);
    }

    @Transactional
    public void deleteAcademicResourceAccessLog(Long id) {
        if (!academicResourceAccessLogRepository.existsById(id)) {
            throw new EducationException("Academic resource access log not found", HttpStatus.NOT_FOUND);
        }
        academicResourceAccessLogRepository.deleteById(id);
    }
}
