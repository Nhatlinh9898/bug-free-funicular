package com.embc.blockchain.core.event.listener;

import com.embc.blockchain.core.dto.SmartContractEventDTO;
import com.embc.blockchain.core.event.SmartContractEventListener;
import com.embc.blockchain.core.service.BlockchainService;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransactionEventListener implements SmartContractEventListener {
    
    private final BlockchainService blockchainService;
    private final MonitoringService monitoringService;
    
    @Override
    public String getTopic() {
        return "transaction_executed";
    }
    
    @Override
    public void onEvent(SmartContractEventDTO event) {
        long startTime = System.currentTimeMillis();
        
        try {
            String transactionId = event.getParameter("transactionId");
            String fromAddress = event.getParameter("fromAddress");
            String toAddress = event.getParameter("toAddress");
            String amount = event.getParameter("amount");
            
            // Update transaction status
            blockchainService.updateTransactionStatus(
                transactionId,
                "completed"
            );
            
            // Update balances
            blockchainService.updateBalance(
                fromAddress,
                Double.parseDouble(amount) * -1
            );
            blockchainService.updateBalance(
                toAddress,
                Double.parseDouble(amount)
            );
            
            // Record metrics
            monitoringService.recordTransactionSuccess();
            monitoringService.recordTransactionLatency(
                System.currentTimeMillis() - Long.parseLong(
                    event.getParameter("timestamp")
                )
            );
            
        } catch (Exception e) {
            monitoringService.recordTransactionFailure();
            throw e;
        } finally {
            monitoringService.recordEventListenerTime(
                System.currentTimeMillis() - startTime,
                getTopic()
            );
        }
    }
}
