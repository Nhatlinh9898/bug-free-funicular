package com.ecommerce.service;

import com.ecommerce.model.Alert;
import com.ecommerce.repository.AlertRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AlertService {
    @Autowired
    private AlertRepository alertRepository;

    public List<Alert> getAllAlerts() {
        return alertRepository.findAll();
    }

    public List<Alert> getAlertsByStatus(Alert.AlertStatus status) {
        return alertRepository.findByStatus(status);
    }

    public List<Alert> getAlertsBySeverity(Alert.AlertSeverity severity) {
        return alertRepository.findBySeverity(severity);
    }

    public List<Alert> getAlertsByType(Alert.AlertType type) {
        return alertRepository.findByType(type);
    }

    public List<Alert> getAlertsByNode(String node) {
        return alertRepository.findByAffectedNode(node);
    }

    public List<Alert> getRecentAlerts() {
        return alertRepository.findRecentAlerts(LocalDateTime.now().minusHours(24));
    }

    public Long countAlertsByStatus(Alert.AlertStatus status) {
        return alertRepository.countByStatus(status);
    }

    public Long countAlertsBySeverity(Alert.AlertSeverity severity) {
        return alertRepository.countBySeverity(severity);
    }

    public Alert createAlert(Alert alert) {
        return alertRepository.save(alert);
    }

    public Alert updateAlert(Alert alert) {
        return alertRepository.save(alert);
    }

    public void deleteAlert(Long id) {
        alertRepository.deleteById(id);
    }

    public List<Alert> getUnresolvedAlerts() {
        return alertRepository.findUnresolvedAlerts();
    }

    public List<Alert> getLatestAlerts() {
        return alertRepository.findLatestAlerts();
    }
}
