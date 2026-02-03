package com.ecommerce.repository;

import com.ecommerce.model.AIModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AIModelRepository extends JpaRepository<AIModel, Long> {
    List<AIModel> findByStatus(String status);
    List<AIModel> findByNameContainingIgnoreCase(String name);
    List<AIModel> findByType(String type);
    AIModel findByModelId(String modelId);
}
