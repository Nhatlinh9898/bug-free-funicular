package com.embc.blockchain.core.repository;

import com.embc.blockchain.core.model.SmartContract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SmartContractRepository extends JpaRepository<SmartContract, String> {
    
    @Query("SELECT c FROM SmartContract c WHERE c.address = :address")
    Optional<SmartContract> findByAddress(@Param("address") String address);
    
    @Query("SELECT c FROM SmartContract c WHERE c.creatorAddress = :creator")
    List<SmartContract> findByCreatorAddress(@Param("creator") String creatorAddress);
    
    @Query("SELECT c FROM SmartContract c WHERE c.networkId = :network")
    List<SmartContract> findByNetworkId(@Param("network") String networkId);
    
    @Query("SELECT c FROM SmartContract c WHERE :address MEMBER OF c.allowedAddresses")
    List<SmartContract> findByAllowedAddress(@Param("address") String address);
    
    @Query("SELECT c FROM SmartContract c WHERE :topic MEMBER OF c.eventTopics")
    List<SmartContract> findByEventTopic(@Param("topic") String topic);
    
    @Query("SELECT COUNT(c) FROM SmartContract c")
    long countContracts();
    
    @Query("SELECT c FROM SmartContract c WHERE c.status = :status")
    List<SmartContract> findByStatus(@Param("status") String status);
    
    @Query("SELECT c FROM SmartContract c WHERE c.creationDate BETWEEN :start AND :end")
    List<SmartContract> findByCreationDateBetween(
            @Param("start") Instant start,
            @Param("end") Instant end
    );
    
    @Query("SELECT c FROM SmartContract c WHERE c.lastModifiedDate BETWEEN :start AND :end")
    List<SmartContract> findByLastModifiedDateBetween(
            @Param("start") Instant start,
            @Param("end") Instant end
    );
    
    @Query("SELECT c FROM SmartContract c WHERE c.version = :version")
    List<SmartContract> findByVersion(@Param("version") String version);
    
    @Query("SELECT c FROM SmartContract c WHERE c.networkId = :network AND c.status = 'active'")
    List<SmartContract> findActiveContractsByNetwork(@Param("network") String networkId);
}
