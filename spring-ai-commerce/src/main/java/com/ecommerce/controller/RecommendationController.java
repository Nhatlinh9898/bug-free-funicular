package com.ecommerce.controller;

import com.ecommerce.model.Recommendation;
import com.ecommerce.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {
    @Autowired
    private RecommendationService recommendationService;

    @GetMapping
    public ResponseEntity<List<Recommendation>> getAllRecommendations() {
        return ResponseEntity.ok(recommendationService.getAllRecommendations());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Recommendation>> getRecommendationsByStatus(@PathVariable String status) {
        Recommendation.RecommendationStatus recStatus = 
            Recommendation.RecommendationStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(recommendationService.getRecommendationsByStatus(recStatus));
    }

    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<Recommendation>> getRecommendationsByPriority(@PathVariable String priority) {
        Recommendation.RecommendationPriority recPriority = 
            Recommendation.RecommendationPriority.valueOf(priority.toUpperCase());
        return ResponseEntity.ok(recommendationService.getRecommendationsByPriority(recPriority));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Recommendation>> getRecommendationsByType(@PathVariable String type) {
        Recommendation.RecommendationType recType = 
            Recommendation.RecommendationType.valueOf(type.toUpperCase());
        return ResponseEntity.ok(recommendationService.getRecommendationsByType(recType));
    }

    @GetMapping("/node/{node}")
    public ResponseEntity<List<Recommendation>> getRecommendationsByNode(@PathVariable String node) {
        return ResponseEntity.ok(recommendationService.getRecommendationsByNode(node));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<Recommendation>> getPendingRecommendations() {
        return ResponseEntity.ok(recommendationService.getPendingRecommendations());
    }

    @GetMapping("/completed")
    public ResponseEntity<List<Recommendation>> getCompletedRecommendations() {
        return ResponseEntity.ok(recommendationService.getCompletedRecommendations());
    }

    @GetMapping("/latest")
    public ResponseEntity<List<Recommendation>> getLatestRecommendations() {
        return ResponseEntity.ok(recommendationService.getLatestRecommendations());
    }

    @PostMapping
    public ResponseEntity<Recommendation> createRecommendation(@RequestBody Recommendation recommendation) {
        return new ResponseEntity<>(recommendationService.createRecommendation(recommendation), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Recommendation> updateRecommendation(@PathVariable Long id, @RequestBody Recommendation recommendation) {
        Recommendation existingRec = recommendationService.getAllRecommendations().stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElse(null);
        
        if (existingRec != null) {
            return new ResponseEntity<>(recommendationService.updateRecommendation(recommendation), HttpStatus.OK);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecommendation(@PathVariable Long id) {
        recommendationService.deleteRecommendation(id);
        return ResponseEntity.noContent().build();
    }
}
