package com.embc.aiblockchain.controller.education;

import com.embc.aiblockchain.dto.education.NotificationDTO;
import com.embc.aiblockchain.service.education.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/education/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final SimpMessagingTemplate messagingTemplate;

    @PostMapping
    public ResponseEntity<NotificationDTO> createNotification(@RequestBody NotificationDTO notificationDTO) {
        return ResponseEntity.ok(notificationService.createNotification(notificationDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationDTO> getNotificationById(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.findById(id));
    }

    @GetMapping
    public ResponseEntity<Page<NotificationDTO>> getAllNotifications(Pageable pageable) {
        return ResponseEntity.ok(notificationService.findAll(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotificationDTO> updateNotification(
            @PathVariable Long id,
            @RequestBody NotificationDTO notificationDTO) {
        return ResponseEntity.ok(notificationService.updateNotification(id, notificationDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<NotificationDTO>> getUserNotifications(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            Pageable pageable) {
        return ResponseEntity.ok(notificationService.findByRecipientId(userId, unreadOnly, pageable));
    }

    @PostMapping("/{id}/mark-read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/mark-all-read")
    public ResponseEntity<Void> markAllAsRead(@RequestParam Long userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/broadcast")
    public ResponseEntity<NotificationDTO> broadcastNotification(@RequestBody NotificationDTO notificationDTO) {
        NotificationDTO created = notificationService.broadcastNotification(notificationDTO);
        // Send WebSocket notification
        messagingTemplate.convertAndSend("/topic/notifications", created);
        return ResponseEntity.ok(created);
    }

    @MessageMapping("/app/notification")
    public void handleNotification(@Payload NotificationDTO notificationDTO) {
        // Handle incoming WebSocket messages
        NotificationDTO created = notificationService.createNotification(notificationDTO);
        messagingTemplate.convertAndSendToUser(
                notificationDTO.getRecipientId().toString(),
                "/queue/notifications",
                created
        );
    }

    @PostMapping("/send-email")
    public ResponseEntity<Void> sendEmailNotification(@RequestBody NotificationDTO notificationDTO) {
        notificationService.sendEmailNotification(notificationDTO);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/schedule")
    public ResponseEntity<NotificationDTO> scheduleNotification(
            @RequestBody NotificationDTO notificationDTO,
            @RequestParam String scheduledTime) {
        return ResponseEntity.ok(notificationService.scheduleNotification(notificationDTO, scheduledTime));
    }

    @GetMapping("/count/unread/{userId}")
    public ResponseEntity<Long> countUnreadNotifications(@PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.countUnreadNotifications(userId));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<Page<NotificationDTO>> getNotificationsByType(
            @PathVariable String type,
            Pageable pageable) {
        return ResponseEntity.ok(notificationService.findByType(type, pageable));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<NotificationDTO>> sendBatchNotifications(
            @RequestBody List<NotificationDTO> notificationDTOs) {
        return ResponseEntity.ok(notificationService.sendBatchNotifications(notificationDTOs));
    }

    @PostMapping("/{id}/resend")
    public ResponseEntity<NotificationDTO> resendNotification(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.resendNotification(id));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getNotificationStats(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String period) {
        return ResponseEntity.ok(notificationService.getNotificationStatistics(userId, period));
    }

    @PostMapping("/{id}/archive")
    public ResponseEntity<Void> archiveNotification(@PathVariable Long id) {
        notificationService.archiveNotification(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/archived")
    public ResponseEntity<Page<NotificationDTO>> getArchivedNotifications(Pageable pageable) {
        return ResponseEntity.ok(notificationService.findArchivedNotifications(pageable));
    }

    @PostMapping("/{id}/unarchive")
    public ResponseEntity<Void> unarchiveNotification(@PathVariable Long id) {
        notificationService.unarchiveNotification(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/priority")
    public ResponseEntity<NotificationDTO> updateNotificationPriority(
            @PathVariable Long id,
            @RequestParam String priority) {
        return ResponseEntity.ok(notificationService.updateNotificationPriority(id, priority));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<NotificationDTO>> searchNotifications(
            @RequestParam String query,
            Pageable pageable) {
        return ResponseEntity.ok(notificationService.searchNotifications(query, pageable));
    }
}
