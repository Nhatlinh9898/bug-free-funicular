package com.embc.blockchain.core.service;

import com.embc.blockchain.core.dto.TransactionDTO;
import com.embc.blockchain.core.model.Transaction;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {
    
    private final BlockchainService blockchainService;
    private final MonitoringService monitoringService;

    public TransactionDTO createTransaction(TransactionDTO transactionDTO) {
        long startTime = System.currentTimeMillis();
        TransactionDTO result = blockchainService.addTransaction(transactionDTO);
        monitoringService.recordTransactionTime(System.currentTimeMillis() - startTime);
        return result;
    }

    public TransactionDTO getTransaction(String id) {
        return blockchainService.getTransactionById(id);
    }

    public List<TransactionDTO> getTransactionsByAddress(String address) {
        return blockchainService.getAllTransactions()
                .stream()
                .filter(tx -> tx.getFromAddress().equals(address) || tx.getToAddress().equals(address))
                .collect(Collectors.toList());
    }

    public List<TransactionDTO> getPendingTransactions() {
        return blockchainService.getAllTransactions()
                .stream()
                .filter(tx -> tx.getStatus().equals("pending"))
                .collect(Collectors.toList());
    }

    public boolean validateTransaction(String id) {
        return blockchainService.validateTransaction(id);
    }

    public double calculateBalance(String address) {
        List<TransactionDTO> transactions = getTransactionsByAddress(address);
        double balance = 0;
        
        for (TransactionDTO tx : transactions) {
            if (tx.getToAddress().equals(address)) {
                balance += tx.getAmount().doubleValue();
            } else {
                balance -= tx.getAmount().doubleValue();
            }
        }
        
        return balance;
    }

    public List<TransactionDTO> getTransactionsByTimeRange(
            String address, 
            long startTime, 
            long endTime
    ) {
        return getTransactionsByAddress(address)
                .stream()
                .filter(tx -> tx.getTimestamp() >= startTime && tx.getTimestamp() <= endTime)
                .collect(Collectors.toList());
    }

    public List<TransactionDTO> getTransactionsByType(String type) {
        return blockchainService.getAllTransactions()
                .stream()
                .filter(tx -> tx.getTransactionType().equals(type))
                .collect(Collectors.toList());
    }
}
