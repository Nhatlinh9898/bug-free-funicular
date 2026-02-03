package com.ecommerce.listener;

import com.ecommerce.event.AIMarketEvent;
import com.ecommerce.event.AIInsuranceEvent;
import com.ecommerce.event.AIContractEvent;
import com.ecommerce.event.AIConsumerEvent;
import com.ecommerce.event.AIBusinessEvent;
import com.ecommerce.utils.AIUtilExtended;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class AIEventListener {
    
    @Autowired
    private AIUtilExtended aiUtil;
    
    @EventListener
    public void handleMarketEvent(AIMarketEvent event) {
        switch (event.getType()) {
            case "trends":
                aiUtil.getMarketTrends();
                break;
            case "sentiment":
                aiUtil.getMarketSentiment();
                break;
            case "prediction":
                aiUtil.predictMarket(event.getProductId(), event.getDays());
                break;
            case "competitor":
                aiUtil.getCompetitorAnalysis();
                break;
            case "segments":
                aiUtil.getCustomerSegments();
                break;
            case "recommendations":
                aiUtil.getMarketRecommendations(event.getProductId(), event.getCount());
                break;
        }
    }
    
    @EventListener
    public void handleInsuranceEvent(AIInsuranceEvent event) {
        switch (event.getType()) {
            case "create":
                aiUtil.createInsurance(event.getUserId(), event.getType(), event.getCoverage());
                break;
            case "get":
                aiUtil.getInsurance(event.getInsuranceId());
                break;
            case "claim":
                aiUtil.createClaim(event.getInsuranceId(), event.getDescription(), event.getAmount());
                break;
            case "risk":
                aiUtil.predictRisk(event.getUserId(), event.getType());
                break;
        }
    }
    
    @EventListener
    public void handleContractEvent(AIContractEvent event) {
        switch (event.getType()) {
            case "create":
                aiUtil.createContract(event.getType(), event.getTerms());
                break;
            case "get":
                aiUtil.getContract(event.getContractId());
                break;
            case "validate":
                aiUtil.validateContract(event.getTerms());
                break;
            case "optimize":
                aiUtil.optimizeContract(event.getTerms());
                break;
        }
    }
    
    @EventListener
    public void handleConsumerEvent(AIConsumerEvent event) {
        switch (event.getType()) {
            case "profile":
                aiUtil.getConsumerProfile(event.getUserId());
                break;
            case "behavior":
                aiUtil.predictBehavior(event.getUserId(), event.getContext());
                break;
            case "recommend":
                aiUtil.getRecommendations(event.getUserId(), event.getCount());
                break;
        }
    }
    
    @EventListener
    public void handleBusinessEvent(AIBusinessEvent event) {
        switch (event.getType()) {
            case "create":
                aiUtil.createBusiness(event.getName(), event.getCountry(), event.getIndustry());
                break;
            case "get":
                aiUtil.getBusiness(event.getBusinessId());
                break;
            case "expand":
                aiUtil.expandBusiness(event.getBusinessId(), event.getTargetCountry());
                break;
            case "risk":
                aiUtil.analyzeRisk(event.getBusinessId());
                break;
        }
    }
}
