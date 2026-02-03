package com.embc.blockchain.core.event.listener;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.SmartContractEventListener;
import com.embc.blockchain.core.service.SmartContractService;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ContractExecutionEventListener implements SmartContractEventListener {
    
    private final SmartContractService smartContractService;
    private final MonitoringService monitoringService;
    
    @Override
    public String getTopic() {
        return "contract_executed";
    }
    
    @Override
    public void onEvent(SmartContractEventDTO event) {
        long startTime = System.currentTimeMillis();
        
        try {
            String contractAddress = event.getParameter("contractAddress");
            String callerAddress = event.getParameter("callerAddress");
            String functionName = event.getParameter("functionName");
            String gasUsed = event.getParameter("gasUsed");
            
            // Update contract stats
            smartContractService.updateContractStats(
                contractAddress,
                callerAddress,
                functionName,
                Long.parseLong(gasUsed)
            );
            
            // Record metrics
            monitoringService.recordContractExecution();
            monitoringService.recordGasUsage(
                Long.parseLong(gasUsed)
            );
            
        } catch (Exception e) {
            monitoringService.recordContractExecutionFailure();
            throw e;
        } finally {
            monitoringService.recordEventListenerTime(
                System.currentTimeMillis() - startTime,
                getTopic()
            );
        }
    }
}
