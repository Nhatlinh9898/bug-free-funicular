package com.embc.aiblockchain.service.finance;

import com.embc.aiblockchain.model.finance.Account;
import com.embc.aiblockchain.model.finance.FinancialTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface FinanceService {
    // Account Management
    Account createAccount(Account account, Long createdBy);
    Account updateAccount(Long id, Account account, Long updatedBy);
    void deleteAccount(Long id);
    Account getAccountById(Long id);
    Account getAccountByCode(String accountCode);
    List<Account> searchAccounts(String searchTerm, Account.AccountType accountType, Boolean isActive);
    List<Account> getChartOfAccounts();
    
    // Financial Transactions
    FinancialTransaction recordTransaction(FinancialTransaction transaction, Long performedBy);
    Page<FinancialTransaction> searchTransactions(Long accountId, LocalDate startDate, 
                                                LocalDate endDate, 
                                                FinancialTransaction.TransactionType type, 
                                                Pageable pageable);
    List<FinancialTransaction> getAccountStatement(Long accountId, LocalDate startDate, LocalDate endDate);
    
    // Financial Reports
    Map<String, Object> getTrialBalance(LocalDate startDate, LocalDate endDate);
    Map<String, Object> getBalanceSheet(LocalDate asOfDate);
    Map<String, Object> getIncomeStatement(LocalDate startDate, LocalDate endDate);
    Map<String, Object> getCashFlowStatement(LocalDate startDate, LocalDate endDate);
    
    // Account Analysis
    Map<String, Object> getAccountAnalysis(Long accountId, LocalDate startDate, LocalDate endDate);
    Map<String, Object> getCategoryAnalysis(Account.AccountType accountType, LocalDate startDate, LocalDate endDate);
    
    // Helper Methods
    BigDecimal getAccountBalance(Long accountId);
    BigDecimal getCategoryBalance(Account.AccountType accountType);
    BigDecimal getPeriodTotal(Account.AccountType accountType, LocalDate startDate, LocalDate endDate);
    
    // Reconciliation
    void reconcileTransactions(Long accountId, LocalDate asOfDate, Long performedBy);
    boolean isAccountReconciled(Long accountId, LocalDate asOfDate);
}
