package com.ecommerce.service.interface;

import com.ecommerce.dto.AlertDTO;
import com.ecommerce.model.Alert;
import java.time.LocalDateTime;
import java.util.List;

public interface AlertServiceInterface {
    List<Alert> getAllAlerts();
    List<Alert> getAlertsByStatus(Alert.AlertStatus status);
    List<Alert> getAlertsBySeverity(Alert.AlertSeverity severity);
    List<Alert> getAlertsByType(Alert.AlertType type);
    List<Alert> getAlertsByNode(String node);
    List<Alert> getRecentAlerts();
    Long countAlertsByStatus(Alert.AlertStatus status);
    Long countAlertsBySeverity(Alert.AlertSeverity severity);
    Alert createAlert(Alert alert);
    Alert updateAlert(Alert alert);
    void deleteAlert(Long id);
    List<Alert> getUnresolvedAlerts();
    List<Alert> getLatestAlerts();
    
    // DTO-specific methods
    List<AlertDTO> getAllAlertsDTO();
    List<AlertDTO> getAlertsDTOByStatus(String status);
    List<AlertDTO> getAlertsDTOBySeverity(String severity);
    List<AlertDTO> getAlertsDTOByType(String type);
    List<AlertDTO> getAlertsDTOByNode(String node);
    List<AlertDTO> getRecentAlertsDTO();
    List<AlertDTO> getUnresolvedAlertsDTO();
    List<AlertDTO> getLatestAlertsDTO();
    AlertDTO createAlertDTO(AlertDTO alertDTO);
    AlertDTO updateAlertDTO(AlertDTO alertDTO);
}
