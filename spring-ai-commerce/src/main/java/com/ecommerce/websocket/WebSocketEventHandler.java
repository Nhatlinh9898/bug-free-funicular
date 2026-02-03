package com.ecommerce.websocket;

import com.ecommerce.dto.websocket.WebSocketMessage;
import com.ecommerce.model.Node;
import com.ecommerce.model.Alert;
import com.ecommerce.model.Recommendation;
import com.ecommerce.model.Metric;
import com.ecommerce.service.NodeService;
import com.ecommerce.service.AlertService;
import com.ecommerce.service.RecommendationService;
import com.ecommerce.service.MetricService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class WebSocketEventHandler {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private NodeService nodeService;
    
    @Autowired
    private AlertService alertService;
    
    @Autowired
    private RecommendationService recommendationService;
    
    @Autowired
    private MetricService metricService;
    
    @Scheduled(fixedRate = 5000)
    public void sendNodeUpdates() {
        List<Node> activeNodes = nodeService.getActiveNodes();
        WebSocketMessage message = new WebSocketMessage();
        message.setType("NODE_UPDATE");
        message.setData(activeNodes);
        message.setTopic("/topic/nodes");
        
        messagingTemplate.convertAndSend("/topic/nodes", message);
    }
    
    @Scheduled(fixedRate = 2000)
    public void sendAlertUpdates() {
        List<Alert> activeAlerts = alertService.getActiveAlerts();
        WebSocketMessage message = new WebSocketMessage();
        message.setType("ALERT_UPDATE");
        message.setData(activeAlerts);
        message.setTopic("/topic/alerts");
        
        messagingTemplate.convertAndSend("/topic/alerts", message);
    }
    
    @Scheduled(fixedRate = 3000)
    public void sendRecommendationUpdates() {
        List<Recommendation> pendingRecommendations = recommendationService.getPendingRecommendations();
        WebSocketMessage message = new WebSocketMessage();
        message.setType("RECOMMENDATION_UPDATE");
        message.setData(pendingRecommendations);
        message.setTopic("/topic/recommendations");
        
        messagingTemplate.convertAndSend("/topic/recommendations", message);
    }
    
    @Scheduled(fixedRate = 1000)
    public void sendMetricUpdates() {
        List<Metric> recentMetrics = metricService.getRecentMetrics(5);
        WebSocketMessage message = new WebSocketMessage();
        message.setType("METRIC_UPDATE");
        message.setData(recentMetrics);
        message.setTopic("/topic/metrics");
        
        messagingTemplate.convertAndSend("/topic/metrics", message);
    }
    
    public void sendNodeStatusChange(Node node) {
        WebSocketMessage message = new WebSocketMessage();
        message.setType("NODE_STATUS_CHANGE");
        message.setData(node);
        message.setTopic("/topic/nodes");
        
        messagingTemplate.convertAndSend("/topic/nodes", message);
    }
    
    public void sendAlertCreated(Alert alert) {
        WebSocketMessage message = new WebSocketMessage();
        message.setType("ALERT_CREATED");
        message.setData(alert);
        message.setTopic("/topic/alerts");
        
        messagingTemplate.convertAndSend("/topic/alerts", message);
    }
    
    public void sendRecommendationCreated(Recommendation recommendation) {
        WebSocketMessage message = new WebSocketMessage();
        message.setType("RECOMMENDATION_CREATED");
        message.setData(recommendation);
        message.setTopic("/topic/recommendations");
        
        messagingTemplate.convertAndSend("/topic/recommendations", message);
    }
    
    public void sendMetricCreated(Metric metric) {
        WebSocketMessage message = new WebSocketMessage();
        message.setType("METRIC_CREATED");
        message.setData(metric);
        message.setTopic("/topic/metrics");
        
        messagingTemplate.convertAndSend("/topic/metrics", message);
    }
}
