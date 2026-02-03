package com.ecommerce.utils;

import com.ecommerce.dto.*;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
public class ValidationUtil {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public static boolean isValidNodeId(String nodeId) {
        return nodeId != null && !nodeId.trim().isEmpty();
    }

    public static boolean isValidAlertId(String alertId) {
        return alertId != null && !alertId.trim().isEmpty();
    }

    public static boolean isValidRecommendationId(String recommendationId) {
        return recommendationId != null && !recommendationId.trim().isEmpty();
    }

    public static boolean isValidMetricName(String metricName) {
        return metricName != null && !metricName.trim().isEmpty();
    }

    public static boolean isValidDateTime(String dateTimeStr) {
        try {
            LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean isValidNodeStatus(String status) {
        try {
            NodeDTO.NodeStatus.valueOf(status.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isValidAlertStatus(String status) {
        try {
            AlertDTO.AlertStatus.valueOf(status.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isValidRecommendationStatus(String status) {
        try {
            RecommendationDTO.RecommendationStatus.valueOf(status.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isValidMetricType(String type) {
        try {
            MetricDTO.MetricType.valueOf(type.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isValidIpAddress(String ipAddress) {
        if (ipAddress == null || ipAddress.trim().isEmpty()) {
            return false;
        }
        String[] parts = ipAddress.split("\\.");
        if (parts.length != 4) {
            return false;
        }
        for (String part : parts) {
            try {
                int num = Integer.parseInt(part);
                if (num < 0 || num > 255) {
                    return false;
                }
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }
}
