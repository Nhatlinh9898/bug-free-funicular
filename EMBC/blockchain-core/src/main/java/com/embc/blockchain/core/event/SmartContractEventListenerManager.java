package com.embc.blockchain.core.event;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SmartContractEventListenerManager {
    
    private final Map<String, List<SmartContractEventListener>> listeners = 
        new ConcurrentHashMap<>();
    
    public void registerListener(SmartContractEventListener listener) {
        String topic = listener.getTopic();
        listeners.computeIfAbsent(topic, k -> new ArrayList<>())
                .add(listener);
    }
    
    public void unregisterListener(SmartContractEventListener listener) {
        String topic = listener.getTopic();
        List<SmartContractEventListener> topicListeners = listeners.get(topic);
        if (topicListeners != null) {
            topicListeners.remove(listener);
        }
    }
    
    public void notifyListeners(SmartContractEventDTO event) {
        String topic = event.getTopic();
        List<SmartContractEventListener> topicListeners = listeners.get(topic);
        
        if (topicListeners != null) {
            topicListeners.forEach(listener -> {
                if (listener.canHandle(event)) {
                    listener.onEvent(event);
                }
            });
        }
    }
    
    public List<SmartContractEventListener> getListenersForTopic(String topic) {
        return listeners.getOrDefault(topic, new ArrayList<>());
    }
    
    public List<String> getAllTopics() {
        return new ArrayList<>(listeners.keySet());
    }
    
    public int getListenerCount() {
        return listeners.values().stream()
                .mapToInt(List::size)
                .sum();
    }
    
    public int getTopicCount() {
        return listeners.size();
    }
    
    public void clearListeners() {
        listeners.clear();
    }
}
