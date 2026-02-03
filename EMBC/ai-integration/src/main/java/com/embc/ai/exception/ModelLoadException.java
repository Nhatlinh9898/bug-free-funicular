package com.embc.ai.exception;

/**
 * Exception thrown when there is an error loading an AI model.
 */
public class ModelLoadException extends AIServiceException {
    private final String modelName;
    
    /**
     * Creates a new ModelLoadException.
     * 
     * @param modelName The name of the model that failed to load
     * @param message The detail message
     */
    public ModelLoadException(String modelName, String message) {
        super("Failed to load model " + modelName + ": " + message);
        this.modelName = modelName;
    }
    
    /**
     * Creates a new ModelLoadException with a cause.
     * 
     * @param modelName The name of the model that failed to load
     * @param cause The cause of the exception
     */
    public ModelLoadException(String modelName, Throwable cause) {
        super("Failed to load model " + modelName + ": " + cause.getMessage(), cause);
        this.modelName = modelName;
    }
    
    /**
     * @return The name of the model that failed to load
     */
    public String getModelName() {
        return modelName;
    }
}
