package com.embc.aiblockchain.service.audit;

import com.embc.aiblockchain.model.audit.AuditLog;
import com.embc.aiblockchain.repository.audit.AuditLogRepository;
import com.embc.aiblockchain.util.SecurityUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final SecurityUtil securityUtil;

    @Async
    @Transactional
    public void logEvent(String entityType, Long entityId, AuditLog.AuditAction action,
                        Map<String, Object> oldValues, Map<String, Object> newValues,
                        String description, HttpServletRequest request) {
        try {
            String username = securityUtil.getCurrentUserLogin().orElse("system");
            String ipAddress = getClientIP(request);
            String userAgent = request != null ? request.getHeader("User-Agent") : null;

            AuditLog auditLog = new AuditLog();
            auditLog.setEntityType(entityType);
            auditLog.setEntityId(entityId);
            auditLog.setAction(action);
            auditLog.setUsername(username);
            auditLog.setOldValues(oldValues);
            auditLog.setNewValues(newValues);
            auditLog.setDescription(description);
            auditLog.setIpAddress(ipAddress);
            auditLog.setUserAgent(userAgent);

            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to log audit event", e);
        }
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getAuditLogs(String entityType, Long entityId, AuditLog.AuditAction action,
                                     String username, LocalDateTime startDate, LocalDateTime endDate,
                                     Pageable pageable) {
        if (entityType != null && entityId != null) {
            return auditLogRepository.findByEntityTypeAndEntityId(entityType, entityId, pageable);
        } else if (entityType != null && action != null) {
            return auditLogRepository.findByEntityTypeAndAction(entityType, action, pageable);
        } else if (entityType != null) {
            return auditLogRepository.findByEntityType(entityType, pageable);
        } else if (action != null) {
            return auditLogRepository.findByAction(action, pageable);
        } else if (username != null) {
            return auditLogRepository.findByUsername(username, pageable);
        } else if (startDate != null && endDate != null) {
            return auditLogRepository.findByCreatedAtBetween(startDate, endDate, pageable);
        } else {
            return auditLogRepository.findAll(pageable);
        }
    }

    @Transactional(readOnly = true)
    public Optional<AuditLog> getAuditLogById(Long id) {
        return auditLogRepository.findById(id);
    }

    private String getClientIP(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }

        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        return ip;
    }
}
