package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.AcademicNotificationDTO;
import com.embc.aiblockchain.exception.EducationException;
import com.embc.aiblockchain.mapper.education.AcademicNotificationMapper;
import com.embc.aiblockchain.model.education.AcademicNotification;
import com.embc.aiblockchain.repository.education.AcademicNotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AcademicNotificationService {
    @Autowired
    private AcademicNotificationRepository academicNotificationRepository;

    @Autowired
    private AcademicNotificationMapper academicNotificationMapper;

    @Transactional
    public AcademicNotificationDTO createAcademicNotification(AcademicNotificationDTO notificationDTO) {
        AcademicNotification notification = academicNotificationMapper.toEntity(notificationDTO);
        AcademicNotification savedNotification = academicNotificationRepository.save(notification);
        return academicNotificationMapper.toDto(savedNotification);
    }

    @Transactional(readOnly = true)
    public AcademicNotificationDTO getAcademicNotificationById(Long id) {
        return academicNotificationRepository.findById(id)
                .map(academicNotificationMapper::toDto)
                .orElseThrow(() -> new EducationException("Academic notification not found", HttpStatus.NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<AcademicNotificationDTO> getAcademicNotificationsByStudentId(Long studentId) {
        return academicNotificationRepository.findByStudentId(studentId)
                .map(academicNotificationMapper::toDto)
                .stream()
                .collect(Collectors.toList());
    }

    @Transactional
    public AcademicNotificationDTO updateAcademicNotification(Long id, AcademicNotificationDTO notificationDTO) {
        AcademicNotification existingNotification = academicNotificationRepository.findById(id)
                .orElseThrow(() -> new EducationException("Academic notification not found", HttpStatus.NOT_FOUND));

        AcademicNotification updatedNotification = academicNotificationMapper.toEntity(notificationDTO);
        updatedNotification.setId(id);
        
        AcademicNotification savedNotification = academicNotificationRepository.save(updatedNotification);
        return academicNotificationMapper.toDto(savedNotification);
    }

    @Transactional
    public void deleteAcademicNotification(Long id) {
        if (!academicNotificationRepository.existsById(id)) {
            throw new EducationException("Academic notification not found", HttpStatus.NOT_FOUND);
        }
        academicNotificationRepository.deleteById(id);
    }
}
