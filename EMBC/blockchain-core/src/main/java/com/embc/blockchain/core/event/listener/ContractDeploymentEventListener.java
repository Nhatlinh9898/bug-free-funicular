package com.embc.blockchain.core.event.listener;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.SmartContractEventListener;
import com.embc.blockchain.core.service.SmartContractService;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ContractDeploymentEventListener implements SmartContractEventListener {
    
    private final SmartContractService smartContractService;
    private final MonitoringService monitoringService;
    
    @Override
    public String getTopic() {
        return "contract_deployed";
    }
    
    @Override
    public void onEvent(SmartContractEventDTO event) {
        long startTime = System.currentTimeMillis();
        
        try {
            String contractAddress = event.getParameter("contractAddress");
            String creatorAddress = event.getParameter("creatorAddress");
            String networkId = event.getParameter("networkId");
            
            // Register contract in system
            smartContractService.registerContract(
                contractAddress,
                creatorAddress,
                networkId
            );
            
            // Record metrics
            monitoringService.recordContractDeployment();
            monitoringService.recordContractCount(1);
            
        } catch (Exception e) {
            monitoringService.recordContractDeploymentFailure();
            throw e;
        } finally {
            monitoringService.recordEventListenerTime(
                System.currentTimeMillis() - startTime,
                getTopic()
            );
        }
    }
}
