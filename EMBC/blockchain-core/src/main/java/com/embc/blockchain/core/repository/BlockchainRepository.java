package com.embc.blockchain.core.repository;

import com.embc.blockchain.core.model.Block;
import com.embc.blockchain.core.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlockchainRepository extends JpaRepository<Block, String> {
    
    @Query("SELECT b FROM Block b WHERE b.hash = :hash")
    Optional<Block> findByHash(@Param("hash") String hash);
    
    @Query("SELECT b FROM Block b WHERE b.height = :height")
    Optional<Block> findByHeight(@Param("height") int height);
    
    @Query("SELECT b FROM Block b WHERE b.minerAddress = :miner")
    List<Block> findByMiner(@Param("miner") String minerAddress);
    
    @Query("SELECT b FROM Block b WHERE b.timestamp BETWEEN :start AND :end")
    List<Block> findByTimestampBetween(
            @Param("start") long startTime,
            @Param("end") long endTime
    );
    
    @Query("SELECT t FROM Transaction t WHERE t.id = :id")
    Optional<Transaction> findTransactionById(@Param("id") String id);
    
    @Query("SELECT t FROM Transaction t WHERE t.fromAddress = :address OR t.toAddress = :address")
    List<Transaction> findTransactionsByAddress(@Param("address") String address);
    
    @Query("SELECT t FROM Transaction t WHERE t.timestamp BETWEEN :start AND :end")
    List<Transaction> findTransactionsByTimestampBetween(
            @Param("start") long startTime,
            @Param("end") long endTime
    );
    
    @Query("SELECT t FROM Transaction t WHERE t.status = :status")
    List<Transaction> findTransactionsByStatus(@Param("status") String status);
    
    @Query("SELECT t FROM Transaction t WHERE t.transactionType = :type")
    List<Transaction> findTransactionsByType(@Param("type") String type);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = 'pending'")
    long countPendingTransactions();
    
    @Query("SELECT COUNT(b) FROM Block b")
    long countBlocks();
    
    @Query("SELECT MAX(b.height) FROM Block b")
    Optional<Integer> findMaxHeight();
}
