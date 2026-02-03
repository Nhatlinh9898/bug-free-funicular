package com.embc.aiblockchain.service.education;

import com.embc.aiblockchain.dto.education.NotificationDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NotificationService extends BaseService<NotificationDTO, Long> {
    Page<NotificationDTO> findByRecipientId(Long recipientId, Pageable pageable);
    Page<NotificationDTO> findUnreadByRecipientId(Long recipientId, Pageable pageable);
    long countUnreadByRecipientId(Long recipientId);
    void markAsRead(Long id);
    void markAsUnread(Long id);
    void markAllAsRead(Long recipientId);
    void deleteAllByRecipientId(Long recipientId);
    Page<NotificationDTO> findByType(String type, Pageable pageable);
    Page<NotificationDTO> findByDateRange(String startDate, String endDate, Pageable pageable);
    Page<NotificationDTO> findByPriority(String priority, Pageable pageable);
    void sendNotification(NotificationDTO notificationDTO);
    void sendBulkNotifications(List<NotificationDTO> notificationDTOs);
    void sendNotificationToRole(NotificationDTO notificationDTO, Long roleId);
    void sendNotificationToAllUsers(NotificationDTO notificationDTO);
    void sendScheduledNotifications();
    void sendEmailNotification(NotificationDTO notificationDTO);
    void sendSmsNotification(NotificationDTO notificationDTO);
    void sendPushNotification(NotificationDTO notificationDTO);
    void processNotificationTemplates();
    List<NotificationDTO> getUserNotificationPreferences(Long userId);
    void updateUserNotificationPreferences(Long userId, List<NotificationDTO> preferences);
    Page<NotificationDTO> searchNotifications(String query, Pageable pageable);
    void archiveOldNotifications(int days);
    void resendFailedNotifications();
    NotificationDTO getNotificationWithReadStatus(Long id, Long userId);
    List<NotificationDTO> getRecentNotifications(Long userId, int count);
}
