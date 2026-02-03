package com.embc.ai.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Class containing the results of a model training run.
 */
public class TrainingResult {
    private final boolean success;
    private final String modelPath;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final Map<String, Double> metrics;
    private final String errorMessage;
    
    /**
     * Creates a new successful training result.
     * 
     * @param modelPath Path where the trained model is saved
     * @param startTime When the training started
     * @param endTime When the training completed
     * @param metrics Training metrics (e.g., loss, accuracy)
     */
    public TrainingResult(String modelPath, LocalDateTime startTime, 
                         LocalDateTime endTime, Map<String, Double> metrics) {
        this.success = true;
        this.modelPath = modelPath;
        this.startTime = startTime;
        this.endTime = endTime;
        this.metrics = metrics;
        this.errorMessage = null;
    }
    
    /**
     * Creates a new failed training result.
     * 
     * @param errorMessage Description of the error that occurred
     * @param startTime When the training started
     * @param endTime When the training failed
     */
    public TrainingResult(String errorMessage, LocalDateTime startTime, LocalDateTime endTime) {
        this.success = false;
        this.modelPath = null;
        this.startTime = startTime;
        this.endTime = endTime;
        this.metrics = null;
        this.errorMessage = errorMessage;
    }
    
    // Getters
    
    /**
     * @return Whether the training was successful
     */
    public boolean isSuccess() {
        return success;
    }
    
    /**
     * @return Path where the trained model is saved, or null if training failed
     */
    public String getModelPath() {
        return modelPath;
    }
    
    /**
     * @return When the training started
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    /**
     * @return When the training completed or failed
     */
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    /**
     * @return Duration of the training
     */
    public Duration getDuration() {
        return Duration.between(startTime, endTime);
    }
    
    /**
     * @return Training metrics (e.g., loss, accuracy), or null if training failed
     */
    public Map<String, Double> getMetrics() {
        return metrics;
    }
    
    /**
     * Gets a specific metric value.
     * 
     * @param name Name of the metric
     * @return The metric value, or null if not found
     */
    public Double getMetric(String name) {
        return metrics != null ? metrics.get(name) : null;
    }
    
    /**
     * @return Error message if training failed, or null if successful
     */
    public String getErrorMessage() {
        return errorMessage;
    }
    
    @Override
    public String toString() {
        if (success) {
            return "TrainingResult{" +
                    "success=true" +
                    ", modelPath='" + modelPath + '\'' +
                    ", duration=" + getDuration().getSeconds() + "s" +
                    ", metrics=" + metrics +
                    '}';
        } else {
            return "TrainingResult{" +
                    "success=false" +
                    ", errorMessage='" + errorMessage + '\'' +
                    ", duration=" + getDuration().getSeconds() + "s" +
                    '}';
        }
    }
}
