package com.embc.ai.config;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Configuration class for AI services.
 */
public class AIConfig {
    // Model paths
    private Path modelsDir;
    private Path cacheDir;
    private Path logsDir;
    
    // Default model settings
    private String defaultTextModel = "embc/text-generator";
    private String defaultEmbeddingModel = "embc/embedding-model";
    
    // Performance settings
    private int maxBatchSize = 32;
    private int maxSequenceLength = 2048;
    private int embeddingDimension = 768;
    private boolean useGpu = true;
    private int numGpuLayers = -1; // -1 for all layers
    
    // Memory settings
    private long maxMemoryUsage = 8L * 1024 * 1024 * 1024; // 8GB
    private float gpuMemoryUtilization = 0.9f;
    
    // Threading
    private int numThreads = Math.max(1, Runtime.getRuntime().availableProcessors() / 2);
    
    public AIConfig() {
        // Default to user's home directory
        String userHome = System.getProperty("user.home");
        this.modelsDir = Paths.get(userHome, ".embc", "models");
        this.cacheDir = Paths.get(userHome, ".embc", "cache");
        this.logsDir = Paths.get(userHome, ".embc", "logs");
        
        // Auto-detect GPU
        this.useGpu = detectGpu();
    }
    
    private boolean detectGpu() {
        try {
            // Try to load CUDA
            Class.forName("org.bytedeco.cuda.global.cudart");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
    
    // Getters and setters
    
    public Path getModelsDir() {
        return modelsDir;
    }
    
    public void setModelsDir(Path modelsDir) {
        this.modelsDir = modelsDir;
    }
    
    public Path getCacheDir() {
        return cacheDir;
    }
    
    public void setCacheDir(Path cacheDir) {
        this.cacheDir = cacheDir;
    }
    
    public Path getLogsDir() {
        return logsDir;
    }
    
    public void setLogsDir(Path logsDir) {
        this.logsDir = logsDir;
    }
    
    public String getDefaultTextModel() {
        return defaultTextModel;
    }
    
    public void setDefaultTextModel(String defaultTextModel) {
        this.defaultTextModel = defaultTextModel;
    }
    
    public String getDefaultEmbeddingModel() {
        return defaultEmbeddingModel;
    }
    
    public void setDefaultEmbeddingModel(String defaultEmbeddingModel) {
        this.defaultEmbeddingModel = defaultEmbeddingModel;
    }
    
    public int getMaxBatchSize() {
        return maxBatchSize;
    }
    
    public void setMaxBatchSize(int maxBatchSize) {
        this.maxBatchSize = maxBatchSize;
    }
    
    public int getMaxSequenceLength() {
        return maxSequenceLength;
    }
    
    public void setMaxSequenceLength(int maxSequenceLength) {
        this.maxSequenceLength = maxSequenceLength;
    }
    
    public int getEmbeddingDimension() {
        return embeddingDimension;
    }
    
    public void setEmbeddingDimension(int embeddingDimension) {
        this.embeddingDimension = embeddingDimension;
    }
    
    public boolean isUseGpu() {
        return useGpu;
    }
    
    public void setUseGpu(boolean useGpu) {
        this.useGpu = useGpu;
    }
    
    public int getNumGpuLayers() {
        return numGpuLayers;
    }
    
    public void setNumGpuLayers(int numGpuLayers) {
        this.numGpuLayers = numGpuLayers;
    }
    
    public long getMaxMemoryUsage() {
        return maxMemoryUsage;
    }
    
    public void setMaxMemoryUsage(long maxMemoryUsage) {
        this.maxMemoryUsage = maxMemoryUsage;
    }
    
    public float getGpuMemoryUtilization() {
        return gpuMemoryUtilization;
    }
    
    public void setGpuMemoryUtilization(float gpuMemoryUtilization) {
        if (gpuMemoryUtilization <= 0 || gpuMemoryUtilization > 1) {
            throw new IllegalArgumentException("GPU memory utilization must be between 0 and 1");
        }
        this.gpuMemoryUtilization = gpuMemoryUtilization;
    }
    
    public int getNumThreads() {
        return numThreads;
    }
    
    public void setNumThreads(int numThreads) {
        if (numThreads < 1) {
            throw new IllegalArgumentException("Number of threads must be at least 1");
        }
        this.numThreads = numThreads;
    }
    
    @Override
    public String toString() {
        return "AIConfig{" +
                "modelsDir=" + modelsDir +
                ", cacheDir=" + cacheDir +
                ", logsDir=" + logsDir +
                ", defaultTextModel='" + defaultTextModel + '\'' +
                ", defaultEmbeddingModel='" + defaultEmbeddingModel + '\'' +
                ", maxBatchSize=" + maxBatchSize +
                ", maxSequenceLength=" + maxSequenceLength +
                ", embeddingDimension=" + embeddingDimension +
                ", useGpu=" + useGpu +
                ", numGpuLayers=" + numGpuLayers +
                ", maxMemoryUsage=" + maxMemoryUsage +
                ", gpuMemoryUtilization=" + gpuMemoryUtilization +
                ", numThreads=" + numThreads +
                '}';
    }
}
