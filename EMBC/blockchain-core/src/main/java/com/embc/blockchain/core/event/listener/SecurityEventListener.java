package com.embc.blockchain.core.event.listener;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.SmartContractEventListener;
import com.embc.blockchain.core.service.SecurityService;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SecurityEventListener implements SmartContractEventListener {
    
    private final SecurityService securityService;
    private final MonitoringService monitoringService;
    
    @Override
    public String getTopic() {
        return "security_event";
    }
    
    @Override
    public void onEvent(SmartContractEventDTO event) {
        long startTime = System.currentTimeMillis();
        
        try {
            String eventType = event.getParameter("eventType");
            String address = event.getParameter("address");
            String networkId = event.getParameter("networkId");
            
            switch (eventType) {
                case "double_spend":
                    handleDoubleSpend(event);
                    break;
                case "replay_attack":
                    handleReplayAttack(event);
                    break;
                case "invalid_signature":
                    handleInvalidSignature(event);
                    break;
                case "contract_halt":
                    handleContractHalt(event);
                    break;
                default:
                    log.warn("Unknown security event type: {}", eventType);
            }
            
            // Record metrics
            monitoringService.recordSecurityEvent();
            monitoringService.recordSecurityEventTime(
                System.currentTimeMillis() - Long.parseLong(
                    event.getParameter("detectionTime")
                )
            );
            
        } catch (Exception e) {
            monitoringService.recordSecurityEventFailure();
            log.error("Error handling security event", e);
            throw e;
        } finally {
            monitoringService.recordEventListenerTime(
                System.currentTimeMillis() - startTime,
                getTopic()
            );
        }
    }
    
    private void handleDoubleSpend(SmartContractEventDTO event) {
        String transactionId = event.getParameter("transactionId");
        String amount = event.getParameter("amount");
        
        securityService.flagDoubleSpend(
            transactionId,
            Double.parseDouble(amount)
        );
    }
    
    private void handleReplayAttack(SmartContractEventDTO event) {
        String originalTx = event.getParameter("originalTx");
        String replayedTx = event.getParameter("replayedTx");
        
        securityService.flagReplayAttack(
            originalTx,
            replayedTx
        );
    }
    
    private void handleInvalidSignature(SmartContractEventDTO event) {
        String signature = event.getParameter("signature");
        String address = event.getParameter("address");
        
        securityService.flagInvalidSignature(
            signature,
            address
        );
    }
    
    private void handleContractHalt(SmartContractEventDTO event) {
        String contractAddress = event.getParameter("contractAddress");
        String reason = event.getParameter("reason");
        
        securityService.flagContractHalt(
            contractAddress,
            reason
        );
    }
}
