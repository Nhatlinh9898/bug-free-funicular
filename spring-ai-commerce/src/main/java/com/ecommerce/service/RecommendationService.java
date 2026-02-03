package com.ecommerce.service;

import com.ecommerce.model.Recommendation;
import com.ecommerce.repository.RecommendationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RecommendationService {
    @Autowired
    private RecommendationRepository recommendationRepository;

    public List<Recommendation> getAllRecommendations() {
        return recommendationRepository.findAll();
    }

    public List<Recommendation> getRecommendationsByStatus(Recommendation.RecommendationStatus status) {
        return recommendationRepository.findByStatus(status);
    }

    public List<Recommendation> getRecommendationsByPriority(Recommendation.RecommendationPriority priority) {
        return recommendationRepository.findByPriority(priority);
    }

    public List<Recommendation> getRecommendationsByType(Recommendation.RecommendationType type) {
        return recommendationRepository.findByType(type);
    }

    public List<Recommendation> getRecommendationsByNode(String node) {
        return recommendationRepository.findByAffectedNode(node);
    }

    public List<Recommendation> getPendingRecommendations() {
        return recommendationRepository.findPendingRecommendations();
    }

    public List<Recommendation> getCompletedRecommendations() {
        return recommendationRepository.findCompletedRecommendations();
    }

    public Long countRecommendationsByStatus(Recommendation.RecommendationStatus status) {
        return recommendationRepository.countByStatus(status);
    }

    public Long countRecommendationsByPriority(Recommendation.RecommendationPriority priority) {
        return recommendationRepository.countByPriority(priority);
    }

    public Recommendation createRecommendation(Recommendation recommendation) {
        return recommendationRepository.save(recommendation);
    }

    public Recommendation updateRecommendation(Recommendation recommendation) {
        return recommendationRepository.save(recommendation);
    }

    public void deleteRecommendation(Long id) {
        recommendationRepository.deleteById(id);
    }

    public List<Recommendation> getLatestRecommendations() {
        return recommendationRepository.findLatestRecommendations();
    }
}
