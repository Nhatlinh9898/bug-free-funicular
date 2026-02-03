package com.ecommerce.commerce_ai;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class DeFiAI {
    
    private final Map<String, Double> investmentScores = new HashMap<>();
    private final Map<String, Double> riskMetrics = new HashMap<>();
    private final Map<String, Double> portfolioMetrics = new HashMap<>();
    private final Map<String, Double> marketMetrics = new HashMap<>();
    
    private final AtomicInteger totalPredictions = new AtomicInteger(0);
    private final AtomicInteger accuratePredictions = new AtomicInteger(0);
    
    // Predict investment performance
    public Map<String, Double> predictInvestmentPerformance(Map<String, Object> investmentData) {
        Map<String, Double> predictions = new HashMap<>();
        
        // Extract features
        String assetId = (String) investmentData.get("assetId");
        String protocol = (String) investmentData.get("protocol");
        String timeframe = (String) investmentData.get("timeframe");
        
        // Calculate prediction scores
        double performanceScore = calculatePerformanceScore(investmentData);
        double riskScore = calculateRiskScore(investmentData);
        double volatilityScore = calculateVolatilityScore(investmentData);
        double liquidityScore = calculateLiquidityScore(investmentData);
        
        // Store predictions
        predictions.put("performanceScore", performanceScore);
        predictions.put("riskScore", riskScore);
        predictions.put("volatilityScore", volatilityScore);
        predictions.put("liquidityScore", liquidityScore);
        
        // Update statistics
        totalPredictions.incrementAndGet();
        
        return predictions;
    }
    
    // Optimize portfolio
    public Map<String, Object> optimizePortfolio(Map<String, Object> portfolioData) {
        Map<String, Object> optimization = new HashMap<>();
        
        // Extract portfolio data
        List<Map<String, Object>> assets = (List<Map<String, Object>>) portfolioData.get("assets");
        double riskTolerance = (double) portfolioData.get("riskTolerance");
        double investmentHorizon = (double) portfolioData.get("investmentHorizon");
        
        // Calculate optimization scores
        Map<String, Double> assetScores = scoreAssets(assets);
        double portfolioRisk = calculatePortfolioRisk(assets);
        double portfolioReturn = calculatePortfolioReturn(assets);
        
        // Sort assets by score
        List<Map.Entry<String, Double>> sortedAssets = 
            new ArrayList<>(assetScores.entrySet());
        sortedAssets.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        
        // Get top assets
        List<String> topAssets = new ArrayList<>();
        for (int i = 0; i < Math.min(5, sortedAssets.size()); i++) {
            topAssets.add(sortedAssets.get(i).getKey());
        }
        
        // Calculate optimal allocation
        Map<String, Double> allocation = calculateOptimalAllocation(assets, riskTolerance);
        
        // Store optimization results
        optimization.put("topAssets", topAssets);
        optimization.put("assetScores", assetScores);
        optimization.put("portfolioRisk", portfolioRisk);
        optimization.put("portfolioReturn", portfolioReturn);
        optimization.put("allocation", allocation);
        
        return optimization;
    }
    
    // Predict market trends
    public Map<String, Double> predictMarketTrends(Map<String, Object> marketData) {
        Map<String, Double> predictions = new HashMap<>();
        
        // Extract features
        String market = (String) marketData.get("market");
        String protocol = (String) marketData.get("protocol");
        String timeframe = (String) marketData.get("timeframe");
        
        // Calculate prediction scores
        double shortTermScore = calculateShortTermScore(marketData);
        double mediumTermScore = calculateMediumTermScore(marketData);
        double longTermScore = calculateLongTermScore(marketData);
        
        // Store predictions
        predictions.put("shortTerm", shortTermScore);
        predictions.put("mediumTerm", mediumTermScore);
        predictions.put("longTerm", longTermScore);
        
        return predictions;
    }
    
    // Calculate performance score
    private double calculatePerformanceScore(Map<String, Object> investmentData) {
        double baseScore = 0.1;
        
        // Add asset score
        String assetId = (String) investmentData.get("assetId");
        double assetScore = investmentScores.getOrDefault(assetId, 0.0);
        baseScore += assetScore;
        
        // Add protocol score
        String protocol = (String) investmentData.get("protocol");
        double protocolScore = investmentScores.getOrDefault(protocol, 0.0);
        baseScore += protocolScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate risk score
    private double calculateRiskScore(Map<String, Object> investmentData) {
        double baseScore = 0.1;
        
        // Add risk score
        String assetId = (String) investmentData.get("assetId");
        double riskScore = riskMetrics.getOrDefault(assetId, 0.0);
        baseScore += riskScore;
        
        // Add protocol score
        String protocol = (String) investmentData.get("protocol");
        double protocolScore = riskMetrics.getOrDefault(protocol, 0.0);
        baseScore += protocolScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate volatility score
    private double calculateVolatilityScore(Map<String, Object> investmentData) {
        double baseScore = 0.1;
        
        // Add volatility score
        String assetId = (String) investmentData.get("assetId");
        double volatilityScore = riskMetrics.getOrDefault(assetId, 0.0);
        baseScore += volatilityScore;
        
        // Add historical volatility
        double historicalVolatility = (double) investmentData.get("historicalVolatility");
        baseScore += calculateHistoricalVolatility(historicalVolatility);
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate liquidity score
    private double calculateLiquidityScore(Map<String, Object> investmentData) {
        double baseScore = 0.1;
        
        // Add liquidity score
        String assetId = (String) investmentData.get("assetId");
        double liquidityScore = investmentScores.getOrDefault(assetId, 0.0);
        baseScore += liquidityScore;
        
        // Add volume score
        double volume = (double) investmentData.get("volume");
        baseScore += calculateVolumeScore(volume);
        
        return Math.min(1.0, baseScore);
    }
    
    // Score assets
    private Map<String, Double> scoreAssets(List<Map<String, Object>> assets) {
        Map<String, Double> scores = new HashMap<>();
        
        for (Map<String, Object> asset : assets) {
            String assetId = (String) asset.get("assetId");
            double score = calculateAssetScore(asset);
            scores.put(assetId, score);
        }
        
        return scores;
    }
    
    // Calculate portfolio risk
    private double calculatePortfolioRisk(List<Map<String, Object>> assets) {
        double totalRisk = 0.0;
        
        for (Map<String, Object> asset : assets) {
            double riskScore = calculateRiskScore(asset);
            totalRisk += riskScore;
        }
        
        return totalRisk / assets.size();
    }
    
    // Calculate portfolio return
    private double calculatePortfolioReturn(List<Map<String, Object>> assets) {
        double totalReturn = 0.0;
        
        for (Map<String, Object> asset : assets) {
            double returnScore = calculatePerformanceScore(asset);
            totalReturn += returnScore;
        }
        
        return totalReturn / assets.size();
    }
    
    // Calculate optimal allocation
    private Map<String, Double> calculateOptimalAllocation(
        List<Map<String, Object>> assets,
        double riskTolerance
    ) {
        Map<String, Double> allocation = new HashMap<>();
        
        double totalScore = 0.0;
        for (Map<String, Object> asset : assets) {
            double score = calculateAssetScore(asset);
            totalScore += score;
        }
        
        for (Map<String, Object> asset : assets) {
            double score = calculateAssetScore(asset);
            double weight = (score / totalScore) * riskTolerance;
            allocation.put((String) asset.get("assetId"), weight);
        }
        
        return allocation;
    }
    
    // Calculate asset score
    private double calculateAssetScore(Map<String, Object> asset) {
        double baseScore = 0.1;
        
        // Add performance score
        double performanceScore = calculatePerformanceScore(asset);
        baseScore += performanceScore * 0.4;
        
        // Add risk score
        double riskScore = calculateRiskScore(asset);
        baseScore += riskScore * 0.3;
        
        // Add volatility score
        double volatilityScore = calculateVolatilityScore(asset);
        baseScore += volatilityScore * 0.2;
        
        // Add liquidity score
        double liquidityScore = calculateLiquidityScore(asset);
        baseScore += liquidityScore * 0.1;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate historical volatility
    private double calculateHistoricalVolatility(double volatility) {
        return Math.min(1.0, volatility / 100);
    }
    
    // Calculate volume score
    private double calculateVolumeScore(double volume) {
        return Math.min(1.0, volume / 1000000);
    }
    
    // Calculate short-term score
    private double calculateShortTermScore(Map<String, Object> marketData) {
        double baseScore = 0.1;
        
        // Add market score
        String market = (String) marketData.get("market");
        double marketScore = marketMetrics.getOrDefault(market, 0.0);
        baseScore += marketScore;
        
        // Add protocol score
        String protocol = (String) marketData.get("protocol");
        double protocolScore = marketMetrics.getOrDefault(protocol, 0.0);
        baseScore += protocolScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate medium-term score
    private double calculateMediumTermScore(Map<String, Object> marketData) {
        double baseScore = 0.1;
        
        // Add market score
        String market = (String) marketData.get("market");
        double marketScore = marketMetrics.getOrDefault(market, 0.0);
        baseScore += marketScore;
        
        // Add economic score
        double economicScore = (double) marketData.get("economicScore");
        baseScore += economicScore * 0.01;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate long-term score
    private double calculateLongTermScore(Map<String, Object> marketData) {
        double baseScore = 0.1;
        
        // Add market score
        String market = (String) marketData.get("market");
        double marketScore = marketMetrics.getOrDefault(market, 0.0);
        baseScore += marketScore;
        
        // Add technological score
        double techScore = (double) marketData.get("techScore");
        baseScore += techScore * 0.01;
        
        return Math.min(1.0, baseScore);
    }
    
    // Get model accuracy
    public double getAccuracy() {
        return (double) accuratePredictions.get() / totalPredictions.get();
    }
    
    // Update model
    public void updateModel(Map<String, Object> trainingData) {
        // Update investment scores
        Map<String, Double> newInvestmentScores = (Map<String, Double>) trainingData.get("investmentScores");
        investmentScores.putAll(newInvestmentScores);
        
        // Update risk metrics
        Map<String, Double> newRiskMetrics = (Map<String, Double>) trainingData.get("riskMetrics");
        riskMetrics.putAll(newRiskMetrics);
        
        // Update portfolio metrics
        Map<String, Double> newPortfolioMetrics = (Map<String, Double>) trainingData.get("portfolioMetrics");
        portfolioMetrics.putAll(newPortfolioMetrics);
        
        // Update market metrics
        Map<String, Double> newMarketMetrics = (Map<String, Double>) trainingData.get("marketMetrics");
        marketMetrics.putAll(newMarketMetrics);
    }
    
    // Train model
    public void trainModel() {
        // Initialize scores with default values
        investmentScores.put("default", 0.1);
        riskMetrics.put("default", 0.1);
        portfolioMetrics.put("default", 0.1);
        marketMetrics.put("default", 0.1);
    }
    
    // Get model status
    public String getStatus() {
        return "Active - Predictions: " + totalPredictions.get() + 
               ", Accuracy: " + String.format("%.2f%%", getAccuracy() * 100);
    }
}
