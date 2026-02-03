package com.ecommerce.repository;

import com.ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    List<User> findByRolesContaining(String role);
    
    @Query("SELECT u FROM User u WHERE u.name LIKE %:query% OR u.email LIKE %:query% OR u.username LIKE %:query%")
    List<User> searchUsers(@Param("query") String query);
    
    List<User> findByPreferencesContaining(@Param("category") String category);
    
    @Query("SELECT u FROM User u WHERE u.purchaseHistory.size > 0 ORDER BY u.lastLogin DESC")
    List<User> findActiveUsers();
    
    @Query("SELECT u FROM User u WHERE u.twoFactorEnabled = true")
    List<User> find2FAEnabledUsers();
    
    @Query("SELECT u FROM User u WHERE u.blockchainId IS NOT NULL")
    List<User> findBlockchainUsers();
    
    @Query("SELECT u FROM User u WHERE u.customerLifetimeValue > :value")
    List<User> findHighValueUsers(@Param("value") double value);
    
    @Query("SELECT u FROM User u WHERE u.averageSessionDuration > :duration")
    List<User> findEngagedUsers(@Param("duration") int duration);
}
