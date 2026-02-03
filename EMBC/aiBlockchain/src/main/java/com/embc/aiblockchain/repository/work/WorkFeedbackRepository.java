package com.embc.aiblockchain.repository.work;

import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.model.work.WorkFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkFeedbackRepository extends JpaRepository<WorkFeedback, Long>, JpaSpecificationExecutor<WorkFeedback> {
    Page<WorkFeedback> findByCreatedBy(User user, Pageable pageable);
    
    @Query("SELECT f FROM WorkFeedback f JOIN f.recipients r WHERE r.id = :userId")
    Page<WorkFeedback> findByRecipient(@Param("userId") Long userId, Pageable pageable);
    
    @Query("SELECT f FROM WorkFeedback f WHERE f.anonymous = false AND f.status = 'OPEN'")
    Page<WorkFeedback> findPublicFeedbacks(Pageable pageable);
    
    @Query("SELECT f FROM WorkFeedback f WHERE f.anonymous = false AND f.rating IS NOT NULL")
    Page<WorkFeedback> findRatedFeedbacks(Pageable pageable);
    
    @Query("SELECT AVG(f.rating) FROM WorkFeedback f WHERE f.rating IS NOT NULL")
    Double getAverageRating();
}
