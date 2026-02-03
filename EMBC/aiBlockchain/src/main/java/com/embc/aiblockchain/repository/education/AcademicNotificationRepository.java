package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.AcademicNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicNotificationRepository extends JpaRepository<AcademicNotification, Long> {
    Optional<AcademicNotification> findByStudentIdAndNotificationId(Long studentId, Long notificationId);
    List<AcademicNotification> findByStudentId(Long studentId);
    List<AcademicNotification> findByNotificationType(String notificationType);
    List<AcademicNotification> findByNotificationDateBetween(java.time.LocalDateTime startDate, java.time.LocalDateTime endDate);
    List<AcademicNotification> findByStatus(String status);
}
