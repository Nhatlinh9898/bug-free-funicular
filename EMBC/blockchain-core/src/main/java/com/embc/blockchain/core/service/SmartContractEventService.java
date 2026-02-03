package com.embc.blockchain.core.service;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.model.SmartContractEvent;
import com.embc.blockchain.core.repository.SmartContractEventRepository;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SmartContractEventService {
    
    private final SmartContractEventRepository eventRepository;
    private final MonitoringService monitoringService;
    
    @Transactional
    public SmartContractEventDTO emitEvent(
            String contractAddress,
            String eventName,
            String topic,
            Map<String, String> parameters,
            String transactionHash,
            String blockHash,
            int blockNumber,
            String networkId
    ) {
        long startTime = System.currentTimeMillis();
        
        SmartContractEvent event = new SmartContractEvent(
            contractAddress,
            eventName,
            topic,
            parameters,
            transactionHash,
            blockHash,
            blockNumber,
            networkId
        );
        
        SmartContractEvent savedEvent = eventRepository.save(event);
        
        monitoringService.recordEventEmissionTime(System.currentTimeMillis() - startTime);
        monitoringService.recordEventCount(1);
        
        return convertToDTO(savedEvent);
    }
    
    public SmartContractEventDTO getEvent(Long id) {
        SmartContractEvent event = eventRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Event not found"));
        return convertToDTO(event);
    }
    
    public List<SmartContractEventDTO> getEventsByContract(String contractAddress) {
        return eventRepository.findByContractAddress(contractAddress)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public List<SmartContractEventDTO> getEventsByTopic(String topic) {
        return eventRepository.findByTopic(topic)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public List<SmartContractEventDTO> getEventsByEventName(String eventName) {
        return eventRepository.findByEventName(eventName)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public List<SmartContractEventDTO> getEventsByTimeRange(
            Instant startTime,
            Instant endTime
    ) {
        return eventRepository.findByCreationDateBetween(startTime, endTime)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public List<SmartContractEventDTO> getEventsByBlockRange(
            int startBlock,
            int endBlock
    ) {
        return eventRepository.findByBlockNumberBetween(startBlock, endBlock)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public long countEvents() {
        return eventRepository.countEvents();
    }
    
    public long countEventsByContract(String contractAddress) {
        return eventRepository.countEventsByContract(contractAddress);
    }
    
    public long countEventsByTopic(String topic) {
        return eventRepository.countEventsByTopic(topic);
    }
    
    public boolean validateEvent(SmartContractEventDTO eventDTO) {
        if (eventDTO == null) return false;
        if (eventDTO.getContractAddress() == null || eventDTO.getContractAddress().isEmpty()) return false;
        if (eventDTO.getEventName() == null || eventDTO.getEventName().isEmpty()) return false;
        if (eventDTO.getTopic() == null || eventDTO.getTopic().isEmpty()) return false;
        if (eventDTO.getParameters() == null || eventDTO.getParameters().isEmpty()) return false;
        if (eventDTO.getTransactionHash() == null || eventDTO.getTransactionHash().isEmpty()) return false;
        if (eventDTO.getBlockHash() == null || eventDTO.getBlockHash().isEmpty()) return false;
        if (eventDTO.getBlockNumber() < 0) return false;
        if (eventDTO.getNetworkId() == null || eventDTO.getNetworkId().isEmpty()) return false;
        if (eventDTO.getStatus() == null || eventDTO.getStatus().isEmpty()) return false;
        
        return true;
    }
    
    private SmartContractEventDTO convertToDTO(SmartContractEvent event) {
        SmartContractEventDTO dto = new SmartContractEventDTO();
        dto.setId(event.getId());
        dto.setContractAddress(event.getContractAddress());
        dto.setEventName(event.getEventName());
        dto.setTopic(event.getTopic());
        dto.setParameters(event.getParameters());
        dto.setTransactionHash(event.getTransactionHash());
        dto.setBlockHash(event.getBlockHash());
        dto.setBlockNumber(event.getBlockNumber());
        dto.setNetworkId(event.getNetworkId());
        dto.setStatus(event.getStatus());
        dto.setCreationDate(event.getCreationDate());
        dto.setLastModifiedDate(event.getLastModifiedDate());
        return dto;
    }
}
