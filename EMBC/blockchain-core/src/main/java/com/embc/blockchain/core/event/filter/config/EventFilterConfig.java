package com.embc.blockchain.core.event.filter.config;

import com.embc.blockchain.core.event.filter.impl.AddressWhitelistFilter;
import com.embc.blockchain.core.event.filter.impl.GasLimitFilter;
import com.embc.blockchain.core.event.filter.impl.TransactionAmountFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
@ConfigurationProperties(prefix = "blockchain.event.filter")
@RequiredArgsConstructor
public class EventFilterConfig {
    
    private final Map<String, FilterConfig> filters = new HashMap<>();
    
    public Map<String, FilterConfig> getFilters() {
        return filters;
    }
    
    @Bean
    public AddressWhitelistFilter addressWhitelistFilter() {
        AddressWhitelistFilter filter = new AddressWhitelistFilter();
        FilterConfig config = filters.get("address_whitelist");
        if (config != null && config.getWhitelistedAddresses() != null) {
            config.getWhitelistedAddresses().forEach(filter::addWhitelistedAddress);
        }
        return filter;
    }
    
    @Bean
    public GasLimitFilter gasLimitFilter() {
        GasLimitFilter filter = new GasLimitFilter();
        FilterConfig config = filters.get("gas_limit");
        if (config != null && config.getMaxGasLimit() > 0) {
            filter.setMaxGasLimit(config.getMaxGasLimit());
        }
        return filter;
    }
    
    @Bean
    public TransactionAmountFilter transactionAmountFilter() {
        TransactionAmountFilter filter = new TransactionAmountFilter();
        FilterConfig config = filters.get("transaction_amount");
        if (config != null && config.getMaxAmount() > 0) {
            filter.setMaxAmount(config.getMaxAmount());
        }
        return filter;
    }
    
    public static class FilterConfig {
        private String filterId;
        private String description;
        private boolean enabled = true;
        private String[] whitelistedAddresses;
        private long maxGasLimit;
        private double maxAmount;
        
        // Getters and setters
        public String getFilterId() { return filterId; }
        public void setFilterId(String filterId) { this.filterId = filterId; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        
        public String[] getWhitelistedAddresses() { return whitelistedAddresses; }
        public void setWhitelistedAddresses(String[] whitelistedAddresses) {
            this.whitelistedAddresses = whitelistedAddresses;
        }
        
        public long getMaxGasLimit() { return maxGasLimit; }
        public void setMaxGasLimit(long maxGasLimit) { this.maxGasLimit = maxGasLimit; }
        
        public double getMaxAmount() { return maxAmount; }
        public void setMaxAmount(double maxAmount) { this.maxAmount = maxAmount; }
    }
}
