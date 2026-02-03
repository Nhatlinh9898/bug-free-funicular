package com.embc.aiblockchain.repository;

import com.embc.aiblockchain.model.AIModel;
import com.embc.aiblockchain.model.ModelRating;
import com.embc.aiblockchain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ModelRatingRepository extends JpaRepository<ModelRating, Long> {
    List<ModelRating> findByModel(AIModel model);
    Optional<ModelRating> findByModelAndUser(AIModel model, User user);
    
    @Query("SELECT AVG(r.rating) FROM ModelRating r WHERE r.model = :model")
    Double getAverageRatingByModel(@Param("model") AIModel model);
    
    @Query("SELECT COUNT(r) FROM ModelRating r WHERE r.model = :model")
    Long getRatingCountByModel(@Param("model") AIModel model);
}
