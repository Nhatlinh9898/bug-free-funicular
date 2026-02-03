package com.ecommerce.dto;

import com.ecommerce.model.Alert;
import lombok.Data;

@Data
public class AlertDTO {
    private Long id;
    private String alertId;
    private String type;
    private String severity;
    private String status;
    private String title;
    private String description;
    private String details;
    private String affectedNode;
    private String affectedComponent;
    private String detectedAt;
    private String resolvedAt;
    private String resolutionDetails;
    private String assignedTo;
    private Integer responseTime;

    public static AlertDTO fromEntity(Alert alert) {
        AlertDTO dto = new AlertDTO();
        dto.setId(alert.getId());
        dto.setAlertId(alert.getAlertId());
        dto.setType(alert.getType().name());
        dto.setSeverity(alert.getSeverity().name());
        dto.setStatus(alert.getStatus().name());
        dto.setTitle(alert.getTitle());
        dto.setDescription(alert.getDescription());
        dto.setDetails(alert.getDetails());
        dto.setAffectedNode(alert.getAffectedNode());
        dto.setAffectedComponent(alert.getAffectedComponent());
        dto.setDetectedAt(alert.getDetectedAt().toString());
        dto.setResolvedAt(alert.getResolvedAt() != null ? alert.getResolvedAt().toString() : null);
        dto.setResolutionDetails(alert.getResolutionDetails());
        dto.setAssignedTo(alert.getAssignedTo());
        dto.setResponseTime(alert.getResponseTime());
        return dto;
    }

    public Alert toEntity() {
        Alert alert = new Alert();
        alert.setId(id);
        alert.setAlertId(alertId);
        alert.setType(Alert.AlertType.valueOf(type));
        alert.setSeverity(Alert.AlertSeverity.valueOf(severity));
        alert.setStatus(Alert.AlertStatus.valueOf(status));
        alert.setTitle(title);
        alert.setDescription(description);
        alert.setDetails(details);
        alert.setAffectedNode(affectedNode);
        alert.setAffectedComponent(affectedComponent);
        alert.setDetectedAt(LocalDateTime.parse(detectedAt));
        alert.setResolvedAt(resolvedAt != null ? LocalDateTime.parse(resolvedAt) : null);
        alert.setResolutionDetails(resolutionDetails);
        alert.setAssignedTo(assignedTo);
        alert.setResponseTime(responseTime);
        return alert;
    }
}
