package com.embc.blockchain.core.monitoring;

import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import com.embc.blockchain.core.event.filter.impl.AddressWhitelistFilter;
import com.embc.blockchain.core.event.filter.impl.GasLimitFilter;
import com.embc.blockchain.core.event.filter.impl.TransactionAmountFilter;
import com.embc.blockchain.core.event.filter.impl.TimeWindowFilter;
import com.embc.blockchain.core.event.filter.impl.RateLimitFilter;
import com.embc.blockchain.core.event.filter.impl.TransactionTypeFilter;
import com.embc.blockchain.core.event.filter.impl.ContractInteractionFilter;
import com.embc.blockchain.core.event.filter.impl.TokenTransferFilter;
import com.embc.blockchain.core.event.filter.impl.SmartContractVulnerabilityFilter;
import com.embc.blockchain.core.event.filter.impl.TransactionPatternFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class EventFilterMonitoringConfig {
    
    private final EventFilterMonitoringService monitoringService;
    
    @Scheduled(fixedRate = 3600000) // Every hour
    public void resetHourlyMetrics() {
        monitoringService.resetAllMetrics();
    }
    
    @Scheduled(fixedRate = 86400000) // Every day
    public void resetDailyMetrics() {
        monitoringService.resetAllMetrics();
    }
    
    public Map<String, Class<? extends SmartContractEventFilter>> getFilterTypes() {
        Map<String, Class<? extends SmartContractEventFilter>> types = new HashMap<>();
        types.put("address_whitelist", AddressWhitelistFilter.class);
        types.put("gas_limit", GasLimitFilter.class);
        types.put("transaction_amount", TransactionAmountFilter.class);
        types.put("time_window", TimeWindowFilter.class);
        types.put("rate_limit", RateLimitFilter.class);
        types.put("transaction_type", TransactionTypeFilter.class);
        types.put("contract_interaction", ContractInteractionFilter.class);
        types.put("token_transfer", TokenTransferFilter.class);
        types.put("contract_vulnerability", SmartContractVulnerabilityFilter.class);
        types.put("transaction_pattern", TransactionPatternFilter.class);
        return types;
    }
    
    public Map<String, String> getFilterDescriptions() {
        Map<String, String> descriptions = new HashMap<>();
        descriptions.put("address_whitelist", "Whitelist filter for allowed addresses");
        descriptions.put("gas_limit", "Gas limit filter");
        descriptions.put("transaction_amount", "Transaction amount filter");
        descriptions.put("time_window", "Time window filter");
        descriptions.put("rate_limit", "Rate limit filter");
        descriptions.put("transaction_type", "Transaction type filter");
        descriptions.put("contract_interaction", "Contract interaction filter");
        descriptions.put("token_transfer", "Token transfer filter");
        descriptions.put("contract_vulnerability", "Smart contract vulnerability filter");
        descriptions.put("transaction_pattern", "Transaction pattern filter");
        return descriptions;
    }
}
