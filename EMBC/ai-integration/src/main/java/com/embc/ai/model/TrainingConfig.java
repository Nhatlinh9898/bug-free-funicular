package com.embc.ai.model;

/**
 * Configuration class for model training.
 */
public class TrainingConfig {
    private int batchSize = 8;
    private int numEpochs = 3;
    private double learningRate = 2e-5;
    private double weightDecay = 0.01;
    private int warmupSteps = 500;
    private int maxGradNorm = 1.0;
    private String outputDir = "output";
    private String loggingDir = "logs";
    private int saveSteps = 500;
    private int loggingSteps = 100;
    private int maxSteps = -1;
    private boolean fp16 = true;
    private boolean useGpu = true;
    
    // Default constructor
    public TrainingConfig() {
    }
    
    // Getters and setters with method chaining
    
    public int getBatchSize() {
        return batchSize;
    }
    
    public TrainingConfig setBatchSize(int batchSize) {
        if (batchSize < 1) {
            throw new IllegalArgumentException("Batch size must be at least 1");
        }
        this.batchSize = batchSize;
        return this;
    }
    
    public int getNumEpochs() {
        return numEpochs;
    }
    
    public TrainingConfig setNumEpochs(int numEpochs) {
        if (numEpochs < 1) {
            throw new IllegalArgumentException("Number of epochs must be at least 1");
        }
        this.numEpochs = numEpochs;
        return this;
    }
    
    public double getLearningRate() {
        return learningRate;
    }
    
    public TrainingConfig setLearningRate(double learningRate) {
        if (learningRate <= 0) {
            throw new IllegalArgumentException("Learning rate must be greater than 0");
        }
        this.learningRate = learningRate;
        return this;
    }
    
    public double getWeightDecay() {
        return weightDecay;
    }
    
    public TrainingConfig setWeightDecay(double weightDecay) {
        if (weightDecay < 0) {
            throw new IllegalArgumentException("Weight decay cannot be negative");
        }
        this.weightDecay = weightDecay;
        return this;
    }
    
    public int getWarmupSteps() {
        return warmupSteps;
    }
    
    public TrainingConfig setWarmupSteps(int warmupSteps) {
        if (warmupSteps < 0) {
            throw new IllegalArgumentException("Warmup steps cannot be negative");
        }
        this.warmupSteps = warmupSteps;
        return this;
    }
    
    public double getMaxGradNorm() {
        return maxGradNorm;
    }
    
    public TrainingConfig setMaxGradNorm(double maxGradNorm) {
        if (maxGradNorm <= 0) {
            throw new IllegalArgumentException("Max gradient norm must be greater than 0");
        }
        this.maxGradNorm = maxGradNorm;
        return this;
    }
    
    public String getOutputDir() {
        return outputDir;
    }
    
    public TrainingConfig setOutputDir(String outputDir) {
        this.outputDir = outputDir;
        return this;
    }
    
    public String getLoggingDir() {
        return loggingDir;
    }
    
    public TrainingConfig setLoggingDir(String loggingDir) {
        this.loggingDir = loggingDir;
        return this;
    }
    
    public int getSaveSteps() {
        return saveSteps;
    }
    
    public TrainingConfig setSaveSteps(int saveSteps) {
        if (saveSteps < 1) {
            throw new IllegalArgumentException("Save steps must be at least 1");
        }
        this.saveSteps = saveSteps;
        return this;
    }
    
    public int getLoggingSteps() {
        return loggingSteps;
    }
    
    public TrainingConfig setLoggingSteps(int loggingSteps) {
        if (loggingSteps < 1) {
            throw new IllegalArgumentException("Logging steps must be at least 1");
        }
        this.loggingSteps = loggingSteps;
        return this;
    }
    
    public int getMaxSteps() {
        return maxSteps;
    }
    
    public TrainingConfig setMaxSteps(int maxSteps) {
        this.maxSteps = maxSteps;
        return this;
    }
    
    public boolean isFp16() {
        return fp16;
    }
    
    public TrainingConfig setFp16(boolean fp16) {
        this.fp16 = fp16;
        return this;
    }
    
    public boolean isUseGpu() {
        return useGpu;
    }
    
    public TrainingConfig setUseGpu(boolean useGpu) {
        this.useGpu = useGpu;
        return this;
    }
    
    @Override
    public String toString() {
        return "TrainingConfig{" +
                "batchSize=" + batchSize +
                ", numEpochs=" + numEpochs +
                ", learningRate=" + learningRate +
                ", weightDecay=" + weightDecay +
                ", warmupSteps=" + warmupSteps +
                ", maxGradNorm=" + maxGradNorm +
                ", outputDir='" + outputDir + '\'' +
                ", loggingDir='" + loggingDir + '\'' +
                ", saveSteps=" + saveSteps +
                ", loggingSteps=" + loggingSteps +
                ", maxSteps=" + maxSteps +
                ", fp16=" + fp16 +
                ", useGpu=" + useGpu +
                '}';
    }
}
