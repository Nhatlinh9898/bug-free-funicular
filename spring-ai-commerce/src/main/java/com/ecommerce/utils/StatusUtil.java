package com.ecommerce.utils;

import com.ecommerce.dto.*;
import java.util.Map;
import java.util.stream.Collectors;

public class StatusUtil {
    public static Map<String, Long> countNodeStatuses(List<NodeDTO> nodes) {
        return nodes.stream()
                .collect(Collectors.groupingBy(
                        NodeDTO::getStatus,
                        Collectors.counting()
                ));
    }

    public static Map<String, Long> countAlertStatuses(List<AlertDTO> alerts) {
        return alerts.stream()
                .collect(Collectors.groupingBy(
                        AlertDTO::getStatus,
                        Collectors.counting()
                ));
    }

    public static Map<String, Long> countRecommendationStatuses(List<RecommendationDTO> recommendations) {
        return recommendations.stream()
                .collect(Collectors.groupingBy(
                        RecommendationDTO::getStatus,
                        Collectors.counting()
                ));
    }

    public static boolean isNodeActive(NodeDTO node, long minutes) {
        return TimeUtil.isWithinLastMinutes(TimeUtil.parseDateTime(node.getLastSeen()), minutes);
    }

    public static boolean isAlertResolved(AlertDTO alert) {
        return AlertDTO.AlertStatus.RESOLVED.name().equals(alert.getStatus());
    }

    public static boolean isRecommendationCompleted(RecommendationDTO recommendation) {
        return RecommendationDTO.RecommendationStatus.COMPLETED.name().equals(recommendation.getStatus());
    }

    public static String getSeverityColor(AlertDTO.AlertSeverity severity) {
        return switch (severity) {
            case CRITICAL -> "#FF0000";
            case HIGH -> "#FFA500";
            case MEDIUM -> "#FFFF00";
            case LOW -> "#00FF00";
            default -> "#000000";
        };
    }

    public static String getPriorityColor(RecommendationDTO.RecommendationPriority priority) {
        return switch (priority) {
            case CRITICAL -> "#FF0000";
            case HIGH -> "#FFA500";
            case MEDIUM -> "#FFFF00";
            case LOW -> "#00FF00";
            default -> "#000000";
        };
    }

    public static String getStatusIcon(NodeDTO.NodeStatus status) {
        return switch (status) {
            case ONLINE -> "🟢";
            case OFFLINE -> "🔴";
            case SYNCING -> "🟡";
            case ERROR -> "❌";
            default -> "❓";
        };
    }

    public static String getStatusIcon(AlertDTO.AlertStatus status) {
        return switch (status) {
            case ACTIVE -> "⚠️";
            case RESOLVED -> "✅";
            case IGNORED -> "❌";
            case PENDING -> "⏳";
            default -> "❓";
        };
    }

    public static String getStatusIcon(RecommendationDTO.RecommendationStatus status) {
        return switch (status) {
            case PENDING -> "⏳";
            case IN_PROGRESS -> "🔄";
            case COMPLETED -> "✅";
            case DISMISSED -> "❌";
            default -> "❓";
        };
    }
}
