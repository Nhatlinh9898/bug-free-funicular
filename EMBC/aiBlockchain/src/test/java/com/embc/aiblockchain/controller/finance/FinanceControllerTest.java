package com.embc.aiblockchain.controller.finance;

import com.embc.aiblockchain.dto.finance.AccountRequest;
import com.embc.aiblockchain.dto.finance.FinancialReportResponse;
import com.embc.aiblockchain.dto.finance.FinancialTransactionRequest;
import com.embc.aiblockchain.exception.ResourceNotFoundException;
import com.embc.aiblockchain.model.finance.Account;
import com.embc.aiblockchain.model.finance.FinancialTransaction;
import com.embc.aiblockchain.model.security.UserPrincipal;
import com.embc.aiblockchain.service.finance.FinanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FinanceControllerTest {
    
    @Mock
    private FinanceService financeService;
    
    @InjectMocks
    private FinanceController financeController;
    
    private Account testAccount;
    private FinancialTransaction testTransaction;
    private UserPrincipal testUser;
    private FinancialReportResponse testReport;
    
    @BeforeEach
    void setUp() {
        testAccount = Account.builder()
                .id(1L)
                .accountCode("1000")
                .name("Test Account")
                .accountType(Account.AccountType.ASSET)
                .balance(BigDecimal.TEN)
                .build();
                
        testTransaction = FinancialTransaction.builder()
                .id(1L)
                .account(testAccount)
                .transactionType(FinancialTransaction.TransactionType.DEBIT)
                .amount(BigDecimal.TEN)
                .build();
                
        testUser = new UserPrincipal(1L, "test@example.com", "Test User");
        
        testReport = FinancialReportResponse.builder()
                .reportType("BALANCE_SHEET")
                .reportDate(LocalDate.now())
                .totalAssets(BigDecimal.TEN)
                .totalLiabilities(BigDecimal.ZERO)
                .totalEquity(BigDecimal.TEN)
                .build();
    }
    
    @Test
    void testCreateAccount() {
        AccountRequest request = AccountRequest.builder()
                .accountCode("1000")
                .name("Test Account")
                .accountType(Account.AccountType.ASSET)
                .build();
                
        when(financeService.createAccount(any(Account.class), anyLong()))
                .thenReturn(testAccount);
                
        ResponseEntity<Account> response = financeController.createAccount(request, testUser);
        
        assertEquals(testAccount, response.getBody());
        verify(financeService).createAccount(any(Account.class), eq(1L));
    }
    
    @Test
    void testUpdateAccount() {
        AccountRequest request = AccountRequest.builder()
                .accountCode("1000")
                .name("Updated Account")
                .build();
                
        when(financeService.updateAccount(anyLong(), any(Account.class), anyLong()))
                .thenReturn(testAccount);
                
        ResponseEntity<Account> response = financeController.updateAccount(1L, request, testUser);
        
        assertEquals(testAccount, response.getBody());
        verify(financeService).updateAccount(eq(1L), any(Account.class), eq(1L));
    }
    
    @Test
    void testDeleteAccount() {
        doNothing().when(financeService).deleteAccount(anyLong());
        
        ResponseEntity<Void> response = financeController.deleteAccount(1L);
        
        assertEquals(204, response.getStatusCodeValue());
        verify(financeService).deleteAccount(eq(1L));
    }
    
    @Test
    void testGetAccountById() {
        when(financeService.getAccountById(anyLong()))
                .thenReturn(testAccount);
                
        ResponseEntity<Account> response = financeController.getAccountById(1L);
        
        assertEquals(testAccount, response.getBody());
        verify(financeService).getAccountById(eq(1L));
    }
    
    @Test
    void testSearchTransactions() {
        Page<FinancialTransaction> page = new PageImpl<>(Collections.singletonList(testTransaction));
        
        when(financeService.searchTransactions(anyLong(), any(LocalDate.class), any(LocalDate.class),
                any(FinancialTransaction.TransactionType.class), any()))
                .thenReturn(page);
                
        ResponseEntity<Page<FinancialTransaction>> response = financeController.searchTransactions(
                1L, LocalDate.now(), LocalDate.now(), FinancialTransaction.TransactionType.DEBIT, PageRequest.of(0, 10));
                
        assertEquals(page, response.getBody());
        verify(financeService).searchTransactions(eq(1L), any(LocalDate.class), any(LocalDate.class),
                eq(FinancialTransaction.TransactionType.DEBIT), any());
    }
    
    @Test
    void testRecordTransaction() {
        FinancialTransactionRequest request = FinancialTransactionRequest.builder()
                .accountId(1L)
                .transactionType(FinancialTransaction.TransactionType.DEBIT)
                .amount(BigDecimal.TEN)
                .build();
                
        when(financeService.recordTransaction(any(FinancialTransaction.class), anyLong()))
                .thenReturn(testTransaction);
                
        ResponseEntity<FinancialTransaction> response = financeController.recordTransaction(request, testUser);
        
        assertEquals(testTransaction, response.getBody());
        verify(financeService).recordTransaction(any(FinancialTransaction.class), eq(1L));
    }
    
    @Test
    void testGetAccountStatement() {
        when(financeService.getAccountStatement(anyLong(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(Collections.singletonList(testTransaction));
                
        ResponseEntity<List<FinancialTransaction>> response = financeController.getAccountStatement(
                1L, LocalDate.now(), LocalDate.now());
                
        assertEquals(1, response.getBody().size());
        verify(financeService).getAccountStatement(eq(1L), any(LocalDate.class), any(LocalDate.class));
    }
    
    @Test
    void testGetTrialBalance() {
        when(financeService.getTrialBalance(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(testReport);
                
        ResponseEntity<FinancialReportResponse> response = financeController.getTrialBalance(
                LocalDate.now(), LocalDate.now());
                
        assertNotNull(response.getBody());
        verify(financeService).getTrialBalance(any(LocalDate.class), any(LocalDate.class));
    }
    
    @Test
    void testGetBalanceSheet() {
        when(financeService.getBalanceSheet(any(LocalDate.class)))
                .thenReturn(testReport);
                
        ResponseEntity<FinancialReportResponse> response = financeController.getBalanceSheet(LocalDate.now());
        
        assertNotNull(response.getBody());
        verify(financeService).getBalanceSheet(any(LocalDate.class));
    }
    
    @Test
    void testGetIncomeStatement() {
        when(financeService.getIncomeStatement(any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(testReport);
                
        ResponseEntity<FinancialReportResponse> response = financeController.getIncomeStatement(
                LocalDate.now(), LocalDate.now());
                
        assertNotNull(response.getBody());
        verify(financeService).getIncomeStatement(any(LocalDate.class), any(LocalDate.class));
        request.setTransactionType(FinancialTransaction.TransactionType.REVENUE);
        request.setAmount(BigDecimal.valueOf(1000));
        request.setReferenceNumber("REF123");
        request.setDescription("Test transaction");
        request.setIsReconciled(false);
        return request;
    }

    private FinancialTransaction createTestFinancialTransaction() {
        FinancialTransaction transaction = new FinancialTransaction();
        transaction.setId(1L);
        transaction.setAccount(createTestAccount());
        transaction.setTransactionType(FinancialTransaction.TransactionType.REVENUE);
        transaction.setAmount(BigDecimal.valueOf(1000));
        transaction.setReferenceNumber("REF123");
        transaction.setDescription("Test transaction");
        transaction.setReconciled(false);
        return transaction;
    }

    private UserPrincipal createTestUserPrincipal() {
        return new UserPrincipal(1L, "test@example.com", "Test User", "password");
    }
}
