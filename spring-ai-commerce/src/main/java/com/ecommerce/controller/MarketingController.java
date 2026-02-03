package com.ecommerce.controller;

import com.ecommerce.service.MarketingService;
import com.ecommerce.commerce_ai.AdPredictionAI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/marketing")
public class MarketingController {
    
    @Autowired
    private MarketingService marketingService;
    
    @Autowired
    private AdPredictionAI adPredictionAI;
    
    // Get ad performance predictions
    @PostMapping("/predict/ad-performance")
    public ResponseEntity<?> predictAdPerformance(@RequestBody Map<String, Object> adData) {
        return ResponseEntity.ok(adPredictionAI.predictAdPerformance(adData));
    }
    
    // Analyze campaign
    @PostMapping("/analyze/campaign")
    public ResponseEntity<?> analyzeCampaign(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(adPredictionAI.analyzeCampaign(campaignData));
    }
    
    // Optimize targeting
    @PostMapping("/optimize/targeting")
    public ResponseEntity<?> optimizeTargeting(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(adPredictionAI.optimizeTargeting(campaignData));
    }
    
    // Get campaign recommendations
    @GetMapping("/recommendations")
    public ResponseEntity<?> getCampaignRecommendations() {
        return ResponseEntity.ok(marketingService.getCampaignRecommendations());
    }
    
    // Get audience insights
    @GetMapping("/audience/insights")
    public ResponseEntity<?> getAudienceInsights() {
        return ResponseEntity.ok(marketingService.getAudienceInsights());
    }
    
    // Get content recommendations
    @PostMapping("/recommend/content")
    public ResponseEntity<?> getContentRecommendations(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.getContentRecommendations(campaignData));
    }
    
    // Get budget optimization
    @PostMapping("/optimize/budget")
    public ResponseEntity<?> optimizeBudget(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.optimizeBudget(campaignData));
    }
    
    // Get channel recommendations
    @PostMapping("/recommend/channel")
    public ResponseEntity<?> getChannelRecommendations(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.getChannelRecommendations(campaignData));
    }
    
    // Get campaign metrics
    @GetMapping("/metrics")
    public ResponseEntity<?> getCampaignMetrics() {
        return ResponseEntity.ok(marketingService.getCampaignMetrics());
    }
    
    // Get ROI analysis
    @PostMapping("/analyze/roi")
    public ResponseEntity<?> analyzeROI(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.analyzeROI(campaignData));
    }
    
    // Get conversion analysis
    @PostMapping("/analyze/conversion")
    public ResponseEntity<?> analyzeConversion(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.analyzeConversion(campaignData));
    }
    
    // Get engagement analysis
    @PostMapping("/analyze/engagement")
    public ResponseEntity<?> analyzeEngagement(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.analyzeEngagement(campaignData));
    }
    
    // Get campaign timeline
    @GetMapping("/timeline")
    public ResponseEntity<?> getCampaignTimeline() {
        return ResponseEntity.ok(marketingService.getCampaignTimeline());
    }
    
    // Get campaign performance
    @GetMapping("/performance")
    public ResponseEntity<?> getCampaignPerformance() {
        return ResponseEntity.ok(marketingService.getCampaignPerformance());
    }
    
    // Get campaign insights
    @GetMapping("/insights")
    public ResponseEntity<?> getCampaignInsights() {
        return ResponseEntity.ok(marketingService.getCampaignInsights());
    }
    
    // Get campaign trends
    @GetMapping("/trends")
    public ResponseEntity<?> getCampaignTrends() {
        return ResponseEntity.ok(marketingService.getCampaignTrends());
    }
    
    // Get campaign statistics
    @GetMapping("/stats")
    public ResponseEntity<?> getCampaignStatistics() {
        return ResponseEntity.ok(marketingService.getCampaignStatistics());
    }
    
    // Get campaign status
    @GetMapping("/status")
    public ResponseEntity<?> getCampaignStatus() {
        return ResponseEntity.ok(marketingService.getCampaignStatus());
    }
    
    // Get campaign history
    @GetMapping("/history")
    public ResponseEntity<?> getCampaignHistory() {
        return ResponseEntity.ok(marketingService.getCampaignHistory());
    }
    
    // Get campaign recommendations
    @GetMapping("/recommendations/advanced")
    public ResponseEntity<?> getAdvancedCampaignRecommendations() {
        return ResponseEntity.ok(marketingService.getAdvancedCampaignRecommendations());
    }
    
    // Get campaign optimization
    @PostMapping("/optimize/advanced")
    public ResponseEntity<?> optimizeCampaignAdvanced(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.optimizeCampaignAdvanced(campaignData));
    }
    
    // Get campaign analysis
    @PostMapping("/analyze/advanced")
    public ResponseEntity<?> analyzeCampaignAdvanced(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.analyzeCampaignAdvanced(campaignData));
    }
    
    // Get campaign insights
    @PostMapping("/insights/advanced")
    public ResponseEntity<?> getCampaignInsightsAdvanced(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.getCampaignInsightsAdvanced(campaignData));
    }
    
    // Get campaign metrics
    @PostMapping("/metrics/advanced")
    public ResponseEntity<?> getCampaignMetricsAdvanced(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.getCampaignMetricsAdvanced(campaignData));
    }
    
    // Get campaign trends
    @PostMapping("/trends/advanced")
    public ResponseEntity<?> getCampaignTrendsAdvanced(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.getCampaignTrendsAdvanced(campaignData));
    }
    
    // Get campaign statistics
    @PostMapping("/stats/advanced")
    public ResponseEntity<?> getCampaignStatisticsAdvanced(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.getCampaignStatisticsAdvanced(campaignData));
    }
    
    // Get campaign status
    @PostMapping("/status/advanced")
    public ResponseEntity<?> getCampaignStatusAdvanced(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.getCampaignStatusAdvanced(campaignData));
    }
    
    // Get campaign history
    @PostMapping("/history/advanced")
    public ResponseEntity<?> getCampaignHistoryAdvanced(@RequestBody Map<String, Object> campaignData) {
        return ResponseEntity.ok(marketingService.getCampaignHistoryAdvanced(campaignData));
    }
}
