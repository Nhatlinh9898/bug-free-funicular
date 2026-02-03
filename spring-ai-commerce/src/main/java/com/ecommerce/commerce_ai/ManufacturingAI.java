package com.ecommerce.commerce_ai;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ManufacturingAI {
    
    private final Map<String, Double> machineEfficiency = new HashMap<>();
    private final Map<String, Double> productionRates = new HashMap<>();
    private final Map<String, Double> qualityRates = new HashMap<>();
    private final Map<String, Double> maintenanceRates = new HashMap<>();
    
    private final AtomicInteger totalPredictions = new AtomicInteger(0);
    private final AtomicInteger accuratePredictions = new AtomicInteger(0);
    
    // Predict machine performance
    public Map<String, Double> predictMachinePerformance(Map<String, Object> machineData) {
        Map<String, Double> predictions = new HashMap<>();
        
        // Extract features
        String machineId = (String) machineData.get("machineId");
        String type = (String) machineData.get("type");
        String status = (String) machineData.get("status");
        
        // Calculate prediction scores
        double efficiencyScore = calculateEfficiencyScore(machineData);
        double productionScore = calculateProductionScore(machineData);
        double qualityScore = calculateQualityScore(machineData);
        double maintenanceScore = calculateMaintenanceScore(machineData);
        
        // Store predictions
        predictions.put("efficiencyScore", efficiencyScore);
        predictions.put("productionScore", productionScore);
        predictions.put("qualityScore", qualityScore);
        predictions.put("maintenanceScore", maintenanceScore);
        
        // Update statistics
        totalPredictions.incrementAndGet();
        
        return predictions;
    }
    
    // Optimize production line
    public Map<String, Object> optimizeProductionLine(Map<String, Object> lineData) {
        Map<String, Object> optimization = new HashMap<>();
        
        // Extract line data
        List<Map<String, Object>> machines = (List<Map<String, Object>>) lineData.get("machines");
        List<Map<String, Object>> workers = (List<Map<String, Object>>) lineData.get("workers");
        List<Map<String, Object>> materials = (List<Map<String, Object>>) lineData.get("materials");
        
        // Calculate optimization scores
        Map<String, Double> machineScores = scoreMachines(machines);
        Map<String, Double> workerScores = scoreWorkers(workers);
        Map<String, Double> materialScores = scoreMaterials(materials);
        
        // Sort by scores
        List<Map.Entry<String, Double>> sortedMachines = 
            new ArrayList<>(machineScores.entrySet());
        sortedMachines.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        
        List<Map.Entry<String, Double>> sortedWorkers = 
            new ArrayList<>(workerScores.entrySet());
        sortedWorkers.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        
        List<Map.Entry<String, Double>> sortedMaterials = 
            new ArrayList<>(materialScores.entrySet());
        sortedMaterials.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        
        // Get top performers
        List<String> topMachines = new ArrayList<>();
        List<String> topWorkers = new ArrayList<>();
        List<String> topMaterials = new ArrayList<>();
        
        for (int i = 0; i < Math.min(3, sortedMachines.size()); i++) {
            topMachines.add(sortedMachines.get(i).getKey());
        }
        
        for (int i = 0; i < Math.min(3, sortedWorkers.size()); i++) {
            topWorkers.add(sortedWorkers.get(i).getKey());
        }
        
        for (int i = 0; i < Math.min(3, sortedMaterials.size()); i++) {
            topMaterials.add(sortedMaterials.get(i).getKey());
        }
        
        // Store optimization results
        optimization.put("topMachines", topMachines);
        optimization.put("topWorkers", topWorkers);
        optimization.put("topMaterials", topMaterials);
        optimization.put("machineScores", machineScores);
        optimization.put("workerScores", workerScores);
        optimization.put("materialScores", materialScores);
        
        return optimization;
    }
    
    // Predict maintenance
    public Map<String, Double> predictMaintenance(Map<String, Object> machineData) {
        Map<String, Double> predictions = new HashMap<>();
        
        // Extract features
        String machineId = (String) machineData.get("machineId");
        String type = (String) machineData.get("type");
        String status = (String) machineData.get("status");
        
        // Calculate prediction scores
        double maintenanceScore = calculateMaintenanceScore(machineData);
        double downtimeScore = calculateDowntimeScore(machineData);
        double repairScore = calculateRepairScore(machineData);
        
        // Store predictions
        predictions.put("maintenanceScore", maintenanceScore);
        predictions.put("downtimeScore", downtimeScore);
        predictions.put("repairScore", repairScore);
        
        return predictions;
    }
    
    // Calculate efficiency score
    private double calculateEfficiencyScore(Map<String, Object> machineData) {
        double baseScore = 0.1;
        
        // Add machine score
        String machineId = (String) machineData.get("machineId");
        double machineScore = machineEfficiency.getOrDefault(machineId, 0.0);
        baseScore += machineScore;
        
        // Add type score
        String type = (String) machineData.get("type");
        double typeScore = machineEfficiency.getOrDefault(type, 0.0);
        baseScore += typeScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate production score
    private double calculateProductionScore(Map<String, Object> machineData) {
        double baseScore = 0.1;
        
        // Add production rate
        String machineId = (String) machineData.get("machineId");
        double productionRate = productionRates.getOrDefault(machineId, 0.0);
        baseScore += productionRate;
        
        // Add status score
        String status = (String) machineData.get("status");
        double statusScore = productionRates.getOrDefault(status, 0.0);
        baseScore += statusScore;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate quality score
    private double calculateQualityScore(Map<String, Object> machineData) {
        double baseScore = 0.1;
        
        // Add quality rate
        String machineId = (String) machineData.get("machineId");
        double qualityRate = qualityRates.getOrDefault(machineId, 0.0);
        baseScore += qualityRate;
        
        // Add defect rate
        double defectRate = (double) machineData.get("defectRate");
        baseScore += calculateDefectScore(defectRate);
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate maintenance score
    private double calculateMaintenanceScore(Map<String, Object> machineData) {
        double baseScore = 0.1;
        
        // Add maintenance rate
        String machineId = (String) machineData.get("machineId");
        double maintenanceRate = maintenanceRates.getOrDefault(machineId, 0.0);
        baseScore += maintenanceRate;
        
        // Add age factor
        double age = (double) machineData.get("age");
        baseScore += calculateAgeFactor(age);
        
        return Math.min(1.0, baseScore);
    }
    
    // Score machines
    private Map<String, Double> scoreMachines(List<Map<String, Object>> machines) {
        Map<String, Double> scores = new HashMap<>();
        
        for (Map<String, Object> machine : machines) {
            String machineId = (String) machine.get("machineId");
            double score = calculateMachineScore(machine);
            scores.put(machineId, score);
        }
        
        return scores;
    }
    
    // Score workers
    private Map<String, Double> scoreWorkers(List<Map<String, Object>> workers) {
        Map<String, Double> scores = new HashMap<>();
        
        for (Map<String, Object> worker : workers) {
            String workerId = (String) worker.get("workerId");
            double score = calculateWorkerScore(worker);
            scores.put(workerId, score);
        }
        
        return scores;
    }
    
    // Score materials
    private Map<String, Double> scoreMaterials(List<Map<String, Object>> materials) {
        Map<String, Double> scores = new HashMap<>();
        
        for (Map<String, Object> material : materials) {
            String materialId = (String) material.get("materialId");
            double score = calculateMaterialScore(material);
            scores.put(materialId, score);
        }
        
        return scores;
    }
    
    // Calculate machine score
    private double calculateMachineScore(Map<String, Object> machine) {
        double baseScore = 0.1;
        
        // Add efficiency score
        double efficiencyScore = calculateEfficiencyScore(machine);
        baseScore += efficiencyScore * 0.3;
        
        // Add production score
        double productionScore = calculateProductionScore(machine);
        baseScore += productionScore * 0.3;
        
        // Add quality score
        double qualityScore = calculateQualityScore(machine);
        baseScore += qualityScore * 0.2;
        
        // Add maintenance score
        double maintenanceScore = calculateMaintenanceScore(machine);
        baseScore += maintenanceScore * 0.2;
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate worker score
    private double calculateWorkerScore(Map<String, Object> worker) {
        double baseScore = 0.1;
        
        // Add experience score
        double experience = (double) worker.get("experience");
        baseScore += calculateExperienceScore(experience);
        
        // Add skill score
        double skill = (double) worker.get("skill");
        baseScore += calculateSkillScore(skill);
        
        // Add performance score
        double performance = (double) worker.get("performance");
        baseScore += calculatePerformanceScore(performance);
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate material score
    private double calculateMaterialScore(Map<String, Object> material) {
        double baseScore = 0.1;
        
        // Add quality score
        double quality = (double) material.get("quality");
        baseScore += calculateQualityScore(quality);
        
        // Add cost score
        double cost = (double) material.get("cost");
        baseScore += calculateCostScore(cost);
        
        // Add availability score
        double availability = (double) material.get("availability");
        baseScore += calculateAvailabilityScore(availability);
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate defect score
    private double calculateDefectScore(double defectRate) {
        return Math.min(1.0, 1 - defectRate);
    }
    
    // Calculate age factor
    private double calculateAgeFactor(double age) {
        return Math.min(1.0, 1 - (age / 10));
    }
    
    // Calculate experience score
    private double calculateExperienceScore(double experience) {
        return Math.min(1.0, experience / 10);
    }
    
    // Calculate skill score
    private double calculateSkillScore(double skill) {
        return Math.min(1.0, skill / 100);
    }
    
    // Calculate performance score
    private double calculatePerformanceScore(double performance) {
        return Math.min(1.0, performance / 100);
    }
    
    // Calculate quality score
    private double calculateQualityScore(double quality) {
        return Math.min(1.0, quality / 100);
    }
    
    // Calculate cost score
    private double calculateCostScore(double cost) {
        return Math.min(1.0, 1 - (cost / 1000));
    }
    
    // Calculate availability score
    private double calculateAvailabilityScore(double availability) {
        return Math.min(1.0, availability / 100);
    }
    
    // Calculate downtime score
    private double calculateDowntimeScore(Map<String, Object> machineData) {
        double baseScore = 0.1;
        
        // Add maintenance score
        double maintenanceScore = calculateMaintenanceScore(machineData);
        baseScore += maintenanceScore * 0.5;
        
        // Add usage score
        double usage = (double) machineData.get("usage");
        baseScore += calculateUsageScore(usage);
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate repair score
    private double calculateRepairScore(Map<String, Object> machineData) {
        double baseScore = 0.1;
        
        // Add downtime score
        double downtimeScore = calculateDowntimeScore(machineData);
        baseScore += downtimeScore * 0.5;
        
        // Add complexity score
        double complexity = (double) machineData.get("complexity");
        baseScore += calculateComplexityScore(complexity);
        
        return Math.min(1.0, baseScore);
    }
    
    // Calculate usage score
    private double calculateUsageScore(double usage) {
        return Math.min(1.0, usage / 100);
    }
    
    // Calculate complexity score
    private double calculateComplexityScore(double complexity) {
        return Math.min(1.0, complexity / 100);
    }
    
    // Get model accuracy
    public double getAccuracy() {
        return (double) accuratePredictions.get() / totalPredictions.get();
    }
    
    // Update model
    public void updateModel(Map<String, Object> trainingData) {
        // Update machine efficiency
        Map<String, Double> newMachineEfficiency = (Map<String, Double>) trainingData.get("machineEfficiency");
        machineEfficiency.putAll(newMachineEfficiency);
        
        // Update production rates
        Map<String, Double> newProductionRates = (Map<String, Double>) trainingData.get("productionRates");
        productionRates.putAll(newProductionRates);
        
        // Update quality rates
        Map<String, Double> newQualityRates = (Map<String, Double>) trainingData.get("qualityRates");
        qualityRates.putAll(newQualityRates);
        
        // Update maintenance rates
        Map<String, Double> newMaintenanceRates = (Map<String, Double>) trainingData.get("maintenanceRates");
        maintenanceRates.putAll(newMaintenanceRates);
    }
    
    // Train model
    public void trainModel() {
        // Initialize scores with default values
        machineEfficiency.put("default", 0.1);
        productionRates.put("default", 0.1);
        qualityRates.put("default", 0.1);
        maintenanceRates.put("default", 0.1);
    }
    
    // Get model status
    public String getStatus() {
        return "Active - Predictions: " + totalPredictions.get() + 
               ", Accuracy: " + String.format("%.2f%%", getAccuracy() * 100);
    }
}
