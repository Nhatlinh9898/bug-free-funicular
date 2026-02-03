package com.ecommerce.repository;

import com.ecommerce.model.Business;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BusinessRepository extends JpaRepository<Business, String> {
    
    Optional<Business> findByName(String name);
    
    List<Business> findByCategory(String category);
    
    List<Business> findByIndustry(String industry);
    
    @Query("SELECT b FROM Business b WHERE b.description LIKE %:query% OR b.name LIKE %:query%")
    List<Business> searchBusinesses(@Param("query") String query);
    
    @Query("SELECT b FROM Business b WHERE b.featured = true")
    List<Business> findFeaturedBusinesses();
    
    @Query("SELECT b FROM Business b WHERE b.blockchainId IS NOT NULL")
    List<Business> findBlockchainBusinesses();
    
    @Query("SELECT b FROM Business b WHERE b.growthRate > :rate")
    List<Business> findHighGrowthBusinesses(@Param("rate") double rate);
    
    @Query("SELECT b FROM Business b WHERE b.profit > :profit")
    List<Business> findProfitableBusinesses(@Param("profit") double profit);
    
    @Query("SELECT b FROM Business b WHERE b.marketShare.size > 0")
    List<Business> findMarketLeadingBusinesses();
    
    @Query("SELECT b FROM Business b WHERE b.opportunityScore > :score")
    List<Business> findOpportunityBusinesses(@Param("score") double score);
    
    @Query("SELECT b FROM Business b WHERE b.riskScore < :score")
    List<Business> findLowRiskBusinesses(@Param("score") double score);
}
