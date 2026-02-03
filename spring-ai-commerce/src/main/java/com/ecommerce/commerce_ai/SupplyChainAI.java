package com.ecommerce.commerce_ai;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class SupplyChainAI {
    
    private final Map<String, Double> supplierScores = new HashMap<>();
    private final Map<String, Double> deliveryTimes = new HashMap<>();
    private final Map<String, Double> qualityScores = new HashMap<>();
    private final Map<String, Double> costEfficiency = new HashMap<>();
    
    private final AtomicInteger totalPredictions = new AtomicInteger(0);
    private final AtomicInteger accuratePredictions = new AtomicInteger(0);
    
    // Predict supplier performance
    public Map<String, Double> predictSupplierPerformance(Map<String, Object> supplierData) {
        Map<String, Double> predictions = new HashMap<>();
        
        // Extract features
        String supplierId = (String) supplierData.get("supplierId");
        String category = (String) supplierData.get("category");
        String region = (String) supplierData.get("region");
        
        // Calculate prediction scores
        double deliveryScore = calculateDeliveryScore(supplierData);
        double qualityScore = calculateQualityScore(supplierData);
        double costScore = calculateCostScore(supplierData);
        double reliabilityScore = calculateReliabilityScore(supplierData);
        
        // Store predictions
        predictions.put("deliveryScore", deliveryScore);
        predictions.put("qualityScore", qualityScore);
        predictions.put("costScore", costScore);
        predictions.put("reliabilityScore", reliabilityScore);
        
        // Update statistics
        totalPredictions.incrementAndGet();
        
        return predictions;
    }
    
    // Optimize supply chain
    public Map<String, Object> optimizeSupplyChain(Map<String, Object> chainData) {
        Map<String, Object> optimization = new HashMap<>();
        
        // Extract chain data
        List<Map<String, Object>> suppliers = (List<Map<String, Object>>) chainData.get("suppliers");
        List<Map<String, Object>> warehouses = (List<Map<String, Object>>) chainData.get("warehouses");
        List<Map<String, Object>> routes = (List<Map<String, Object>>) chainData.get("routes");
        
        // Calculate optimization scores
        Map<String, Double> supplierScores = scoreSuppliers(suppliers);
        Map<String, Double> warehouseScores = scoreWarehouses(warehouses);
        Map<String, Double> routeScores = scoreRoutes(routes);
        
        // Sort by scores
        List<Map.Entry<String, Double>> sortedSuppliers = 
            new ArrayList<>(supplierScores.entrySet());
        sortedSuppliers.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        
        List<Map.Entry<String, Double>> sortedWarehouses = 
            new ArrayList<>(warehouseScores.entrySet());
        sortedWarehouses.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        
        List<Map.Entry<String, Double>> sortedRoutes = 
            new ArrayList<>(routeScores.entrySet());
        sortedRoutes.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        
        // Get top performers
        List<String> topSuppliers = new ArrayList<>();
        List<String> topWarehouses = new ArrayList<>();
        List<String> topRoutes = new ArrayList<>();
        
        for (int i = 0; i < Math.min(3, sortedSuppliers.size()); i++) {
            topSuppliers.add(sortedSuppliers.get(i).getKey());
        }
        
        for (int i = 0; i < Math.min(3, sortedWarehouses.size()); i++) {
            topWarehouses.add(sortedWarehouses.get(i).getKey());
        }
        
        for (int i = 0; i < Math.min(3, sortedRoutes.size()); i++) {
            topRoutes.add(sortedRoutes.get(i).getKey());
        }
        
        // Store optimization results
        optimization.put("topSuppliers", topSuppliers);
        optimization.put("topWarehouses", topWarehouses);
        optimization.put("topRoutes", topRoutes);
        optimization.put("supplierScores", supplierScores);
        optimization.put("warehouseScores", warehouseScores);
        optimization.put("routeScores", routeScores);
        
        return optimization;
    }
    
    // Predict demand
    public Map<String, Double> predictDemand(Map<String, Object> productData) {
        Map<String, Double> predictions = new HashMap<>();
        
        // Extract features
        String productId = (String) productData.get("productId");
        String category = (String) productData.get("category");
        String season = (String) productData.get("season");
        
        // Calculate prediction scores
        double shortTermDemand = calculateShortTermDemand(productData);
        double mediumTermDemand = calculateMediumTermDemand(productData);
        double longTermDemand = calculateLongTermDemand(productData);
        
        // Store predictions
        predictions.put("shortTerm", shortTermDemand);
        predictions.put("mediumTerm", mediumTermDemand);
        predictions.put("longTerm", longTermDemand);
        
        return predictions;
    }
    
    // Calculate delivery score
    private double calculateDeliveryScore(Map<String, Object> supplierData) {
        double baseScore = 0.1;
        
        // Add supplier score
        String supplierId = (String) supplierData.get("supplierId");
        double supplierScore = supplierScores.getOrDefault(supplierId, 0.0);
        baseScore += supplierScore;
        
        // Add region score
        String region = (String) supplierData.get("region");
        double regionScore = deliveryTimes.getOrDefault(region, 0.0);
        baseScore += regionScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate quality score
    private double calculateQualityScore(Map<String, Object> supplierData) {
        double baseScore = 0.1;
        
        // Add quality score
        String supplierId = (String) supplierData.get("supplierId");
        double qualityScore = qualityScores.getOrDefault(supplierId, 0.0);
        baseScore += qualityScore;
        
        // Add category score
        String category = (String) supplierData.get("category");
        double categoryScore = qualityScores.getOrDefault(category, 0.0);
        baseScore += categoryScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate cost score
    private double calculateCostScore(Map<String, Object> supplierData) {
        double baseScore = 0.1;
        
        // Add cost efficiency
        String supplierId = (String) supplierData.get("supplierId");
        double costEfficiencyScore = costEfficiency.getOrDefault(supplierId, 0.0);
        baseScore += costEfficiencyScore;
        
        // Add volume discount
        double volume = (double) supplierData.get("volume");
        baseScore += calculateVolumeDiscount(volume);
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate reliability score
    private double calculateReliabilityScore(Map<String, Object> supplierData) {
        double baseScore = 0.1;
        
        // Add delivery reliability
        String supplierId = (String) supplierData.get("supplierId");
        double deliveryScore = deliveryTimes.getOrDefault(supplierId, 0.0);
        baseScore += deliveryScore;
        
        // Add quality reliability
        double qualityScore = qualityScores.getOrDefault(supplierId, 0.0);
        baseScore += qualityScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Score suppliers
    private Map<String, Double> scoreSuppliers(List<Map<String, Object>> suppliers) {
        Map<String, Double> scores = new HashMap<>();
        
        for (Map<String, Object> supplier : suppliers) {
            String supplierId = (String) supplier.get("supplierId");
            double score = calculateSupplierScore(supplier);
            scores.put(supplierId, score);
        }
        
        return scores;
    }
    
    // Score warehouses
    private Map<String, Double> scoreWarehouses(List<Map<String, Object>> warehouses) {
        Map<String, Double> scores = new HashMap<>();
        
        for (Map<String, Object> warehouse : warehouses) {
            String warehouseId = (String) warehouse.get("warehouseId");
            double score = calculateWarehouseScore(warehouse);
            scores.put(warehouseId, score);
        }
        
        return scores;
    }
    
    // Score routes
    private Map<String, Double> scoreRoutes(List<Map<String, Object>> routes) {
        Map<String, Double> scores = new HashMap<>();
        
        for (Map<String, Object> route : routes) {
            String routeId = (String) route.get("routeId");
            double score = calculateRouteScore(route);
            scores.put(routeId, score);
        }
        
        return scores;
    }
    
    // Calculate supplier score
    private double calculateSupplierScore(Map<String, Object> supplier) {
        double baseScore = 0.1;
        
        // Add delivery score
        double deliveryScore = calculateDeliveryScore(supplier);
        baseScore += deliveryScore * 0.3;
        
        // Add quality score
        double qualityScore = calculateQualityScore(supplier);
        baseScore += qualityScore * 0.3;
        
        // Add cost score
        double costScore = calculateCostScore(supplier);
        baseScore += costScore * 0.2;
        
        // Add reliability score
        double reliabilityScore = calculateReliabilityScore(supplier);
        baseScore += reliabilityScore * 0.2;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate warehouse score
    private double calculateWarehouseScore(Map<String, Object> warehouse) {
        double baseScore = 0.1;
        
        // Add capacity score
        double capacity = (double) warehouse.get("capacity");
        baseScore += calculateCapacityScore(capacity);
        
        // Add location score
        String location = (String) warehouse.get("location");
        baseScore += calculateLocationScore(location);
        
        // Add efficiency score
        double efficiency = (double) warehouse.get("efficiency");
        baseScore += calculateEfficiencyScore(efficiency);
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate route score
    private double calculateRouteScore(Map<String, Object> route) {
        double baseScore = 0.1;
        
        // Add distance score
        double distance = (double) route.get("distance");
        baseScore += calculateDistanceScore(distance);
        
        // Add time score
        double time = (double) route.get("time");
        baseScore += calculateTimeScore(time);
        
        // Add cost score
        double cost = (double) route.get("cost");
        baseScore += calculateCostScore(cost);
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate capacity score
    private double calculateCapacityScore(double capacity) {
        return Math.min(1.0, capacity / 1000000);
    }
    
    // Calculate location score
    private double calculateLocationScore(String location) {
        return Math.min(1.0, location.length() * 0.01);
    }
    
    // Calculate efficiency score
    private double calculateEfficiencyScore(double efficiency) {
        return Math.min(1.0, efficiency / 100);
    }
    
    // Calculate distance score
    private double calculateDistanceScore(double distance) {
        return Math.min(1.0, 1 - (distance / 1000000));
    }
    
    // Calculate time score
    private double calculateTimeScore(double time) {
        return Math.min(1.0, 1 - (time / 24));
    }
    
    // Calculate cost score
    private double calculateCostScore(double cost) {
        return Math.min(1.0, 1 - (cost / 1000000));
    }
    
    // Calculate volume discount
    private double calculateVolumeDiscount(double volume) {
        return Math.min(1.0, volume * 0.0001);
    }
    
    // Calculate short-term demand
    private double calculateShortTermDemand(Map<String, Object> productData) {
        double baseScore = 0.1;
        
        // Add seasonal score
        String season = (String) productData.get("season");
        double seasonalScore = calculateSeasonalScore(season);
        baseScore += seasonalScore;
        
        // Add trend score
        double trendScore = calculateTrendScore(productData);
        baseScore += trendScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate medium-term demand
    private double calculateMediumTermDemand(Map<String, Object> productData) {
        double baseScore = 0.1;
        
        // Add market score
        double marketScore = calculateMarketScore(productData);
        baseScore += marketScore;
        
        // Add competition score
        double competitionScore = calculateCompetitionScore(productData);
        baseScore += competitionScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate long-term demand
    private double calculateLongTermDemand(Map<String, Object> productData) {
        double baseScore = 0.1;
        
        // Add economic score
        double economicScore = calculateEconomicScore(productData);
        baseScore += economicScore;
        
        // Add technological score
        double techScore = calculateTechScore(productData);
        baseScore += techScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate seasonal score
    private double calculateSeasonalScore(String season) {
        return Math.min(1.0, season.length() * 0.01);
    }
    
    // Calculate trend score
    private double calculateTrendScore(Map<String, Object> productData) {
        double baseScore = 0.1;
        
        // Add historical data
        double historicalScore = calculateHistoricalScore(productData);
        baseScore += historicalScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate market score
    private double calculateMarketScore(Map<String, Object> productData) {
        double baseScore = 0.1;
        
        // Add market size
        double marketSize = (double) productData.get("marketSize");
        baseScore += marketSize * 0.0001;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate competition score
    private double calculateCompetitionScore(Map<String, Object> productData) {
        double baseScore = 0.1;
        
        // Add competition level
        double competitionLevel = (double) productData.get("competitionLevel");
        baseScore += competitionLevel * 0.01;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate economic score
    private double calculateEconomicScore(Map<String, Object> productData) {
        double baseScore = 0.1;
        
        // Add GDP growth
        double gdpGrowth = (double) productData.get("gdpGrowth");
        baseScore += gdpGrowth * 0.01;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate technological score
    private double calculateTechScore(Map<String, Object> productData) {
        double baseScore = 0.1;
        
        // Add tech adoption
        double techAdoption = (double) productData.get("techAdoption");
        baseScore += techAdoption * 0.01;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate historical score
    private double calculateHistoricalScore(Map<String, Object> productData) {
        double baseScore = 0.1;
        
        // Add historical data
        double historicalData = (double) productData.get("historicalData");
        baseScore += historicalData * 0.01;
        
        return Math.min(1.0, baseScore);
    }
    
    // Get model accuracy
    public double getAccuracy() {
        return (double) accuratePredictions.get() / totalPredictions.get();
    }
    
    // Update model
    public void updateModel(Map<String, Object> trainingData) {
        // Update supplier scores
        Map<String, Double> newSupplierScores = (Map<String, Double>) trainingData.get("supplierScores");
        supplierScores.putAll(newSupplierScores);
        
        // Update delivery times
        Map<String, Double> newDeliveryTimes = (Map<String, Double>) trainingData.get("deliveryTimes");
        deliveryTimes.putAll(newDeliveryTimes);
        
        // Update quality scores
        Map<String, Double> newQualityScores = (Map<String, Double>) trainingData.get("qualityScores");
        qualityScores.putAll(newQualityScores);
        
        // Update cost efficiency
        Map<String, Double> newCostEfficiency = (Map<String, Double>) trainingData.get("costEfficiency");
        costEfficiency.putAll(newCostEfficiency);
    }
    
    // Train model
    public void trainModel() {
        // Initialize scores with default values
        supplierScores.put("default", 0.1);
        deliveryTimes.put("default", 0.1);
        qualityScores.put("default", 0.1);
        costEfficiency.put("default", 0.1);
    }
    
    // Get model status
    public String getStatus() {
        return "Active - Predictions: " + totalPredictions.get() + 
               ", Accuracy: " + String.format("%.2f%%", getAccuracy() * 100);
    }
}
