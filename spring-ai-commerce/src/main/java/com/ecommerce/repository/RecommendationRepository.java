package com.ecommerce.repository;

import com.ecommerce.model.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    List<Recommendation> findByStatus(Recommendation.RecommendationStatus status);
    List<Recommendation> findByPriority(Recommendation.RecommendationPriority priority);
    List<Recommendation> findByType(Recommendation.RecommendationType type);
    List<Recommendation> findByAffectedNode(String node);
    
    @Query("SELECT r FROM Recommendation r WHERE r.completedAt IS NULL")
    List<Recommendation> findPendingRecommendations();
    
    @Query("SELECT r FROM Recommendation r WHERE r.completedAt IS NOT NULL ORDER BY r.completedAt DESC")
    List<Recommendation> findCompletedRecommendations();
    
    @Query("SELECT COUNT(r) FROM Recommendation r WHERE r.status = :status")
    Long countByStatus(@Param("status") Recommendation.RecommendationStatus status);
    
    @Query("SELECT COUNT(r) FROM Recommendation r WHERE r.priority = :priority")
    Long countByPriority(@Param("priority") Recommendation.RecommendationPriority priority);
    
    @Query("SELECT r FROM Recommendation r ORDER BY r.createdAt DESC")
    List<Recommendation> findLatestRecommendations();
}
