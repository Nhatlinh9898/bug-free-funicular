package com.embc.aiblockchain.repository.finance;

import com.embc.aiblockchain.model.finance.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    Optional<Account> findByAccountCode(String accountCode);
    
    List<Account> findByAccountType(Account.AccountType accountType);
    
    List<Account> findByParentAccountIsNull();
    
    List<Account> findByParentAccountId(Long parentId);
    
    @Query("SELECT a FROM Account a WHERE " +
           "(:searchTerm IS NULL OR " +
           "LOWER(a.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(a.accountCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(a.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "AND (:accountType IS NULL OR a.accountType = :accountType) " +
           "AND (a.isActive = :isActive OR :isActive IS NULL)")
    List<Account> searchAccounts(
        @Param("searchTerm") String searchTerm,
        @Param("accountType") Account.AccountType accountType,
        @Param("isActive") Boolean isActive
    );
    
    @Query("SELECT a FROM Account a WHERE a.accountType IN :accountTypes")
    List<Account> findByAccountTypes(@Param("accountTypes") List<Account.AccountType> accountTypes);
}
