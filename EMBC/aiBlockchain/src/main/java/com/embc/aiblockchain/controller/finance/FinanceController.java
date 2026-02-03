package com.embc.aiblockchain.controller.finance;

import com.embc.aiblockchain.dto.finance.AccountRequest;
import com.embc.aiblockchain.dto.finance.FinancialTransactionRequest;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.finance.Account;
import com.embc.aiblockchain.model.finance.FinancialTransaction;
import com.embc.aiblockchain.security.CurrentUser;
import com.embc.aiblockchain.security.UserPrincipal;
import com.embc.aiblockchain.service.finance.FinanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Tag(name = "Financial Management", description = "APIs for managing financial accounts and transactions")
@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
@Validated
public class FinanceController {
    
    private final FinanceService financeService;
    
    // Account Management
    @Operation(summary = "Create a new account")
    @PostMapping("/accounts")
    @PreAuthorize("hasRole('ADMIN') or hasRole('FINANCE_MANAGER')")
    public ResponseEntity<Account> createAccount(
        @RequestBody @Validated AccountRequest request,
        @CurrentUser UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(financeService.createAccount(convertToAccount(request), currentUser.getId()));
    }
    
    @Operation(summary = "Update an account")
    @PutMapping("/accounts/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('FINANCE_MANAGER')")
    public ResponseEntity<Account> updateAccount(
        @PathVariable Long id,
        @RequestBody @Validated AccountRequest request,
        @CurrentUser UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(financeService.updateAccount(id, convertToAccount(request), currentUser.getId()));
    }
    
    @Operation(summary = "Delete an account")
    @DeleteMapping("/accounts/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAccount(
        @PathVariable Long id
    ) {
        financeService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "Get an account by ID")
    @GetMapping("/accounts/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Account> getAccountById(
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(financeService.getAccountById(id));
    }
    
    @Operation(summary = "Get an account by code")
    @GetMapping("/accounts/code/{code}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Account> getAccountByCode(
        @PathVariable String code
    ) {
        return ResponseEntity.ok(financeService.getAccountByCode(code));
    }
    
    @Operation(summary = "Search accounts")
    @GetMapping("/accounts")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Account>> searchAccounts(
        @RequestParam(required = false) String searchTerm,
        @RequestParam(required = false) Account.AccountType accountType,
        @RequestParam(required = false) Boolean isActive
    ) {
        return ResponseEntity.ok(financeService.searchAccounts(searchTerm, accountType, isActive));
    }
    
    @Operation(summary = "Get chart of accounts")
    @GetMapping("/chart-of-accounts")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Account>> getChartOfAccounts() {
        return ResponseEntity.ok(financeService.getChartOfAccounts());
    }
    
    // Financial Transactions
    @Operation(summary = "Record a financial transaction")
    @PostMapping("/transactions")
    @PreAuthorize("hasRole('ADMIN') or hasRole('FINANCE_MANAGER')")
    public ResponseEntity<FinancialTransaction> recordTransaction(
        @RequestBody @Validated FinancialTransactionRequest request,
        @CurrentUser UserPrincipal currentUser
    ) {
        return ResponseEntity.ok(financeService.recordTransaction(convertToTransaction(request), currentUser.getId()));
    }
    
    @Operation(summary = "Search financial transactions")
    @GetMapping("/transactions")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<FinancialTransaction>> searchTransactions(
        @RequestParam(required = false) Long accountId,
        @RequestParam(required = false) LocalDate startDate,
        @RequestParam(required = false) LocalDate endDate,
        @RequestParam(required = false) FinancialTransaction.TransactionType type,
        @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(financeService.searchTransactions(accountId, startDate, endDate, type, pageable));
    }
    
    @Operation(summary = "Get account statement")
    @GetMapping("/accounts/{id}/statement")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<FinancialTransaction>> getAccountStatement(
        @PathVariable Long id,
        @RequestParam(required = false) LocalDate startDate,
        @RequestParam(required = false) LocalDate endDate
    ) {
        return ResponseEntity.ok(financeService.getAccountStatement(id, startDate, endDate));
    }
    
    // Financial Reports
    @Operation(summary = "Get trial balance")
    @GetMapping("/reports/trial-balance")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<FinancialReportResponse> getTrialBalance(
        @RequestParam(required = false) LocalDate startDate,
        @RequestParam(required = false) LocalDate endDate
    ) {
        return ResponseEntity.ok(financeService.getTrialBalance(startDate, endDate));
    }
    
    @Operation(summary = "Get balance sheet")
    @GetMapping("/reports/balance-sheet")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<FinancialReportResponse> getBalanceSheet(
        @RequestParam LocalDate asOfDate
    ) {
        return ResponseEntity.ok(financeService.getBalanceSheet(asOfDate));
    }
    
    @Operation(summary = "Get income statement")
    @GetMapping("/reports/income-statement")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<FinancialReportResponse> getIncomeStatement(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(financeService.getIncomeStatement(startDate, endDate));
    }
    
    @Operation(summary = "Get cash flow statement")
    @GetMapping("/reports/cash-flow")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<FinancialReportResponse> getCashFlowStatement(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(financeService.getCashFlowStatement(startDate, endDate));
    }
    
    @Operation(summary = "Get financial ratios")
    @GetMapping("/reports/ratios")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<FinancialReportResponse> getFinancialRatios(
        @RequestParam LocalDate asOfDate
    ) {
        return ResponseEntity.ok(financeService.getFinancialRatios(asOfDate));
    }
    
    @Operation(summary = "Get financial performance metrics")
    @GetMapping("/reports/metrics")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<FinancialReportResponse> getFinancialMetrics(
        @RequestParam LocalDate startDate,
        @RequestParam LocalDate endDate
    ) {
        return ResponseEntity.ok(financeService.getFinancialMetrics(startDate, endDate));
    }
    
    // Account Analysis
    @Operation(summary = "Get account analysis")
    @GetMapping("/accounts/{id}/analysis")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<FinancialReportResponse> getAccountAnalysis(
        @PathVariable Long id,
        @RequestParam(required = false) LocalDate startDate,
        @RequestParam(required = false) LocalDate endDate
    ) {
        return ResponseEntity.ok(financeService.getAccountAnalysis(id, startDate, endDate));
    }
    
    @Operation(summary = "Get category analysis")
    @GetMapping("/accounts/analysis/category/{type}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<FinancialReportResponse> getCategoryAnalysis(
        @PathVariable Account.AccountType type,
        @RequestParam(required = false) LocalDate startDate,
        @RequestParam(required = false) LocalDate endDate
    ) {
        return ResponseEntity.ok(financeService.getCategoryAnalysis(type, startDate, endDate));
    }
    
    // Account Balances
    @Operation(summary = "Get account balance")
    @GetMapping("/accounts/{id}/balance")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BigDecimal> getAccountBalance(
        @PathVariable Long id
    ) {
        return ResponseEntity.ok(financeService.getAccountBalance(id));
    }
    
    @Operation(summary = "Get category balance")
    @GetMapping("/accounts/balance/category/{type}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BigDecimal> getCategoryBalance(
        @PathVariable Account.AccountType type
    ) {
        return ResponseEntity.ok(financeService.getCategoryBalance(type));
    }
    
    @Operation(summary = "Get period total for account type")
    @GetMapping("/accounts/total/category/{type}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BigDecimal> getPeriodTotal(
        @PathVariable Account.AccountType type,
        @RequestParam(required = false) LocalDate startDate,
        @RequestParam(required = false) LocalDate endDate
    ) {
        return ResponseEntity.ok(financeService.getPeriodTotal(type, startDate, endDate));
    }
    
    // Reconciliation
    @Operation(summary = "Reconcile account transactions")
    @PostMapping("/accounts/{id}/reconcile")
    @PreAuthorize("hasRole('ADMIN') or hasRole('FINANCE_MANAGER')")
    public ResponseEntity<Void> reconcileTransactions(
        @PathVariable Long id,
        @RequestParam LocalDate asOfDate,
        @CurrentUser UserPrincipal currentUser
    ) {
        financeService.reconcileTransactions(id, asOfDate, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
    
    @Operation(summary = "Check if account is reconciled")
    @GetMapping("/accounts/{id}/reconciled")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Boolean> isAccountReconciled(
        @PathVariable Long id,
        @RequestParam LocalDate asOfDate
    ) {
        return ResponseEntity.ok(financeService.isAccountReconciled(id, asOfDate));
    }
    
    // Audit Trail
    @Operation(summary = "Get account audit trail")
    @GetMapping("/accounts/{id}/audit")
    @PreAuthorize("hasRole('ADMIN') or hasRole('FINANCE_MANAGER')")
    public ResponseEntity<List<Map<String, Object>>> getAccountAuditTrail(
        @PathVariable Long id,
        @RequestParam(required = false) LocalDate startDate,
        @RequestParam(required = false) LocalDate endDate
    ) {
        return ResponseEntity.ok(financeService.getAccountAuditTrail(id, startDate, endDate));
    }
    
    @Operation(summary = "Export financial report")
    @PostMapping("/reports/export")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<byte[]> exportFinancialReport(
        @RequestParam String reportType,
        @RequestParam(required = false) LocalDate startDate,
        @RequestParam(required = false) LocalDate endDate,
        @RequestParam(required = false) LocalDate asOfDate
    ) {
        return ResponseEntity.ok(financeService.exportFinancialReport(reportType, startDate, endDate, asOfDate));
    }
    
    // Helper methods
    private Account convertToAccount(AccountRequest request) {
        Account account = new Account();
        account.setAccountCode(request.getAccountCode());
        account.setName(request.getName());
        account.setDescription(request.getDescription());
        account.setAccountType(request.getAccountType());
        account.setParentId(request.getParentId());
        account.setBalance(request.getBalance());
        account.setIsActive(request.getIsActive());
        account.setCreatedAt(request.getCreatedAt());
        account.setUpdatedAt(request.getUpdatedAt());
        return account;
    }

    private FinancialTransaction convertToTransaction(FinancialTransactionRequest request) {
        FinancialTransaction transaction = new FinancialTransaction();
        transaction.setAccount(new Account());
        transaction.getAccount().setId(request.getAccountId());
        transaction.setTransactionType(request.getTransactionType());
        transaction.setAmount(request.getAmount());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setPostingDate(request.getPostingDate());
        transaction.setReferenceNumber(request.getReferenceNumber());
        transaction.setDescription(request.getDescription());
        transaction.setReconciled(request.isReconciled());
        return transaction;
    }
}

    private Account convertToAccount(AccountRequest request) {
        Account account = new Account();
        account.setAccountCode(request.getAccountCode());
        account.setName(request.getName());
        account.setDescription(request.getDescription());
        account.setAccountType(request.getAccountType());
        account.setParentId(request.getParentId());
        account.setBalance(request.getBalance());
        account.setIsActive(request.getIsActive());
        account.setCreatedAt(request.getCreatedAt());
        account.setUpdatedAt(request.getUpdatedAt());
        return account;
    }

    private FinancialTransaction convertToTransaction(FinancialTransactionRequest request) {
        FinancialTransaction transaction = new FinancialTransaction();
        transaction.setAccount(new Account());
        transaction.getAccount().setId(request.getAccountId());
        transaction.setTransactionType(request.getTransactionType());
        transaction.setAmount(request.getAmount());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setPostingDate(request.getPostingDate());
        transaction.setReferenceNumber(request.getReferenceNumber());
        transaction.setDescription(request.getDescription());
        transaction.setReconciled(request.isReconciled());
        return transaction;
    }
}
