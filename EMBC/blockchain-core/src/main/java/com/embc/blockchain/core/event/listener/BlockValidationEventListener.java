package com.embc.blockchain.core.event.listener;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.SmartContractEventListener;
import com.embc.blockchain.core.service.BlockService;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BlockValidationEventListener implements SmartContractEventListener {
    
    private final BlockService blockService;
    private final MonitoringService monitoringService;
    
    @Override
    public String getTopic() {
        return "block_validated";
    }
    
    @Override
    public void onEvent(SmartContractEventDTO event) {
        long startTime = System.currentTimeMillis();
        
        try {
            String blockHash = event.getParameter("blockHash");
            String minerAddress = event.getParameter("minerAddress");
            String networkId = event.getParameter("networkId");
            
            // Update block status
            blockService.updateBlockStatus(
                blockHash,
                "validated"
            );
            
            // Update miner stats
            blockService.updateMinerStats(
                minerAddress,
                networkId
            );
            
            // Record metrics
            monitoringService.recordBlockValidation();
            monitoringService.recordBlockValidationTime(
                System.currentTimeMillis() - Long.parseLong(
                    event.getParameter("validationTime")
                )
            );
            
        } catch (Exception e) {
            monitoringService.recordBlockValidationFailure();
            throw e;
        } finally {
            monitoringService.recordEventListenerTime(
                System.currentTimeMillis() - startTime,
                getTopic()
            );
        }
    }
}
