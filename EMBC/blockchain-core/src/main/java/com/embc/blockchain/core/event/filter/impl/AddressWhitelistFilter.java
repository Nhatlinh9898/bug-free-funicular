package com.embc.blockchain.core.event.filter.impl;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class AddressWhitelistFilter implements SmartContractEventFilter {
    
    private final Set<String> whitelistedAddresses = new HashSet<>();
    
    @Override
    public String getFilterId() {
        return "address_whitelist";
    }
    
    public void addWhitelistedAddress(String address) {
        whitelistedAddresses.add(address);
    }
    
    public void removeWhitelistedAddress(String address) {
        whitelistedAddresses.remove(address);
    }
    
    @Override
    public boolean shouldFilter(SmartContractEventDTO event) {
        String fromAddress = event.getParameter("fromAddress");
        String toAddress = event.getParameter("toAddress");
        
        if (fromAddress == null || toAddress == null) {
            return false; // Don't filter if addresses are missing
        }
        
        return !whitelistedAddresses.contains(fromAddress) ||
               !whitelistedAddresses.contains(toAddress);
    }
    
    @Override
    public String getFilterDescription() {
        return "Whitelist filter for addresses: " + String.join(", ", whitelistedAddresses);
    }
}
