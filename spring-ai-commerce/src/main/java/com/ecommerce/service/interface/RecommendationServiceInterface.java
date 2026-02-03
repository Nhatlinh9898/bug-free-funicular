package com.ecommerce.service.interface;

import com.ecommerce.dto.RecommendationDTO;
import com.ecommerce.model.Recommendation;
import java.util.List;

public interface RecommendationServiceInterface {
    List<Recommendation> getAllRecommendations();
    List<Recommendation> getRecommendationsByStatus(Recommendation.RecommendationStatus status);
    List<Recommendation> getRecommendationsByPriority(Recommendation.RecommendationPriority priority);
    List<Recommendation> getRecommendationsByType(Recommendation.RecommendationType type);
    List<Recommendation> getRecommendationsByNode(String node);
    List<Recommendation> getPendingRecommendations();
    List<Recommendation> getCompletedRecommendations();
    Long countRecommendationsByStatus(Recommendation.RecommendationStatus status);
    Long countRecommendationsByPriority(Recommendation.RecommendationPriority priority);
    Recommendation createRecommendation(Recommendation recommendation);
    Recommendation updateRecommendation(Recommendation recommendation);
    void deleteRecommendation(Long id);
    List<Recommendation> getLatestRecommendations();
    
    // DTO-specific methods
    List<RecommendationDTO> getAllRecommendationsDTO();
    List<RecommendationDTO> getRecommendationsDTOByStatus(String status);
    List<RecommendationDTO> getRecommendationsDTOByPriority(String priority);
    List<RecommendationDTO> getRecommendationsDTOByType(String type);
    List<RecommendationDTO> getRecommendationsDTOByNode(String node);
    List<RecommendationDTO> getPendingRecommendationsDTO();
    List<RecommendationDTO> getCompletedRecommendationsDTO();
    List<RecommendationDTO> getLatestRecommendationsDTO();
    RecommendationDTO createRecommendationDTO(RecommendationDTO recommendationDTO);
    RecommendationDTO updateRecommendationDTO(RecommendationDTO recommendationDTO);
}
