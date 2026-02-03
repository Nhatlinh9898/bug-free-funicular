package com.embc.blockchain.core.repository;

import com.embc.blockchain.core.model.SmartContractEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SmartContractEventRepository extends JpaRepository<SmartContractEvent, Long> {
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.id = :id")
    Optional<SmartContractEvent> findById(@Param("id") Long id);
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.contractAddress = :address")
    List<SmartContractEvent> findByContractAddress(@Param("address") String address);
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.eventName = :name")
    List<SmartContractEvent> findByEventName(@Param("name") String name);
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.topic = :topic")
    List<SmartContractEvent> findByTopic(@Param("topic") String topic);
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.transactionHash = :hash")
    List<SmartContractEvent> findByTransactionHash(@Param("hash") String hash);
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.blockHash = :hash")
    List<SmartContractEvent> findByBlockHash(@Param("hash") String hash);
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.blockNumber = :number")
    List<SmartContractEvent> findByBlockNumber(@Param("number") int number);
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.networkId = :network")
    List<SmartContractEvent> findByNetworkId(@Param("network") String networkId);
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.creationDate BETWEEN :start AND :end")
    List<SmartContractEvent> findByCreationDateBetween(
            @Param("start") Instant start,
            @Param("end") Instant end
    );
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.lastModifiedDate BETWEEN :start AND :end")
    List<SmartContractEvent> findByLastModifiedDateBetween(
            @Param("start") Instant start,
            @Param("end") Instant end
    );
    
    @Query("SELECT COUNT(e) FROM SmartContractEvent e")
    long countEvents();
    
    @Query("SELECT COUNT(e) FROM SmartContractEvent e WHERE e.contractAddress = :address")
    long countEventsByContract(@Param("address") String address);
    
    @Query("SELECT COUNT(e) FROM SmartContractEvent e WHERE e.topic = :topic")
    long countEventsByTopic(@Param("topic") String topic);
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.contractAddress = :address AND e.topic = :topic")
    List<SmartContractEvent> findByContractAndTopic(
            @Param("address") String address,
            @Param("topic") String topic
    );
    
    @Query("SELECT e FROM SmartContractEvent e WHERE e.contractAddress = :address AND e.eventName = :name")
    List<SmartContractEvent> findByContractAndEvent(
            @Param("address") String address,
            @Param("name") String name
    );
}
