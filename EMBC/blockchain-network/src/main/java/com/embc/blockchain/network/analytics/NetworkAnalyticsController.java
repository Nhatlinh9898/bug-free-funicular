package com.embc.blockchain.network.analytics;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/network/analytics")
public class NetworkAnalyticsController {
    
    private final NetworkAnalyticsService analyticsService;
    
    public NetworkAnalyticsController(NetworkAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }
    
    @GetMapping("/behavior/{nodeId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NetworkBehavior> getNodeBehavior(@PathVariable String nodeId) {
        return ResponseEntity.ok(
            analyticsService.behaviorPatterns.getOrDefault(nodeId, new NetworkBehavior(nodeId))
        );
    }
    
    @GetMapping("/anomalies")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<NetworkAnomaly>> getNetworkAnomalies() {
        return ResponseEntity.ok(
            new ArrayList<>(analyticsService.detectedAnomalies.values())
        );
    }
    
    @GetMapping("/patterns")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<NetworkPattern>> getNetworkPatterns() {
        return ResponseEntity.ok(
            new ArrayList<>(analyticsService.detectedPatterns.values())
        );
    }
    
    @GetMapping("/metrics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAnalyticsMetrics() {
        return ResponseEntity.ok(Map.of(
            "totalNodes", analyticsService.behaviorPatterns.size(),
            "suspiciousNodes", analyticsService.behaviorPatterns.values()
                .stream()
                .filter(NetworkBehavior::isSuspicious)
                .count(),
            "detectedAnomalies", analyticsService.detectedAnomalies.size(),
            "detectedPatterns", analyticsService.detectedPatterns.size()
        ));
    }
    
    @GetMapping("/behavior-patterns")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getBehaviorPatterns() {
        return ResponseEntity.ok(
            analyticsService.behaviorPatterns.values()
                .stream()
                .map(behavior -> Map.of(
                    "nodeId", behavior.getNodeId(),
                    "suspicious", behavior.isSuspicious(),
                    "reason", behavior.getReason(),
                    "historyLength", behavior.getHistory().size(),
                    "connectionPatterns", behavior.getConnectionPatterns()
                ))
                .collect(Collectors.toList())
        );
    }
    
    @GetMapping("/anomaly-types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Long>> getAnomalyTypes() {
        return ResponseEntity.ok(
            analyticsService.detectedAnomalies.values()
                .stream()
                .collect(Collectors.groupingBy(
                    NetworkAnomaly::getType,
                    Collectors.counting()
                ))
        );
    }
    
    @GetMapping("/pattern-types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Long>> getPatternTypes() {
        return ResponseEntity.ok(
            analyticsService.detectedPatterns.values()
                .stream()
                .collect(Collectors.groupingBy(
                    NetworkPattern::getType,
                    Collectors.counting()
                ))
        );
    }
    
    @GetMapping("/behavior-stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getBehaviorStats() {
        return ResponseEntity.ok(Map.of(
            "totalNodes", analyticsService.behaviorPatterns.size(),
            "suspiciousNodes", analyticsService.behaviorPatterns.values()
                .stream()
                .filter(NetworkBehavior::isSuspicious)
                .count(),
            "averageHistoryLength", analyticsService.behaviorPatterns.values()
                .stream()
                .mapToInt(b -> b.getHistory().size())
                .average()
                .orElse(0.0),
            "maxHistoryLength", analyticsService.behaviorPatterns.values()
                .stream()
                .mapToInt(b -> b.getHistory().size())
                .max()
                .orElse(0)
        ));
    }
    
    @GetMapping("/anomaly-stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAnomalyStats() {
        return ResponseEntity.ok(Map.of(
            "totalAnomalies", analyticsService.detectedAnomalies.size(),
            "uniqueTypes", analyticsService.detectedAnomalies.values()
                .stream()
                .map(NetworkAnomaly::getType)
                .distinct()
                .count(),
            "latestAnomaly", analyticsService.detectedAnomalies.values()
                .stream()
                .max(Comparator.comparing(NetworkAnomaly::getTimestamp))
                .orElse(null)
        ));
    }
    
    @GetMapping("/pattern-stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getPatternStats() {
        return ResponseEntity.ok(Map.of(
            "totalPatterns", analyticsService.detectedPatterns.size(),
            "uniqueTypes", analyticsService.detectedPatterns.values()
                .stream()
                .map(NetworkPattern::getType)
                .distinct()
                .count(),
            "latestPattern", analyticsService.detectedPatterns.values()
                .stream()
                .max(Comparator.comparing(NetworkPattern::getTimestamp))
                .orElse(null)
        ));
    }
}
