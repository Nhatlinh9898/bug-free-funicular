package com.embc.aiblockchain.repository;

import com.embc.aiblockchain.model.AIModel;
import com.embc.aiblockchain.model.ModelPurchase;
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
public interface ModelPurchaseRepository extends JpaRepository<ModelPurchase, Long> {
    Page<ModelPurchase> findByBuyer(User buyer, Pageable pageable);
    List<ModelPurchase> findByModel(AIModel model);
    Optional<ModelPurchase> findByTransactionHash(String transactionHash);
    boolean existsByModelAndBuyer(AIModel model, User buyer);
    
    @Query("SELECT COUNT(p) > 0 FROM ModelPurchase p WHERE p.model = :model AND p.buyer = :buyer AND p.isActive = true")
    boolean hasActivePurchase(@Param("model") AIModel model, @Param("buyer") User buyer);
    
    @Query("SELECT p FROM ModelPurchase p WHERE p.model.owner = :owner")
    Page<ModelPurchase> findSalesByOwner(@Param("owner") User owner, Pageable pageable);
    
    @Query("SELECT COALESCE(SUM(p.price), 0) FROM ModelPurchase p WHERE p.model.owner = :owner")
    BigDecimal getTotalSalesByOwner(@Param("owner") User owner);
}
