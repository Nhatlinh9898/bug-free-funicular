package com.embc.blockchain.core.event.filter.impl;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class TokenTransferFilter implements SmartContractEventFilter {
    
    private final BigDecimal maxDailyTransfer = new BigDecimal("1000000.0");
    private final Map<String, BigDecimal> dailyTransfers = new HashMap<>();
    private final Map<String, Instant> lastTransferDate = new HashMap<>();
    
    @Override
    public String getFilterId() {
        return "token_transfer";
    }
    
    public void setMaxDailyTransfer(double maxTransfer) {
        if (maxTransfer <= 0) {
            throw new IllegalArgumentException("Max daily transfer must be positive");
        }
        this.maxDailyTransfer = BigDecimal.valueOf(maxTransfer);
    }
    
    @Override
    public boolean shouldFilter(SmartContractEventDTO event) {
        String fromAddress = event.getParameter("fromAddress");
        String amountStr = event.getParameter("amount");
        
        if (fromAddress == null || amountStr == null) {
            return false; // Don't filter if required parameters are missing
        }
        
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            
            // Check daily transfer limit
            Instant now = Instant.now();
            Instant lastDate = lastTransferDate.get(fromAddress);
            
            if (lastDate == null || 
                !now.isBefore(lastDate.plus(java.time.Duration.ofDays(1)))) {
                // New day, reset transfer amount
                dailyTransfers.put(fromAddress, amount);
                lastTransferDate.put(fromAddress, now);
                return false;
            }
            
            // Add to existing day's transfers
            BigDecimal totalTransfers = dailyTransfers.get(fromAddress)
                .add(amount)
                .setScale(2, RoundingMode.HALF_UP);
            
            if (totalTransfers.compareTo(maxDailyTransfer) > 0) {
                return true; // Exceeds daily limit
            }
            
            // Update transfer amount
            dailyTransfers.put(fromAddress, totalTransfers);
            return false;
            
        } catch (NumberFormatException e) {
            return false; // Don't filter if amount is invalid
        }
    }
    
    @Override
    public String getFilterDescription() {
        return "Token transfer filter (max daily transfer: " + 
               maxDailyTransfer.toPlainString() + ")";
    }
    
    public void resetDailyTransfers() {
        dailyTransfers.clear();
        lastTransferDate.clear();
    }
    
    public BigDecimal getDailyTransfer(String address) {
        return dailyTransfers.getOrDefault(address, BigDecimal.ZERO);
    }
}
