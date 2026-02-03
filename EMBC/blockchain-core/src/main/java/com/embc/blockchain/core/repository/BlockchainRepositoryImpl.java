package com.embc.blockchain.core.repository;

import com.embc.blockchain.core.model.Block;
import com.embc.blockchain.core.model.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

@Repository
public class BlockchainRepositoryImpl {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    public Optional<Block> findBlockByHash(String hash) {
        String jpql = "SELECT b FROM Block b WHERE b.hash = :hash";
        TypedQuery<Block> query = entityManager.createQuery(jpql, Block.class);
        query.setParameter("hash", hash);
        return query.getResultList().stream().findFirst();
    }
    
    public List<Block> findBlocksByMinerAndTimestamp(
            String minerAddress,
            long startTime,
            long endTime
    ) {
        String jpql = "SELECT b FROM Block b WHERE b.minerAddress = :miner " +
                     "AND b.timestamp BETWEEN :start AND :end";
        TypedQuery<Block> query = entityManager.createQuery(jpql, Block.class);
        query.setParameter("miner", minerAddress);
        query.setParameter("start", startTime);
        query.setParameter("end", endTime);
        return query.getResultList();
    }
    
    public List<Transaction> findTransactionsByAmountRange(
            double minAmount,
            double maxAmount
    ) {
        String jpql = "SELECT t FROM Transaction t WHERE t.amount BETWEEN :min AND :max";
        TypedQuery<Transaction> query = entityManager.createQuery(jpql, Transaction.class);
        query.setParameter("min", minAmount);
        query.setParameter("max", maxAmount);
        return query.getResultList();
    }
    
    public List<Transaction> findTransactionsByTag(String tag) {
        String jpql = "SELECT t FROM Transaction t WHERE :tag MEMBER OF t.tags";
        TypedQuery<Transaction> query = entityManager.createQuery(jpql, Transaction.class);
        query.setParameter("tag", tag);
        return query.getResultList();
    }
    
    public List<Block> findBlocksByDifficulty(int minDifficulty) {
        String jpql = "SELECT b FROM Block b WHERE b.difficulty >= :minDifficulty";
        TypedQuery<Block> query = entityManager.createQuery(jpql, Block.class);
        query.setParameter("minDifficulty", minDifficulty);
        return query.getResultList();
    }
    
    public List<Transaction> findTransactionsByAssetType(String assetType) {
        String jpql = "SELECT t FROM Transaction t WHERE t.assetType = :assetType";
        TypedQuery<Transaction> query = entityManager.createQuery(jpql, Transaction.class);
        query.setParameter("assetType", assetType);
        return query.getResultList();
    }
    
    public List<Block> findBlocksByNetworkId(String networkId) {
        String jpql = "SELECT b FROM Block b WHERE b.networkId = :networkId";
        TypedQuery<Block> query = entityManager.createQuery(jpql, Block.class);
        query.setParameter("networkId", networkId);
        return query.getResultList();
    }
    
    public List<Transaction> findTransactionsByNetworkId(String networkId) {
        String jpql = "SELECT t FROM Transaction t WHERE t.networkId = :networkId";
        TypedQuery<Transaction> query = entityManager.createQuery(jpql, Transaction.class);
        query.setParameter("networkId", networkId);
        return query.getResultList();
    }
}
