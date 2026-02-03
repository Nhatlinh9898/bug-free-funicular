package com.ecommerce.repository;

import com.ecommerce.model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, String> {
    
    Optional<Wallet> findByUserId(String userId);
    
    @Query("SELECT w FROM Wallet w WHERE w.balance >= :amount")
    List<Wallet> findWalletsWithBalance(@Param("amount") double amount);
    
    @Query("SELECT w FROM Wallet w WHERE w.frozen = false")
    List<Wallet> findActiveWallets();
    
    @Query("SELECT w FROM Wallet w WHERE w.blockchainAddress IS NOT NULL")
    List<Wallet> findBlockchainWallets();
    
    @Query("SELECT w FROM Wallet w WHERE w.monthlySpending > :spending")
    List<Wallet> findHighSpendingWallets(@Param("spending") double spending);
    
    @Query("SELECT w FROM Wallet w WHERE w.savingsRate > :rate")
    List<Wallet> findHighSavingsWallets(@Param("rate") double rate);
    
    @Query("SELECT w FROM Wallet w WHERE w.transactions.size > 0 ORDER BY w.updatedAt DESC")
    List<Wallet> findRecentTransactions();
    
    @Query("SELECT w FROM Wallet w WHERE w.currency = :currency")
    List<Wallet> findByCurrency(@Param("currency") String currency);
}
