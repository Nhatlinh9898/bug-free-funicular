package com.embc.blockchain.core.event.filter.chain;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.filter.SmartContractEventFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
@RequiredArgsConstructor
public class EventFilterChain {
    
    private final List<SmartContractEventFilter> filters = 
        new CopyOnWriteArrayList<>();
    
    public void addFilter(SmartContractEventFilter filter) {
        filters.add(filter);
    }
    
    public void removeFilter(SmartContractEventFilter filter) {
        filters.remove(filter);
    }
    
    public boolean filterEvent(SmartContractEventDTO event) {
        for (SmartContractEventFilter filter : filters) {
            if (filter.shouldFilter(event)) {
                return true;
            }
        }
        return false;
    }
    
    public List<SmartContractEventDTO> filterEvents(List<SmartContractEventDTO> events) {
        List<SmartContractEventDTO> filteredEvents = new ArrayList<>();
        
        for (SmartContractEventDTO event : events) {
            if (!filterEvent(event)) {
                filteredEvents.add(event);
            }
        }
        
        return filteredEvents;
    }
    
    public List<SmartContractEventFilter> getFilters() {
        return new ArrayList<>(filters);
    }
    
    public int getFilterCount() {
        return filters.size();
    }
    
    public void clearFilters() {
        filters.clear();
    }
    
    public void reorderFilters(List<String> filterIds) {
        List<SmartContractEventFilter> newOrder = new ArrayList<>();
        
        for (String filterId : filterIds) {
            SmartContractEventFilter filter = filters.stream()
                .filter(f -> f.getFilterId().equals(filterId))
                .findFirst()
                .orElse(null);
            
            if (filter != null) {
                newOrder.add(filter);
            }
        }
        
        filters.clear();
        filters.addAll(newOrder);
    }
    
    public void enableFilter(String filterId) {
        SmartContractEventFilter filter = filters.stream()
            .filter(f -> f.getFilterId().equals(filterId))
            .findFirst()
            .orElse(null);
        
        if (filter != null) {
            // Enable filter logic here
        }
    }
    
    public void disableFilter(String filterId) {
        SmartContractEventFilter filter = filters.stream()
            .filter(f -> f.getFilterId().equals(filterId))
            .findFirst()
            .orElse(null);
        
        if (filter != null) {
            // Disable filter logic here
        }
    }
}
