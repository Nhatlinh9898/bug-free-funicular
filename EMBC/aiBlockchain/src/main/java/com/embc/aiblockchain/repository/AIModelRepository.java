package com.embc.aiblockchain.repository;

import com.embc.aiblockchain.model.AIModel;
import com.embc.aiblockchain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AIModelRepository extends JpaRepository<AIModel, Long> {
    List<AIModel> findByOwnerAddress(String ownerAddress);
    List<AIModel> findByIsAvailable(boolean isAvailable);
    Optional<AIModel> findByModelHash(String modelHash);
    
    // New methods
    Page<AIModel> findByIsPublicTrue(Pageable pageable);
    Page<AIModel> findByOwner(User owner, Pageable pageable);
    Page<AIModel> findByNameContainingIgnoreCase(String name, Pageable pageable);
    
    @Query("SELECT m FROM AIModel m WHERE m.owner.id = :ownerId AND m.isPublic = true")
    Page<AIModel> findPublicModelsByOwner(@Param("ownerId") Long ownerId, Pageable pageable);
    
    @Query("SELECT m FROM AIModel m WHERE m.owner.id = :ownerId AND m.isPublic = false")
    Page<AIModel> findPrivateModelsByOwner(@Param("ownerId") Long ownerId, Pageable pageable);
    
    @Query("SELECT m FROM AIModel m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(m.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<AIModel> search(@Param("query") String query, Pageable pageable);
}
