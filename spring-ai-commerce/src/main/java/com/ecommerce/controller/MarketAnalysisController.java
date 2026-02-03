package com.ecommerce.controller;

import com.ecommerce.service.MarketAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/market")
public class MarketAnalysisController {
    
    @Autowired
    private MarketAnalysisService marketAnalysisService;
    
    @GetMapping("/trends")
    public ResponseEntity<?> getMarketTrends() {
        return ResponseEntity.ok(marketAnalysisService.getMarketTrends());
    }
    
    @GetMapping("/sentiment")
    public ResponseEntity<?> getMarketSentiment() {
        return ResponseEntity.ok(marketAnalysisService.getMarketSentiment());
    }
    
    @PostMapping("/predict")
    public ResponseEntity<?> predictMarket(@RequestParam String productId,
                                         @RequestParam int days) {
        return ResponseEntity.ok(marketAnalysisService.predictMarket(productId, days));
    }
    
    @GetMapping("/competitors")
    public ResponseEntity<?> getCompetitorAnalysis() {
        return ResponseEntity.ok(marketAnalysisService.getCompetitorAnalysis());
    }
    
    @GetMapping("/customer-segments")
    public ResponseEntity<?> getCustomerSegments() {
        return ResponseEntity.ok(marketAnalysisService.getCustomerSegments());
    }
    
    @PostMapping("/recommendations")
    public ResponseEntity<?> getMarketRecommendations(@RequestParam String productId,
                                                    @RequestParam(value = "count", defaultValue = "5") int count) {
        return ResponseEntity.ok(marketAnalysisService.getMarketRecommendations(productId, count));
    }
    
    @GetMapping("/analytics")
    public ResponseEntity<?> getMarketAnalytics() {
        return ResponseEntity.ok(marketAnalysisService.getMarketAnalytics());
    }
    
    @PostMapping("/alert")
    public ResponseEntity<?> setMarketAlert(@RequestParam String metric,
                                          @RequestParam double threshold) {
        return ResponseEntity.ok(marketAnalysisService.setMarketAlert(metric, threshold));
    }
}
