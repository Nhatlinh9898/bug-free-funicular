package com.ecommerce.commerce_ai;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class AIUtil {
    private final MarketAI marketAI;
    private final InsuranceAI insuranceAI;
    private final ContractAI contractAI;
    private final ConsumerAI consumerAI;
    private final BusinessAI businessAI;

    public AIUtil(MarketAI marketAI, InsuranceAI insuranceAI, 
                  ContractAI contractAI, ConsumerAI consumerAI, 
                  BusinessAI businessAI) {
        this.marketAI = marketAI;
        this.insuranceAI = insuranceAI;
        this.contractAI = contractAI;
        this.consumerAI = consumerAI;
        this.businessAI = businessAI;
    }

    public Object processMarketAnalysis(String type, Map<String, Object> params) {
        switch (type) {
            case "trends":
                return marketAI.getMarketTrends();
            case "sentiment":
                return marketAI.getMarketSentiment();
            case "prediction":
                return marketAI.predictMarket(
                    (String) params.get("productId"),
                    (int) params.get("days")
                );
            case "competitor":
                return marketAI.getCompetitorAnalysis();
            case "segments":
                return marketAI.getCustomerSegments();
            case "recommendations":
                return marketAI.getMarketRecommendations(
                    (String) params.get("productId"),
                    (int) params.get("count")
                );
            case "analytics":
                return marketAI.getMarketAnalytics();
            case "alert":
                return marketAI.setMarketAlert(
                    (String) params.get("metric"),
                    (double) params.get("threshold")
                );
            default:
                throw new IllegalArgumentException("Invalid market analysis type");
        }
    }

    public Object processInsuranceAnalysis(String type, Map<String, Object> params) {
        switch (type) {
            case "create":
                return insuranceAI.createInsurance(
                    (String) params.get("userId"),
                    (String) params.get("type"),
                    (double) params.get("coverage")
                );
            case "get":
                return insuranceAI.getInsurance(
                    (String) params.get("insuranceId")
                );
            case "claim":
                return insuranceAI.createClaim(
                    (String) params.get("insuranceId"),
                    (String) params.get("description"),
                    (double) params.get("amount")
                );
            case "claims":
                return insuranceAI.getUserClaims(
                    (String) params.get("userId")
                );
            case "risk":
                return insuranceAI.predictRisk(
                    (String) params.get("userId"),
                    (String) params.get("type")
                );
            case "premium":
                return insuranceAI.calculatePremium(
                    (String) params.get("userId")
                );
            case "optimize":
                return insuranceAI.optimizeCoverage(
                    (String) params.get("userId")
                );
            case "analytics":
                return insuranceAI.getInsuranceAnalytics(
                    (String) params.get("userId")
                );
            default:
                throw new IllegalArgumentException("Invalid insurance analysis type");
        }
    }

    public Object processContractAnalysis(String type, Map<String, Object> params) {
        switch (type) {
            case "create":
                return contractAI.createContract(
                    (String) params.get("type"),
                    (String) params.get("terms")
                );
            case "get":
                return contractAI.getContract(
                    (String) params.get("contractId")
                );
            case "execute":
                return contractAI.executeContract(
                    (String) params.get("contractId")
                );
            case "validate":
                return contractAI.validateContract(
                    (String) params.get("terms")
                );
            case "optimize":
                return contractAI.optimizeContract(
                    (String) params.get("terms")
                );
            case "analytics":
                return contractAI.getContractAnalytics(
                    (String) params.get("contractId")
                );
            case "generate":
                return contractAI.generateContract(
                    (String) params.get("type"),
                    (String) params.get("terms")
                );
            case "audit":
                return contractAI.auditContract(
                    (String) params.get("contractId")
                );
            case "monitor":
                return contractAI.monitorContract(
                    (String) params.get("contractId")
                );
            default:
                throw new IllegalArgumentException("Invalid contract analysis type");
        }
    }

    public Object processConsumerAnalysis(String type, Map<String, Object> params) {
        switch (type) {
            case "profile":
                return consumerAI.getConsumerProfile(
                    (String) params.get("userId")
                );
            case "behavior":
                return consumerAI.predictBehavior(
                    (String) params.get("userId"),
                    (String) params.get("context")
                );
            case "recommend":
                return consumerAI.getRecommendations(
                    (String) params.get("userId"),
                    (int) params.get("count")
                );
            case "segment":
                return consumerAI.getConsumerSegment(
                    (String) params.get("userId")
                );
            case "analytics":
                return consumerAI.getConsumerAnalytics(
                    (String) params.get("userId")
                );
            case "content":
                return consumerAI.personalizeContent(
                    (String) params.get("userId"),
                    (String) params.get("content")
                );
            case "value":
                return consumerAI.predictCustomerValue(
                    (String) params.get("userId")
                );
            case "churn":
                return consumerAI.predictChurn(
                    (String) params.get("userId")
                );
            default:
                throw new IllegalArgumentException("Invalid consumer analysis type");
        }
    }

    public Object processBusinessAnalysis(String type, Map<String, Object> params) {
        switch (type) {
            case "create":
                return businessAI.createBusiness(
                    (String) params.get("name"),
                    (String) params.get("country"),
                    (String) params.get("industry")
                );
            case "get":
                return businessAI.getBusiness(
                    (String) params.get("businessId")
                );
            case "expand":
                return businessAI.expandBusiness(
                    (String) params.get("businessId"),
                    (String) params.get("targetCountry")
                );
            case "optimize":
                return businessAI.optimizeOperations(
                    (String) params.get("businessId")
                );
            case "analytics":
                return businessAI.getBusinessAnalytics(
                    (String) params.get("businessId")
                );
            case "tax":
                return businessAI.optimizeTax(
                    (String) params.get("businessId")
                );
            case "resources":
                return businessAI.optimizeResources(
                    (String) params.get("businessId")
                );
            case "risk":
                return businessAI.analyzeRisk(
                    (String) params.get("businessId")
                );
            case "market":
                return businessAI.analyzeMarketEntry(
                    (String) params.get("businessId"),
                    (String) params.get("targetCountry")
                );
            default:
                throw new IllegalArgumentException("Invalid business analysis type");
        }
    }
}
