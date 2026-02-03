package com.ecommerce.commerce_ai;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class AdPredictionAI {
    
    private final Map<String, Double> clickRates = new HashMap<>();
    private final Map<String, Double> conversionRates = new HashMap<>();
    private final Map<String, Double> roiRates = new HashMap<>();
    private final Map<String, Double> engagementRates = new HashMap<>();
    
    private final AtomicInteger totalPredictions = new AtomicInteger(0);
    private final AtomicInteger accuratePredictions = new AtomicInteger(0);
    
    // Predict ad performance
    public Map<String, Double> predictAdPerformance(Map<String, Object> adData) {
        Map<String, Double> predictions = new HashMap<>();
        
        // Extract features
        String category = (String) adData.get("category");
        String targetAudience = (String) adData.get("targetAudience");
        String placement = (String) adData.get("placement");
        String timeOfDay = (String) adData.get("timeOfDay");
        
        // Calculate prediction scores
        double clickScore = calculateClickScore(adData);
        double conversionScore = calculateConversionScore(adData);
        double roiScore = calculateROIScore(adData);
        double engagementScore = calculateEngagementScore(adData);
        
        // Store predictions
        predictions.put("clickRate", clickScore);
        predictions.put("conversionRate", conversionScore);
        predictions.put("roi", roiScore);
        predictions.put("engagementRate", engagementScore);
        
        // Update statistics
        totalPredictions.incrementAndGet();
        
        return predictions;
    }
    
    // Analyze ad campaign
    public Map<String, Object> analyzeCampaign(Map<String, Object> campaignData) {
        Map<String, Object> analysis = new HashMap<>();
        
        // Extract campaign metrics
        double impressions = (double) campaignData.get("impressions");
        double clicks = (double) campaignData.get("clicks");
        double conversions = (double) campaignData.get("conversions");
        double revenue = (double) campaignData.get("revenue");
        double cost = (double) campaignData.get("cost");
        
        // Calculate metrics
        double ctr = clicks / impressions;
        double conversionRate = conversions / clicks;
        double roi = (revenue - cost) / cost;
        double cpc = cost / clicks;
        
        // Store analysis
        analysis.put("ctr", ctr);
        analysis.put("conversionRate", conversionRate);
        analysis.put("roi", roi);
        analysis.put("cpc", cpc);
        
        // Predict future performance
        Map<String, Double> futurePredictions = predictFuturePerformance(campaignData);
        analysis.putAll(futurePredictions);
        
        return analysis;
    }
    
    // Optimize ad targeting
    public Map<String, Object> optimizeTargeting(Map<String, Object> campaignData) {
        Map<String, Object> optimization = new HashMap<>();
        
        // Extract targeting data
        List<String> currentAudiences = (List<String>) campaignData.get("currentAudiences");
        Map<String, Double> performanceByAudience = (Map<String, Double>) campaignData.get("performanceByAudience");
        
        // Calculate optimization scores
        Map<String, Double> audienceScores = new HashMap<>();
        for (String audience : currentAudiences) {
            double score = calculateAudienceScore(performanceByAudience.get(audience));
            audienceScores.put(audience, score);
        }
        
        // Sort audiences by score
        List<Map.Entry<String, Double>> sortedAudiences = 
            new ArrayList<>(audienceScores.entrySet());
        sortedAudiences.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        
        // Get top audiences
        List<String> topAudiences = new ArrayList<>();
        for (int i = 0; i < Math.min(3, sortedAudiences.size()); i++) {
            topAudiences.add(sortedAudiences.get(i).getKey());
        }
        
        // Store optimization results
        optimization.put("topAudiences", topAudiences);
        optimization.put("audienceScores", audienceScores);
        
        return optimization;
    }
    
    // Calculate click score
    private double calculateClickScore(Map<String, Object> adData) {
        double baseScore = 0.1;
        
        // Add category score
        String category = (String) adData.get("category");
        double categoryScore = clickRates.getOrDefault(category, 0.0);
        baseScore += categoryScore;
        
        // Add audience score
        String audience = (String) adData.get("targetAudience");
        double audienceScore = clickRates.getOrDefault(audience, 0.0);
        baseScore += audienceScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate conversion score
    private double calculateConversionScore(Map<String, Object> adData) {
        double baseScore = 0.1;
        
        // Add placement score
        String placement = (String) adData.get("placement");
        double placementScore = conversionRates.getOrDefault(placement, 0.0);
        baseScore += placementScore;
        
        // Add time score
        String time = (String) adData.get("timeOfDay");
        double timeScore = conversionRates.getOrDefault(time, 0.0);
        baseScore += timeScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate ROI score
    private double calculateROIScore(Map<String, Object> adData) {
        double baseScore = 0.1;
        
        // Add category ROI
        String category = (String) adData.get("category");
        double categoryROI = roiRates.getOrDefault(category, 0.0);
        baseScore += categoryROI;
        
        // Add audience ROI
        String audience = (String) adData.get("targetAudience");
        double audienceROI = roiRates.getOrDefault(audience, 0.0);
        baseScore += audienceROI;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate engagement score
    private double calculateEngagementScore(Map<String, Object> adData) {
        double baseScore = 0.1;
        
        // Add content score
        String content = (String) adData.get("content");
        double contentScore = engagementRates.getOrDefault(content, 0.0);
        baseScore += contentScore;
        
        // Add format score
        String format = (String) adData.get("format");
        double formatScore = engagementRates.getOrDefault(format, 0.0);
        baseScore += formatScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate audience score
    private double calculateAudienceScore(double performance) {
        return performance * 0.8 + 0.1;
    }
    
    // Predict future performance
    private Map<String, Double> predictFuturePerformance(Map<String, Object> campaignData) {
        Map<String, Double> predictions = new HashMap<>();
        
        // Extract current metrics
        double currentCTR = (double) campaignData.get("ctr");
        double currentConversionRate = (double) campaignData.get("conversionRate");
        double currentROI = (double) campaignData.get("roi");
        
        // Calculate growth rates
        double ctrGrowth = calculateGrowthRate(currentCTR);
        double conversionGrowth = calculateGrowthRate(currentConversionRate);
        double roiGrowth = calculateGrowthRate(currentROI);
        
        // Predict future values
        double predictedCTR = currentCTR * (1 + ctrGrowth);
        double predictedConversion = currentConversionRate * (1 + conversionGrowth);
        double predictedROI = currentROI * (1 + roiGrowth);
        
        // Store predictions
        predictions.put("predictedCTR", predictedCTR);
        predictions.put("predictedConversionRate", predictedConversion);
        predictions.put("predictedROI", predictedROI);
        
        return predictions;
    }
    
    // Calculate growth rate
    private double calculateGrowthRate(double currentRate) {
        return Math.min(0.5, currentRate * 0.1);
    }
    
    // Get model accuracy
    public double getAccuracy() {
        return (double) accuratePredictions.get() / totalPredictions.get();
    }
    
    // Update model
    public void updateModel(Map<String, Object> trainingData) {
        // Update click rates
        Map<String, Double> newClickRates = (Map<String, Double>) trainingData.get("clickRates");
        clickRates.putAll(newClickRates);
        
        // Update conversion rates
        Map<String, Double> newConversionRates = (Map<String, Double>) trainingData.get("conversionRates");
        conversionRates.putAll(newConversionRates);
        
        // Update ROI rates
        Map<String, Double> newROIRates = (Map<String, Double>) trainingData.get("roIRates");
        roiRates.putAll(newROIRates);
        
        // Update engagement rates
        Map<String, Double> newEngagementRates = (Map<String, Double>) trainingData.get("engagementRates");
        engagementRates.putAll(newEngagementRates);
    }
    
    // Train model
    public void trainModel() {
        // Initialize rates with default values
        clickRates.put("default", 0.1);
        conversionRates.put("default", 0.05);
        roiRates.put("default", 0.2);
        engagementRates.put("default", 0.15);
    }
    
    // Get model status
    public String getStatus() {
        return "Active - Predictions: " + totalPredictions.get() + 
               ", Accuracy: " + String.format("%.2f%%", getAccuracy() * 100);
    }
}
