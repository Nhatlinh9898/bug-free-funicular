package com.embc.ai.exception;

/**
 * Exception thrown when there is an error during model training.
 */
public class ModelTrainingException extends AIServiceException {
    private final String modelName;
    
    /**
     * Creates a new ModelTrainingException.
     * 
     * @param modelName The name of the model that failed to train
     * @param message The detail message
     */
    public ModelTrainingException(String modelName, String message) {
        super("Training failed for model " + modelName + ": " + message);
        this.modelName = modelName;
    }
    
    /**
     * Creates a new ModelTrainingException with a cause.
     * 
     * @param modelName The name of the model that failed to train
     * @param cause The cause of the exception
     */
    public ModelTrainingException(String modelName, Throwable cause) {
        super("Training failed for model " + modelName + ": " + cause.getMessage(), cause);
        this.modelName = modelName;
    }
    
    /**
     * @return The name of the model that failed to train
     */
    public String getModelName() {
        return modelName;
    }
}
