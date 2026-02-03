package com.embc.blockchain.core.event.filter;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class SmartContractEventFilterManager {
    
    private final Map<String, SmartContractEventFilter> filters = 
        new ConcurrentHashMap<>();
    
    public void registerFilter(SmartContractEventFilter filter) {
        filters.put(filter.getFilterId(), filter);
    }
    
    public void unregisterFilter(String filterId) {
        filters.remove(filterId);
    }
    
    public boolean shouldFilterEvent(SmartContractEventDTO event) {
        return filters.values().stream()
            .anyMatch(filter -> filter.shouldFilter(event));
    }
    
    public List<SmartContractEventFilter> getFilters() {
        return new ArrayList<>(filters.values());
    }
    
    public SmartContractEventFilter getFilter(String filterId) {
        return filters.get(filterId);
    }
    
    public int getFilterCount() {
        return filters.size();
    }
    
    public void clearFilters() {
        filters.clear();
    }
}
