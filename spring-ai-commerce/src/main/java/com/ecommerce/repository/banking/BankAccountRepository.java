package com.ecommerce.repository.banking;

import com.ecommerce.model.banking.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    List<BankAccount> findByUserId(Long userId);
    Optional<BankAccount> findByAccountNumber(String accountNumber);
    boolean existsByAccountNumber(String accountNumber);
    
    @Query("SELECT ba FROM BankAccount ba WHERE ba.user.id = :userId AND ba.isActive = true")
    List<BankAccount> findActiveAccountsByUserId(@Param("userId") Long userId);
    
    @Query("SELECT ba FROM BankAccount ba WHERE ba.user.id = :userId AND ba.accountType = :accountType")
    List<BankAccount> findByUserIdAndAccountType(
            @Param("userId") Long userId,
            @Param("accountType") BankAccount.AccountType accountType
    );
}
