package com.embc.blockchain.core.event.filter.config;

import com.embc.blockchain.core.event.filter.impl.AddressWhitelistFilter;
import com.embc.blockchain.core.event.filter.impl.GasLimitFilter;
import com.embc.blockchain.core.event.filter.impl.TransactionAmountFilter;
import com.embc.blockchain.core.event.filter.impl.TimeWindowFilter;
import com.embc.blockchain.core.event.filter.impl.RateLimitFilter;
import com.embc.blockchain.core.event.filter.impl.TransactionTypeFilter;
import com.embc.blockchain.core.event.filter.impl.ContractInteractionFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class TestEventFilterConfig {
    
    @Bean
    @Primary
    public AddressWhitelistFilter testAddressWhitelistFilter() {
        AddressWhitelistFilter filter = new AddressWhitelistFilter();
        filter.addWhitelistedAddress("test_address_1");
        filter.addWhitelistedAddress("test_address_2");
        return filter;
    }
    
    @Bean
    @Primary
    public GasLimitFilter testGasLimitFilter() {
        GasLimitFilter filter = new GasLimitFilter();
        filter.setMaxGasLimit(1000000L);
        return filter;
    }
    
    @Bean
    @Primary
    public TransactionAmountFilter testTransactionAmountFilter() {
        TransactionAmountFilter filter = new TransactionAmountFilter();
        filter.setMaxAmount(100000.0);
        return filter;
    }
    
    @Bean
    @Primary
    public TimeWindowFilter testTimeWindowFilter() {
        TimeWindowFilter filter = new TimeWindowFilter();
        filter.setMinTimeWindow(java.time.Duration.ofSeconds(5));
        return filter;
    }
    
    @Bean
    @Primary
    public RateLimitFilter testRateLimitFilter() {
        RateLimitFilter filter = new RateLimitFilter();
        filter.setMaxEvents(10);
        filter.setTimeWindow(java.time.Duration.ofMinutes(1));
        return filter;
    }
    
    @Bean
    @Primary
    public TransactionTypeFilter testTransactionTypeFilter() {
        TransactionTypeFilter filter = new TransactionTypeFilter();
        filter.addAllowedType("transfer");
        filter.addAllowedType("approve");
        return filter;
    }
    
    @Bean
    @Primary
    public ContractInteractionFilter testContractInteractionFilter() {
        ContractInteractionFilter filter = new ContractInteractionFilter();
        filter.addAllowedContract("test_contract_1");
        filter.addAllowedFunction("transfer");
        return filter;
    }
}
