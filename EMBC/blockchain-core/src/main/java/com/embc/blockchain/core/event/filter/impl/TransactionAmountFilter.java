package com.embc.blockchain.core.event.filter.impl;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransactionAmountFilter implements SmartContractEventFilter {
    
    private final double maxAmount = 1000000.0; // Default max amount
    
    @Override
    public String getFilterId() {
        return "transaction_amount";
    }
    
    public void setMaxAmount(double maxAmount) {
        if (maxAmount <= 0) {
            throw new IllegalArgumentException("Max amount must be positive");
        }
        this.maxAmount = maxAmount;
    }
    
    @Override
    public boolean shouldFilter(SmartContractEventDTO event) {
        String amount = event.getParameter("amount");
        if (amount == null) {
            return false; // Don't filter if amount is not present
        }
        
        try {
            double transactionAmount = Double.parseDouble(amount);
            return transactionAmount > maxAmount;
        } catch (NumberFormatException e) {
            return false; // Don't filter if amount is invalid
        }
    }
    
    @Override
    public String getFilterDescription() {
        return "Transaction amount filter (max: " + maxAmount + ")";
    }
}
