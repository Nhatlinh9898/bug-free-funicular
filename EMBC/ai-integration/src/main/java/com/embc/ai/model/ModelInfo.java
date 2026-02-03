package com.embc.ai.model;

import java.time.LocalDateTime;

/**
 * Class containing information about a loaded AI model.
 */
public class ModelInfo {
    private final String name;
    private final ModelType type;
    private final String path;
    private final LocalDateTime loadTime;
    private final long memoryUsage;
    private final boolean isGpuAccelerated;
    
    /**
     * Creates a new ModelInfo instance.
     * 
     * @param name The name of the model
     * @param type The type of the model
     * @param path The path where the model is loaded from
     * @param memoryUsage Memory usage in bytes
     * @param isGpuAccelerated Whether the model is using GPU acceleration
     */
    public ModelInfo(String name, ModelType type, String path, long memoryUsage, boolean isGpuAccelerated) {
        this.name = name;
        this.type = type;
        this.path = path;
        this.loadTime = LocalDateTime.now();
        this.memoryUsage = memoryUsage;
        this.isGpuAccelerated = isGpuAccelerated;
    }
    
    // Getters
    
    /**
     * @return The name of the model
     */
    public String getName() {
        return name;
    }
    
    /**
     * @return The type of the model
     */
    public ModelType getType() {
        return type;
    }
    
    /**
     * @return The path where the model is loaded from
     */
    public String getPath() {
        return path;
    }
    
    /**
     * @return The time when the model was loaded
     */
    public LocalDateTime getLoadTime() {
        return loadTime;
    }
    
    /**
     * @return Memory usage in bytes
     */
    public long getMemoryUsage() {
        return memoryUsage;
    }
    
    /**
     * @return Memory usage in a human-readable format (e.g., "512 MB")
     */
    public String getFormattedMemoryUsage() {
        if (memoryUsage < 1024) {
            return memoryUsage + " B";
        }
        
        int exp = (int) (Math.log(memoryUsage) / Math.log(1024));
        char unit = "KMGTPE".charAt(exp - 1);
        double value = memoryUsage / Math.pow(1024, exp);
        
        return String.format("%.1f %sB", value, unit);
    }
    
    /**
     * @return Whether the model is using GPU acceleration
     */
    public boolean isGpuAccelerated() {
        return isGpuAccelerated;
    }
    
    @Override
    public String toString() {
        return "ModelInfo{" +
                "name='" + name + '\'' +
                ", type=" + type +
                ", path='" + path + '\'' +
                ", loadTime=" + loadTime +
                ", memoryUsage=" + getFormattedMemoryUsage() +
                ", isGpuAccelerated=" + isGpuAccelerated +
                '}';
    }
}
