package com.embc.ai.model;

/**
 * Configuration class for text generation.
 */
public class GenerationConfig {
    private int maxNewTokens = 512;
    private double temperature = 0.7;
    private double topP = 0.9;
    private int topK = 50;
    private double repetitionPenalty = 1.1;
    private int numBeams = 1;
    private boolean doSample = true;
    private String stopToken = null;
    
    // Default constructor
    public GenerationConfig() {
    }
    
    // Getters and setters with method chaining
    
    public int getMaxNewTokens() {
        return maxNewTokens;
    }
    
    public GenerationConfig setMaxNewTokens(int maxNewTokens) {
        this.maxNewTokens = maxNewTokens;
        return this;
    }
    
    public double getTemperature() {
        return temperature;
    }
    
    public GenerationConfig setTemperature(double temperature) {
        if (temperature <= 0) {
            throw new IllegalArgumentException("Temperature must be greater than 0");
        }
        this.temperature = temperature;
        return this;
    }
    
    public double getTopP() {
        return topP;
    }
    
    public GenerationConfig setTopP(double topP) {
        if (topP <= 0 || topP > 1.0) {
            throw new IllegalArgumentException("top_p must be between 0 and 1");
        }
        this.topP = topP;
        return this;
    }
    
    public int getTopK() {
        return topK;
    }
    
    public GenerationConfig setTopK(int topK) {
        if (topK < 1) {
            throw new IllegalArgumentException("top_k must be at least 1");
        }
        this.topK = topK;
        return this;
    }
    
    public double getRepetitionPenalty() {
        return repetitionPenalty;
    }
    
    public GenerationConfig setRepetitionPenalty(double repetitionPenalty) {
        if (repetitionPenalty < 1.0) {
            throw new IllegalArgumentException("Repetition penalty must be at least 1.0");
        }
        this.repetitionPenalty = repetitionPenalty;
        return this;
    }
    
    public int getNumBeams() {
        return numBeams;
    }
    
    public GenerationConfig setNumBeams(int numBeams) {
        if (numBeams < 1) {
            throw new IllegalArgumentException("Number of beams must be at least 1");
        }
        this.numBeams = numBeams;
        return this;
    }
    
    public boolean isDoSample() {
        return doSample;
    }
    
    public GenerationConfig setDoSample(boolean doSample) {
        this.doSample = doSample;
        return this;
    }
    
    public String getStopToken() {
        return stopToken;
    }
    
    public GenerationConfig setStopToken(String stopToken) {
        this.stopToken = stopToken;
        return this;
    }
    
    @Override
    public String toString() {
        return "GenerationConfig{" +
                "maxNewTokens=" + maxNewTokens +
                ", temperature=" + temperature +
                ", topP=" + topP +
                ", topK=" + topK +
                ", repetitionPenalty=" + repetitionPenalty +
                ", numBeams=" + numBeams +
                ", doSample=" + doSample +
                ", stopToken='" + stopToken + '\'' +
                '}';
    }
}
