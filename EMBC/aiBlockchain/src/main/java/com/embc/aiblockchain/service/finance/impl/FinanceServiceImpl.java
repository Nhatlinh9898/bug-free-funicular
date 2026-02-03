package com.embc.aiblockchain.service.finance.impl;

import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.model.finance.Account;
import com.embc.aiblockchain.model.finance.FinancialTransaction;
import com.embc.aiblockchain.repository.UserRepository;
import com.embc.aiblockchain.repository.finance.AccountRepository;
import com.embc.aiblockchain.repository.finance.FinancialTransactionRepository;
import com.embc.aiblockchain.service.finance.FinanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {
    
    private final AccountRepository accountRepository;
    private final FinancialTransactionRepository transactionRepository;
    private final UserRepository userRepository;
    
    @Override
    @Transactional
    public Account createAccount(Account account, Long createdBy) {
        // Validate account code uniqueness
        if (accountRepository.findByAccountCode(account.getAccountCode()).isPresent()) {
            throw new IllegalArgumentException("Account code already exists: " + account.getAccountCode());
        }
        
        // Set default values
        account.setBalance(BigDecimal.ZERO);
        account.setIsActive(true);
        
        // Save the account
        Account savedAccount = accountRepository.save(account);
        log.info("Created account: {} by user {}", savedAccount.getId(), createdBy);
        
        return savedAccount;
    }
    
    @Override
    @Transactional
    public Account updateAccount(Long id, Account account, Long updatedBy) {
        Account existingAccount = accountRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        
        // Update fields
        existingAccount.setName(account.getName());
        existingAccount.setDescription(account.getDescription());
        existingAccount.setAccountType(account.getAccountType());
        existingAccount.setIsActive(account.getIsActive());
        
        // Save the updated account
        Account updatedAccount = accountRepository.save(existingAccount);
        log.info("Updated account: {} by user {}", id, updatedBy);
        
        return updatedAccount;
    }
    
    @Override
    @Transactional
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException("Cannot delete account with non-zero balance");
        }
        
        accountRepository.delete(account);
        log.info("Deleted account: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Account getAccountByCode(String accountCode) {
        return accountRepository.findByAccountCode(accountCode)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with code: " + accountCode));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Account> searchAccounts(String searchTerm, Account.AccountType accountType, Boolean isActive) {
        return accountRepository.searchAccounts(searchTerm, accountType, isActive);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Account> getChartOfAccounts() {
        List<Account> topLevelAccounts = accountRepository.findByParentAccountIsNull();
        
        // Build hierarchical structure
        List<Account> chart = new ArrayList<>();
        for (Account parent : topLevelAccounts) {
            chart.add(parent);
            List<Account> children = accountRepository.findByParentAccountId(parent.getId());
            chart.addAll(children);
        }
        
        return chart;
    }
    
    @Override
    @Transactional
    public FinancialTransaction recordTransaction(FinancialTransaction transaction, Long performedBy) {
        // Validate account exists
        Account account = accountRepository.findById(transaction.getAccount().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + transaction.getAccount().getId()));
        
        if (!account.getIsActive()) {
            throw new IllegalStateException("Cannot record transaction for inactive account");
        }
        
        // Set performed by user
        User user = userRepository.findById(performedBy)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + performedBy));
        transaction.setCreatedBy(user);
        
        // Set posting date if not set
        if (transaction.getPostingDate() == null) {
            transaction.setPostingDate(LocalDate.now());
        }
        
        // Update account balance
        BigDecimal newBalance = account.getBalance();
        switch (transaction.getTransactionType()) {
            case REVENUE:
            case INTEREST_INCOME:
            case OTHER_INCOME:
            case CAPITAL_CONTRIBUTION:
                newBalance = account.getAccountType().isAssetOrExpense() 
                    ? newBalance.subtract(transaction.getAmount())
                    : newBalance.add(transaction.getAmount());
                break;
            case COST_OF_GOODS_SOLD:
            case SALARY_EXPENSE:
            case RENT_EXPENSE:
            case UTILITY_EXPENSE:
            case TAX_EXPENSE:
            case INTEREST_EXPENSE:
            case OTHER_EXPENSE:
            case DIVIDEND_PAID:
                newBalance = account.getAccountType().isAssetOrExpense() 
                    ? newBalance.add(transaction.getAmount())
                    : newBalance.subtract(transaction.getAmount());
                break;
            case ASSET_PURCHASE:
            case LOAN_RECEIVED:
                newBalance = account.getAccountType().isAssetOrExpense() 
                    ? newBalance.add(transaction.getAmount())
                    : newBalance.subtract(transaction.getAmount());
                break;
            case LOAN_REPAYMENT:
            case ASSET_DEPRECIATION:
                newBalance = account.getAccountType().isAssetOrExpense() 
                    ? newBalance.subtract(transaction.getAmount())
                    : newBalance.add(transaction.getAmount());
                break;
            case ADJUSTMENT:
                newBalance = account.getAccountType().isAssetOrExpense() 
                    ? newBalance.add(transaction.getAmount())
                    : newBalance.subtract(transaction.getAmount());
                break;
        }
        
        // Save transaction
        FinancialTransaction savedTransaction = transactionRepository.save(transaction);
        
        // Update account balance
        account.setBalance(newBalance);
        accountRepository.save(account);
        
        log.info("Recorded {} transaction for account {}: {}", 
                transaction.getTransactionType(), account.getAccountCode(), transaction.getAmount());
        
        return savedTransaction;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<FinancialTransaction> searchTransactions(Long accountId, LocalDate startDate, 
                                                       LocalDate endDate, 
                                                       FinancialTransaction.TransactionType type, 
                                                       Pageable pageable) {
        return transactionRepository.searchTransactions(accountId, startDate, endDate, type, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<FinancialTransaction> getAccountStatement(Long accountId, LocalDate startDate, LocalDate endDate) {
        return transactionRepository.findAccountStatement(accountId, startDate, endDate);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getTrialBalance(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> trialBalance = new HashMap<>();
        
        // Get transaction summary by type
        List<Object[]> transactionSummary = transactionRepository.getTransactionSummaryByType(startDate, endDate);
        
        // Process summary
        Map<String, BigDecimal> debits = new HashMap<>();
        Map<String, BigDecimal> credits = new HashMap<>();
        
        for (Object[] row : transactionSummary) {
            FinancialTransaction.TransactionType type = (FinancialTransaction.TransactionType) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            
            // Determine if it's a debit or credit
            boolean isDebit = type.isDebit();
            Map<String, BigDecimal> targetMap = isDebit ? debits : credits;
            
            targetMap.put(type.name(), amount);
        }
        
        trialBalance.put("debits", debits);
        trialBalance.put("credits", credits);
        
        // Calculate totals
        BigDecimal totalDebits = debits.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredits = credits.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        trialBalance.put("totalDebits", totalDebits);
        trialBalance.put("totalCredits", totalCredits);
        trialBalance.put("difference", totalDebits.subtract(totalCredits));
        
        return trialBalance;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getBalanceSheet(LocalDate asOfDate) {
        Map<String, Object> balanceSheet = new HashMap<>();
        
        // Get asset balances
        List<Account.AccountType> assetTypes = Arrays.asList(
            Account.AccountType.CURRENT_ASSET,
            Account.AccountType.FIXED_ASSET,
            Account.AccountType.INTANGIBLE_ASSET,
            Account.AccountType.PREPAID_EXPENSE
        );
        
        Map<String, BigDecimal> assets = getAccountTypeBalances(assetTypes);
        balanceSheet.put("assets", assets);
        
        // Get liability balances
        List<Account.AccountType> liabilityTypes = Arrays.asList(
            Account.AccountType.CURRENT_LIABILITY,
            Account.AccountType.LONG_TERM_LIABILITY
        );
        
        Map<String, BigDecimal> liabilities = getAccountTypeBalances(liabilityTypes);
        balanceSheet.put("liabilities", liabilities);
        
        // Get equity balances
        List<Account.AccountType> equityTypes = Arrays.asList(
            Account.AccountType.EQUITY,
            Account.AccountType.RETAINED_EARNINGS
        );
        
        Map<String, BigDecimal> equity = getAccountTypeBalances(equityTypes);
        balanceSheet.put("equity", equity);
        
        // Calculate totals
        BigDecimal totalAssets = assets.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalLiabilities = liabilities.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalEquity = equity.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        balanceSheet.put("totalAssets", totalAssets);
        balanceSheet.put("totalLiabilities", totalLiabilities);
        balanceSheet.put("totalEquity", totalEquity);
        
        return balanceSheet;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getIncomeStatement(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> incomeStatement = new HashMap<>();
        
        // Get revenue balances
        List<Account.AccountType> revenueTypes = Arrays.asList(
            Account.AccountType.REVENUE,
            Account.AccountType.INTEREST_INCOME,
            Account.AccountType.OTHER_INCOME
        );
        
        Map<String, BigDecimal> revenues = getPeriodTotals(revenueTypes, startDate, endDate);
        incomeStatement.put("revenues", revenues);
        
        // Get expense balances
        List<Account.AccountType> expenseTypes = Arrays.asList(
            Account.AccountType.COST_OF_GOODS_SOLD,
            Account.AccountType.SALARY_EXPENSE,
            Account.AccountType.RENT_EXPENSE,
            Account.AccountType.UTILITY_EXPENSE,
            Account.AccountType.TAX_EXPENSE,
            Account.AccountType.INTEREST_EXPENSE,
            Account.AccountType.OTHER_EXPENSE
        );
        
        Map<String, BigDecimal> expenses = getPeriodTotals(expenseTypes, startDate, endDate);
        incomeStatement.put("expenses", expenses);
        
        // Calculate totals
        BigDecimal totalRevenue = revenues.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalExpenses = expenses.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal netIncome = totalRevenue.subtract(totalExpenses);
        
        incomeStatement.put("totalRevenue", totalRevenue);
        incomeStatement.put("totalExpenses", totalExpenses);
        incomeStatement.put("netIncome", netIncome);
        
        return incomeStatement;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCashFlowStatement(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> cashFlow = new HashMap<>();
        
        // Operating activities
        Map<String, BigDecimal> operating = new HashMap<>();
        
        // Get net income from income statement
        Map<String, Object> incomeStatement = getIncomeStatement(startDate, endDate);
        BigDecimal netIncome = (BigDecimal) incomeStatement.get("netIncome");
        operating.put("netIncome", netIncome);
        
        // Add back non-cash expenses
        List<Account.AccountType> nonCashExpenses = Arrays.asList(
            Account.AccountType.ASSET_DEPRECIATION
        );
        
        Map<String, BigDecimal> nonCash = getPeriodTotals(nonCashExpenses, startDate, endDate);
        nonCash.forEach((type, amount) -> operating.put(type.name(), amount));
        
        // Calculate operating cash flow
        BigDecimal operatingCashFlow = nonCash.values().stream()
            .reduce(netIncome, BigDecimal::add);
        
        operating.put("total", operatingCashFlow);
        cashFlow.put("operating", operating);
        
        // Investing activities
        Map<String, BigDecimal> investing = new HashMap<>();
        
        // Get asset purchases and disposals
        List<Account.AccountType> investingTypes = Arrays.asList(
            Account.AccountType.ASSET_PURCHASE
        );
        
        Map<String, BigDecimal> investingActivities = getPeriodTotals(investingTypes, startDate, endDate);
        investing.putAll(investingActivities);
        
        BigDecimal investingCashFlow = investingActivities.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        investing.put("total", investingCashFlow);
        cashFlow.put("investing", investing);
        
        // Financing activities
        Map<String, BigDecimal> financing = new HashMap<>();
        
        // Get financing activities
        List<Account.AccountType> financingTypes = Arrays.asList(
            Account.AccountType.LOAN_RECEIVED,
            Account.AccountType.LOAN_REPAYMENT,
            Account.AccountType.CAPITAL_CONTRIBUTION,
            Account.AccountType.DIVIDEND_PAID
        );
        
        Map<String, BigDecimal> financingActivities = getPeriodTotals(financingTypes, startDate, endDate);
        financing.putAll(financingActivities);
        
        BigDecimal financingCashFlow = financingActivities.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        financing.put("total", financingCashFlow);
        cashFlow.put("financing", financing);
        
        // Calculate net change in cash
        BigDecimal netChange = operatingCashFlow.add(investingCashFlow).add(financingCashFlow);
        cashFlow.put("netChange", netChange);
        
        return cashFlow;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getAccountAnalysis(Long accountId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> analysis = new HashMap<>();
        
        Account account = getAccountById(accountId);
        
        // Get account balance
        analysis.put("currentBalance", account.getBalance());
        
        // Get transaction history
        List<FinancialTransaction> transactions = getAccountStatement(accountId, startDate, endDate);
        analysis.put("transactions", transactions);
        
        // Calculate period totals
        BigDecimal totalDebit = transactions.stream()
            .filter(t -> t.getTransactionType().isDebit())
            .map(FinancialTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalCredit = transactions.stream()
            .filter(t -> !t.getTransactionType().isDebit())
            .map(FinancialTransaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        analysis.put("totalDebit", totalDebit);
        analysis.put("totalCredit", totalCredit);
        
        // Calculate average daily balance
        BigDecimal averageBalance = calculateAverageDailyBalance(accountId, startDate, endDate);
        analysis.put("averageBalance", averageBalance);
        
        return analysis;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCategoryAnalysis(Account.AccountType accountType, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Get accounts of this type
        List<Account> accounts = accountRepository.findByAccountType(accountType);
        
        // Get period totals
        Map<String, BigDecimal> totals = getPeriodTotals(Collections.singletonList(accountType), startDate, endDate);
        
        // Get account balances
        Map<Long, BigDecimal> balances = accounts.stream()
            .collect(Collectors.toMap(
                Account::getId,
                Account::getBalance
            ));
        
        analysis.put("total", totals.get(accountType.name()));
        analysis.put("balances", balances);
        analysis.put("accountCount", accounts.size());
        
        return analysis;
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getAccountBalance(Long accountId) {
        Account account = getAccountById(accountId);
        return account.getBalance();
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getCategoryBalance(Account.AccountType accountType) {
        List<Account> accounts = accountRepository.findByAccountType(accountType);
        return accounts.stream()
            .map(Account::getBalance)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getPeriodTotal(Account.AccountType accountType, LocalDate startDate, LocalDate endDate) {
        List<Object[]> totals = transactionRepository.getAccountTypeSummary(
            Collections.singletonList(accountType),
            startDate,
            endDate
        );
        
        if (totals.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        return (BigDecimal) totals.get(0)[1];
    }
    
    @Override
    @Transactional
    public void reconcileTransactions(Long accountId, LocalDate asOfDate, Long performedBy) {
        Account account = getAccountById(accountId);
        
        // Get all transactions up to asOfDate
        List<FinancialTransaction> transactions = getAccountStatement(accountId, null, asOfDate);
        
        // Calculate theoretical balance
        BigDecimal theoreticalBalance = BigDecimal.ZERO;
        for (FinancialTransaction transaction : transactions) {
            if (transaction.getTransactionType().isDebit()) {
                theoreticalBalance = account.getAccountType().isAssetOrExpense() 
                    ? theoreticalBalance.add(transaction.getAmount())
                    : theoreticalBalance.subtract(transaction.getAmount());
            } else {
                theoreticalBalance = account.getAccountType().isAssetOrExpense() 
                    ? theoreticalBalance.subtract(transaction.getAmount())
                    : theoreticalBalance.add(transaction.getAmount());
            }
        }
        
        // Update transactions as reconciled
        for (FinancialTransaction transaction : transactions) {
            transaction.setIsReconciled(true);
        }
        
        // Update account balance if needed
        if (!theoreticalBalance.equals(account.getBalance())) {
            FinancialTransaction adjustment = new FinancialTransaction();
            adjustment.setAccount(account);
            adjustment.setTransactionDate(asOfDate);
            adjustment.setPostingDate(asOfDate);
            adjustment.setTransactionType(FinancialTransaction.TransactionType.ADJUSTMENT);
            adjustment.setAmount(theoreticalBalance.subtract(account.getBalance()));
            adjustment.setDescription("Reconciliation adjustment");
            
            recordTransaction(adjustment, performedBy);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isAccountReconciled(Long accountId, LocalDate asOfDate) {
        Account account = getAccountById(accountId);
        
        // Get all transactions up to asOfDate
        List<FinancialTransaction> transactions = getAccountStatement(accountId, null, asOfDate);
        
        // Check if all transactions are reconciled
        return transactions.stream()
            .allMatch(t -> t.getIsReconciled() != null && t.getIsReconciled());
    }
    
    private Map<String, BigDecimal> getAccountTypeBalances(List<Account.AccountType> types) {
        List<Account> accounts = accountRepository.findByAccountTypes(types);
        return accounts.stream()
            .collect(Collectors.toMap(
                a -> a.getAccountType().name(),
                Account::getBalance,
                BigDecimal::add
            ));
    }
    
    private Map<String, BigDecimal> getPeriodTotals(List<Account.AccountType> types, LocalDate startDate, LocalDate endDate) {
        List<Object[]> totals = transactionRepository.getAccountTypeSummary(types, startDate, endDate);
        return totals.stream()
            .collect(Collectors.toMap(
                row -> ((Account.AccountType) row[0]).name(),
                row -> (BigDecimal) row[1]
            ));
    }
    
    private BigDecimal calculateAverageDailyBalance(Long accountId, LocalDate startDate, LocalDate endDate) {
        List<FinancialTransaction> transactions = getAccountStatement(accountId, startDate, endDate);
        
        if (transactions.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal total = BigDecimal.ZERO;
        LocalDate current = startDate;
        
        while (!current.isAfter(endDate)) {
            BigDecimal balance = getAccountBalanceAt(accountId, current);
            total = total.add(balance);
            current = current.plusDays(1);
        }
        
        long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return total.divide(BigDecimal.valueOf(days), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    private BigDecimal getAccountBalanceAt(Long accountId, LocalDate date) {
        List<FinancialTransaction> transactions = getAccountStatement(accountId, null, date);
        BigDecimal balance = BigDecimal.ZERO;
        
        for (FinancialTransaction transaction : transactions) {
            if (transaction.getTransactionType().isDebit()) {
                balance = balance.add(transaction.getAmount());
            } else {
                balance = balance.subtract(transaction.getAmount());
            }
        }
        
        return balance;
    }
}
