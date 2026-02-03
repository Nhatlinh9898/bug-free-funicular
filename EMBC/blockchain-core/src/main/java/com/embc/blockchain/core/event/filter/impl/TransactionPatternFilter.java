package com.embc.blockchain.core.event.filter.impl;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class TransactionPatternFilter implements SmartContractEventFilter {
    
    private final Map<String, TransactionPattern> patterns = new HashMap<>();
    private final Duration patternWindow = Duration.ofHours(24);
    
    @Override
    public String getFilterId() {
        return "transaction_pattern";
    }
    
    public void setPatternWindow(Duration window) {
        if (window.isNegative() || window.isZero()) {
            throw new IllegalArgumentException("Pattern window must be positive");
        }
        this.patternWindow = window;
    }
    
    @Override
    public boolean shouldFilter(SmartContractEventDTO event) {
        String fromAddress = event.getParameter("fromAddress");
        String toAddress = event.getParameter("toAddress");
        String amountStr = event.getParameter("amount");
        
        if (fromAddress == null || toAddress == null || amountStr == null) {
            return false; // Don't filter if required parameters are missing
        }
        
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            String key = fromAddress + "_" + toAddress;
            
            TransactionPattern pattern = patterns.computeIfAbsent(
                key,
                k -> new TransactionPattern(patternWindow)
            );
            
            return pattern.detectPattern(event, amount);
            
        } catch (NumberFormatException e) {
            return false; // Don't filter if amount is invalid
        }
    }
    
    @Override
    public String getFilterDescription() {
        return "Transaction pattern filter (window: " + 
               patternWindow.toHours() + " hours)";
    }
    
    public void clearPatterns() {
        patterns.clear();
    }
    
    private static class TransactionPattern {
        private final Duration window;
        private final Map<BigDecimal, Integer> amountCounts = new HashMap<>();
        private final Map<Instant, BigDecimal> timestamps = new HashMap<>();
        
        public TransactionPattern(Duration window) {
            this.window = window;
        }
        
        public boolean detectPattern(SmartContractEventDTO event, BigDecimal amount) {
            Instant now = event.getCreationDate();
            
            // Remove old entries
            timestamps.entrySet().removeIf(entry -> 
                now.isAfter(entry.getKey().plus(window))
            );
            
            // Check for suspicious patterns
            int count = amountCounts.getOrDefault(amount, 0);
            
            // Pattern 1: Multiple transactions of same amount
            if (count >= 3) {
                return true;
            }
            
            // Pattern 2: Rapid transactions
            Instant lastTimestamp = timestamps.get(amount);
            if (lastTimestamp != null && 
                now.isBefore(lastTimestamp.plus(Duration.ofSeconds(1)))) {
                return true;
            }
            
            // Update patterns
            amountCounts.put(amount, count + 1);
            timestamps.put(amount, now);
            
            return false;
        }
    }
}
