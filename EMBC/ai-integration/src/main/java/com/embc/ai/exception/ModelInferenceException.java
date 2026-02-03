package com.embc.ai.exception;

/**
 * Exception thrown when there is an error during model inference.
 */
public class ModelInferenceException extends AIServiceException {
    private final String modelName;
    
    /**
     * Creates a new ModelInferenceException.
     * 
     * @param modelName The name of the model that failed during inference
     * @param message The detail message
     */
    public ModelInferenceException(String modelName, String message) {
        super("Inference error with model " + modelName + ": " + message);
        this.modelName = modelName;
    }
    
    /**
     * Creates a new ModelInferenceException with a cause.
     * 
     * @param modelName The name of the model that failed during inference
     * @param cause The cause of the exception
     */
    public ModelInferenceException(String modelName, Throwable cause) {
        super("Inference error with model " + modelName + ": " + cause.getMessage(), cause);
        this.modelName = modelName;
    }
    
    /**
     * @return The name of the model that failed during inference
     */
    public String getModelName() {
        return modelName;
    }
}
