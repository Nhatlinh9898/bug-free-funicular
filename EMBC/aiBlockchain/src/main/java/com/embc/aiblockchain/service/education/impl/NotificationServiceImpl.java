package com.embc.aiblockchain.service.education.impl;

import com.embc.aiblockchain.dto.education.NotificationDTO;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.mapper.NotificationMapper;
import com.embc.aiblockchain.model.education.Notification;
import com.embc.aiblockchain.model.user.User;
import com.embc.aiblockchain.repository.education.NotificationRepository;
import com.embc.aiblockchain.repository.user.UserRepository;
import com.embc.aiblockchain.service.education.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;
    private final SimpMessagingTemplate messagingTemplate;
    private final EmailService emailService; // Assume this is implemented elsewhere

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDTO> findAll(Pageable pageable) {
        log.debug("Fetching all notifications with pagination: {}", pageable);
        return notificationRepository.findAll(pageable)
                .map(notificationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationDTO findById(Long id) {
        log.debug("Fetching notification with id: {}", id);
        return notificationRepository.findById(id)
                .map(notificationMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", id));
    }

    @Override
    @Transactional
    public NotificationDTO createNotification(NotificationDTO notificationDTO) {
        log.debug("Creating new notification: {}", notificationDTO);
        
        // Convert DTO to entity
        Notification notification = notificationMapper.toEntity(notificationDTO);
        
        // Set default values if not provided
        if (notification.getSentAt() == null) {
            notification.setSentAt(LocalDateTime.now());
        }
        
        if (notification.getIsRead() == null) {
            notification.setIsRead(false);
        }
        
        // Save notification
        Notification savedNotification = notificationRepository.save(notification);
        log.info("Created notification with id: {}", savedNotification.getId());
        
        // Convert back to DTO
        NotificationDTO savedDTO = notificationMapper.toDto(savedNotification);
        
        // Send real-time notification if recipients are specified
        if (notificationDTO.getRecipientIds() != null && !notificationDTO.getRecipientIds().isEmpty()) {
            sendRealTimeNotification(savedDTO, notificationDTO.getRecipientIds());
            
            // Send email notifications if enabled
            if (notificationDTO.isSendEmail()) {
                sendEmailNotifications(savedDTO, notificationDTO.getRecipientIds());
            }
        } else if (notificationDTO.getRoleNames() != null && !notificationDTO.getRoleNames().isEmpty()) {
            // Handle role-based notifications
            sendRoleBasedNotifications(savedDTO, notificationDTO.getRoleNames());
        }
        
        return savedDTO;
    }

    @Override
    @Transactional
    public NotificationDTO updateNotification(Long id, NotificationDTO notificationDTO) {
        log.debug("Updating notification with id {}: {}", id, notificationDTO);
        
        Notification existingNotification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", id));
        
        // Update fields from DTO
        notificationMapper.updateFromDto(notificationDTO, existingNotification);
        
        // Save updated notification
        Notification updatedNotification = notificationRepository.save(existingNotification);
        log.info("Updated notification with id: {}", id);
        
        return notificationMapper.toDto(updatedNotification);
    }

    @Override
    @Transactional
    public void deleteNotification(Long id) {
        log.debug("Deleting notification with id: {}", id);
        if (!notificationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Notification", "id", id);
        }
        notificationRepository.deleteById(id);
        log.info("Deleted notification with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDTO> findByRecipientId(Long recipientId, Pageable pageable) {
        log.debug("Fetching notifications for recipient id: {}, page: {}", recipientId, pageable);
        return notificationRepository.findByRecipientId(recipientId, pageable)
                .map(notificationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDTO> findBySenderId(Long senderId, Pageable pageable) {
        log.debug("Fetching notifications sent by user id: {}, page: {}", senderId, pageable);
        return notificationRepository.findBySenderId(senderId, pageable)
                .map(notificationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDTO> findByType(String type, Pageable pageable) {
        log.debug("Fetching notifications of type: {}, page: {}", type, pageable);
        return notificationRepository.findByType(type, pageable)
                .map(notificationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDTO> findUnreadByRecipientId(Long recipientId, Pageable pageable) {
        log.debug("Fetching unread notifications for recipient id: {}, page: {}", recipientId, pageable);
        return notificationRepository.findByRecipientIdAndIsReadFalse(recipientId, pageable)
                .map(notificationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnreadByRecipientId(Long recipientId) {
        log.debug("Counting unread notifications for recipient id: {}", recipientId);
        return notificationRepository.countByRecipientIdAndIsReadFalse(recipientId);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId) {
        log.debug("Marking notification as read: {}", notificationId);
        notificationRepository.findById(notificationId).ifPresent(notification -> {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
            notificationRepository.save(notification);
            log.info("Marked notification as read: {}", notificationId);
        });
    }

    @Override
    @Transactional
    public void markAllAsRead(Long recipientId) {
        log.debug("Marking all notifications as read for recipient: {}", recipientId);
        List<Notification> unreadNotifications = notificationRepository.findByRecipientIdAndIsReadFalse(recipientId);
        
        if (!unreadNotifications.isEmpty()) {
            unreadNotifications.forEach(notification -> {
                notification.setIsRead(true);
                notification.setReadAt(LocalDateTime.now());
            });
            
            notificationRepository.saveAll(unreadNotifications);
            log.info("Marked {} notifications as read for recipient: {}", unreadNotifications.size(), recipientId);
        }
    }

    @Override
    @Transactional
    public void deleteAllByRecipientId(Long recipientId) {
        log.debug("Deleting all notifications for recipient: {}", recipientId);
        long count = notificationRepository.countByRecipientId(recipientId);
        notificationRepository.deleteByRecipientId(recipientId);
        log.info("Deleted {} notifications for recipient: {}", count, recipientId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDTO> searchNotifications(String query, Pageable pageable) {
        log.debug("Searching notifications with query: {}, page: {}", query, pageable);
        return notificationRepository.findByTitleContainingIgnoreCaseOrMessageContainingIgnoreCase(query, query, pageable)
                .map(notificationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NotificationDTO> findNotificationsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        log.debug("Fetching notifications between {} and {}, page: {}", startDate, endDate, pageable);
        return notificationRepository.findBySentAtBetween(startDate, endDate, pageable)
                .map(notificationMapper::toDto);
    }

    @Override
    @Transactional
    public NotificationDTO broadcast(NotificationDTO notificationDTO) {
        log.debug("Broadcasting notification to all users: {}", notificationDTO);
        
        // Set broadcast flag
        notificationDTO.setBroadcast(true);
        
        // Save the notification
        Notification notification = notificationMapper.toEntity(notificationDTO);
        notification.setSentAt(LocalDateTime.now());
        Notification savedNotification = notificationRepository.save(notification);
        
        // Send to all connected WebSocket clients
        messagingTemplate.convertAndSend("/topic/notifications", notificationMapper.toDto(savedNotification));
        
        log.info("Broadcasted notification with id: {}", savedNotification.getId());
        return notificationMapper.toDto(savedNotification);
    }

    @Override
    @Transactional
    public void sendScheduledNotifications() {
        log.debug("Processing scheduled notifications");
        LocalDateTime now = LocalDateTime.now();
        
        // Find notifications scheduled to be sent now or earlier that haven't been sent yet
        List<Notification> scheduledNotifications = notificationRepository
                .findByScheduledTimeBeforeAndSentAtIsNull(now);
        
        if (!scheduledNotifications.isEmpty()) {
            log.info("Sending {} scheduled notifications", scheduledNotifications.size());
            
            for (Notification notification : scheduledNotifications) {
                try {
                    // Mark as sent
                    notification.setSentAt(now);
                    notificationRepository.save(notification);
                    
                    // Send the notification
                    NotificationDTO dto = notificationMapper.toDto(notification);
                    
                    if (notification.getRecipient() != null) {
                        // Send to specific recipient
                        sendRealTimeNotification(dto, Collections.singletonList(notification.getRecipient().getId()));
                        
                        if (notification.isSendEmail()) {
                            sendEmailNotifications(dto, Collections.singletonList(notification.getRecipient().getId()));
                        }
                    } else if (notification.getRoleNames() != null && !notification.getRoleNames().isEmpty()) {
                        // Send to all users with specified roles
                        sendRoleBasedNotifications(dto, notification.getRoleNames());
                    }
                    
                } catch (Exception e) {
                    log.error("Failed to send scheduled notification: {}", notification.getId(), e);
                }
            }
        }
    }

    @Override
    @Transactional
    public NotificationDTO resendNotification(Long notificationId) {
        log.debug("Resending notification with id: {}", notificationId);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        
        // Create a new notification based on the existing one
        Notification newNotification = new Notification();
        notificationMapper.updateFromDto(notificationMapper.toDto(notification), newNotification);
        newNotification.setSentAt(LocalDateTime.now());
        newNotification.setId(null);
        
        Notification savedNotification = notificationRepository.save(newNotification);
        
        // Send the notification
        NotificationDTO dto = notificationMapper.toDto(savedNotification);
        if (savedNotification.getRecipient() != null) {
            sendRealTimeNotification(dto, Collections.singletonList(savedNotification.getRecipient().getId()));
            
            if (savedNotification.isSendEmail()) {
                sendEmailNotifications(dto, Collections.singletonList(savedNotification.getRecipient().getId()));
            }
        }
        
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDTO> getRecentNotifications(Long recipientId, int limit) {
        log.debug("Fetching {} most recent notifications for recipient: {}", limit, recipientId);
        return notificationRepository.findTopByRecipientIdOrderBySentAtDesc(recipientId, limit).stream()
                .map(notificationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getNotificationStats() {
        log.debug("Fetching notification statistics");
        Map<String, Long> stats = new HashMap<>();
        
        stats.put("total", notificationRepository.count());
        stats.put("unread", notificationRepository.countByIsReadFalse());
        stats.put("today", notificationRepository.countBySentAtAfter(LocalDateTime.now().withHour(0).withMinute(0).withSecond(0)));
        
        // Add counts by type
        notificationRepository.countByTypeGroupByType().forEach((type, count) -> 
            stats.put("type_" + type.toLowerCase().replace(" ", "_"), count));
        
        return stats;
    }

    @Scheduled(fixedRate = 60000) // Run every minute
    @Async
    public void processScheduledNotifications() {
        try {
            sendScheduledNotifications();
        } catch (Exception e) {
            log.error("Error processing scheduled notifications", e);
        }
    }

    private void sendRealTimeNotification(NotificationDTO notification, List<Long> recipientIds) {
        if (recipientIds == null || recipientIds.isEmpty()) {
            return;
        }
        
        for (Long recipientId : recipientIds) {
            // Send to specific user's WebSocket topic
            messagingTemplate.convertAndSendToUser(
                String.valueOf(recipientId), 
                "/queue/notifications", 
                notification
            );
        }
        
        log.debug("Sent real-time notification to {} recipients", recipientIds.size());
    }

    private void sendRoleBasedNotifications(NotificationDTO notification, List<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            return;
        }
        
        // Find all users with the specified roles
        Set<User> users = new HashSet<>();
        for (String roleName : roleNames) {
            users.addAll(userRepository.findByRoles_Name(roleName));
        }
        
        if (!users.isEmpty()) {
            // Create a notification for each user
            List<Notification> notifications = users.stream()
                    .map(user -> {
                        Notification n = notificationMapper.toEntity(notification);
                        n.setRecipient(user);
                        n.setSentAt(LocalDateTime.now());
                        return n;
                    })
                    .collect(Collectors.toList());
            
            // Save all notifications
            notificationRepository.saveAll(notifications);
            
            // Send real-time notifications
            for (User user : users) {
                messagingTemplate.convertAndSendToUser(
                    String.valueOf(user.getId()),
                    "/queue/notifications",
                    notification
                );
            }
            
            log.info("Sent role-based notification to {} users with roles: {}", users.size(), roleNames);
        }
    }

    private void sendEmailNotifications(NotificationDTO notification, List<Long> recipientIds) {
        if (recipientIds == null || recipientIds.isEmpty()) {
            return;
        }
        
        // Get user emails
        List<User> users = userRepository.findAllById(recipientIds);
        
        for (User user : users) {
            if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
                try {
                    emailService.sendEmail(
                        user.getEmail(),
                        notification.getTitle(),
                        notification.getMessage()
                    );
                } catch (Exception e) {
                    log.error("Failed to send email to: " + user.getEmail(), e);
                }
            }
        }
        
        log.debug("Sent email notifications to {} recipients", users.size());
    }
}
