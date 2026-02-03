package com.embc.aiblockchain.repository.education;

import com.embc.aiblockchain.model.education.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long>, JpaSpecificationExecutor<Notification> {
    List<Notification> findByRecipientsId(Long userId);
    List<Notification> findByTargetRolesId(Long roleId);
    List<Notification> findBySentAtBetween(LocalDateTime start, LocalDateTime end);
    List<Notification> findByTypeAndSentAtBetween(Notification.NotificationType type, LocalDateTime start, LocalDateTime end);
    long countByRecipientsIdAndIsReadFalse(Long userId);
}
