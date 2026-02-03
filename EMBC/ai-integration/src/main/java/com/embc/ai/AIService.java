package com.embc.ai;

import com.embc.ai.config.AIConfig;
import com.embc.ai.exception.AIServiceException;
import com.embc.ai.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * Main service class for AI operations in the EMBC system.
 * Provides a unified interface for text generation, embeddings, model management, and training.
 */
public class AIService implements AutoCloseable {
    private static final Logger logger = LoggerFactory.getLogger(AIService.class);
    
    private final AIConfig config;
    private final PythonBridge pythonBridge;
    private final ExecutorService executorService;
    private final Map<String, Object> loadedModels;
    private boolean isShutdown = false;
    
    /**
     * Creates a new AIService with default configuration.
     */
    public AIService() {
        this(new AIConfig());
    }
    
    /**
     * Creates a new AIService with custom configuration.
     * 
     * @param config The AI configuration to use
     */
    public AIService(AIConfig config) {
        this.config = config != null ? config : new AIConfig();
        
        // Initialize components
        this.modelManager = new AIModelManager(this.config);
        this.textGenerator = new TextGenerator(this.config, modelManager);
        this.embeddingService = new EmbeddingService(this.config, modelManager);
        this.trainingService = new AITrainingService(this.config, modelManager);
        
        logger.info("AIService initialized with config: {}", this.config);
    }
    
    // ===== Text Generation =====
    
    /**
     * Generate text based on a prompt.
     * 
     * @param prompt The input prompt
     * @return Generated text
     */
    public String generateText(String prompt) {
        return generateText(prompt, new GenerationConfig());
    }
    
    /**
     * Generate text with custom configuration.
     * 
     * @param prompt The input prompt
     * @param config Generation configuration
     * @return Generated text
     */
    public String generateText(String prompt, GenerationConfig config) {
        try {
            return textGenerator.generate(prompt, config);
        } catch (Exception e) {
            logger.error("Text generation failed", e);
            throw new AIServiceException("Failed to generate text", e);
        }
    }
    
    /**
     * Generate text asynchronously.
     * 
     * @param prompt The input prompt
     * @return Future with generated text
     */
    public CompletableFuture<String> generateTextAsync(String prompt) {
        return generateTextAsync(prompt, new GenerationConfig());
    }
    
    /**
     * Generate text asynchronously with custom configuration.
     * 
     * @param prompt The input prompt
     * @param config Generation configuration
     * @return Future with generated text
     */
    public CompletableFuture<String> generateTextAsync(String prompt, GenerationConfig config) {
        return CompletableFuture.supplyAsync(() -> generateText(prompt, config));
    }
    
    // ===== Embeddings =====
    
    /**
     * Get embeddings for a text.
     * 
     * @param text Input text
     * @return Embedding vector
     */
    public float[] getEmbedding(String text) {
        try {
            return embeddingService.embed(text);
        } catch (Exception e) {
            logger.error("Embedding generation failed", e);
            throw new AIServiceException("Failed to generate embeddings", e);
        }
    }
    
    /**
     * Get embeddings for multiple texts.
     * 
     * @param texts List of input texts
     * @return List of embedding vectors
     */
    public List<float[]> getEmbeddings(List<String> texts) {
        try {
            return embeddingService.batchEmbed(texts);
        } catch (Exception e) {
            logger.error("Batch embedding generation failed", e);
            throw new AIServiceException("Failed to generate batch embeddings", e);
        }
    }
    
    // ===== Model Management =====
    
    /**
     * Load a model.
     * 
     * @param modelName Name of the model to load
     * @param modelType Type of the model
     */
    public void loadModel(String modelName, ModelType modelType) {
        try {
            modelManager.loadModel(modelName, modelType);
        } catch (Exception e) {
            logger.error("Failed to load model: {}", modelName, e);
            throw new AIServiceException("Failed to load model: " + modelName, e);
        }
    }
    
    /**
     * Unload a model.
     * 
     * @param modelName Name of the model to unload
     */
    public void unloadModel(String modelName) {
        try {
            modelManager.unloadModel(modelName);
        } catch (Exception e) {
            logger.error("Failed to unload model: {}", modelName, e);
            throw new AIServiceException("Failed to unload model: " + modelName, e);
        }
    }
    
    /**
     * Get information about loaded models.
     * 
     * @return Map of model names to model information
     */
    public Map<String, ModelInfo> getLoadedModels() {
        return modelManager.getLoadedModels();
    }
    
    // ===== Training =====
    
    /**
     * Fine-tune a model with the given dataset.
     * 
     * @param dataset Training dataset
     * @param config Training configuration
     * @return Training result
     */
    public TrainingResult trainModel(TrainingDataset dataset, TrainingConfig config) {
        try {
            return trainingService.train(dataset, config);
        } catch (Exception e) {
            logger.error("Model training failed", e);
            throw new AIServiceException("Model training failed", e);
        }
    }
    
    /**
     * Fine-tune a model asynchronously.
     * 
     * @param dataset Training dataset
     * @param config Training configuration
     * @return Future with training result
     */
    public CompletableFuture<TrainingResult> trainModelAsync(TrainingDataset dataset, TrainingConfig config) {
        return CompletableFuture.supplyAsync(() -> trainModel(dataset, config));
    }
    
    // ===== Utility Methods =====
    
    /**
     * Get the current AI configuration.
     * 
     * @return Current AI configuration
     */
    public AIConfig getConfig() {
        return config;
    }
    
    /**
     * Clean up resources.
     */
    public void shutdown() {
        logger.info("Shutting down AIService");
        modelManager.shutdown();
    }
    
    @Override
    protected void finalize() throws Throwable {
        try {
            shutdown();
        } finally {
            super.finalize();
        }
    }
}
