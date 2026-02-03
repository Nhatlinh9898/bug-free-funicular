package com.embc.ai.util;

import com.embc.ai.exception.AIServiceException;
import com.embc.ai.model.TrainingDataset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Utility class for data processing operations.
 */
public class DataUtils {
    private static final Logger logger = LoggerFactory.getLogger(DataUtils.class);
    
    private DataUtils() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Validates that a training dataset is properly formatted.
     * 
     * @param dataset The dataset to validate
     * @throws AIServiceException If the dataset is invalid
     */
    public static void validateDataset(TrainingDataset dataset) throws AIServiceException {
        if (dataset == null) {
            throw new AIServiceException("Dataset cannot be null");
        }
        
        if (dataset.isEmpty()) {
            throw new AIServiceException("Dataset cannot be empty");
        }
        
        // Add more validation based on dataset format if needed
    }
    
    /**
     * Splits a dataset into training and validation sets.
     * 
     * @param dataset The dataset to split
     * @param validationRatio The ratio of examples to use for validation (0.0 to 1.0)
     * @return An array containing [trainingDataset, validationDataset]
     * @throws AIServiceException If the validation ratio is invalid
     */
    public static TrainingDataset[] splitDataset(TrainingDataset dataset, double validationRatio) 
            throws AIServiceException {
        if (validationRatio <= 0 || validationRatio >= 1.0) {
            throw new AIServiceException("Validation ratio must be between 0 and 1");
        }
        
        List<Object> examples = dataset.getExamples();
        int splitIndex = (int) (examples.size() * (1.0 - validationRatio));
        
        List<Object> trainExamples = examples.subList(0, splitIndex);
        List<Object> valExamples = examples.subList(splitIndex, examples.size());
        
        TrainingDataset trainDataset = new TrainingDataset(
            dataset.getName() + "-train",
            dataset.getDescription() + " (Training set)",
            trainExamples,
            dataset.getFormat(),
            dataset.getPath()
        );
        
        TrainingDataset valDataset = new TrainingDataset(
            dataset.getName() + "-val",
            dataset.getDescription() + " (Validation set)",
            valExamples,
            dataset.getFormat(),
            dataset.getPath()
        );
        
        return new TrainingDataset[]{trainDataset, valDataset};
    }
    
    /**
     * Creates a temporary file with the given content.
     * 
     * @param prefix The prefix for the temporary file
     * @param suffix The suffix for the temporary file
     * @param content The content to write to the file
     * @return The path to the created file
     * @throws AIServiceException If the file could not be created
     */
    public static Path createTempFile(String prefix, String suffix, String content) 
            throws AIServiceException {
        try {
            Path tempFile = Files.createTempFile(prefix, suffix);
            tempFile.toFile().deleteOnExit();
            Files.writeString(tempFile, content);
            return tempFile;
        } catch (IOException e) {
            throw new AIServiceException("Failed to create temporary file", e);
        }
    }
    
    /**
     * Converts a map to a JSON string.
     * 
     * @param map The map to convert
     * @return A JSON string representation of the map
     */
    public static String mapToJson(Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return "{}";
        }
        
        StringBuilder sb = new StringBuilder("{\n");
        int i = 0;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            sb.append("  \"").append(entry.getKey()).append("\": ");
            
            Object value = entry.getValue();
            if (value instanceof String) {
                sb.append("\"").append(escapeJsonString(value.toString())).append("\"");
            } else if (value instanceof Number || value instanceof Boolean) {
                sb.append(value);
            } else if (value == null) {
                sb.append("null");
            } else {
                sb.append("\"").append(escapeJsonString(value.toString())).append("\"");
            }
            
            if (++i < map.size()) {
                sb.append(",\n");
            } else {
                sb.append("\n");
            }
        }
        sb.append("}");
        
        return sb.toString();
    }
    
    /**
     * Escapes special characters in a string for JSON.
     * 
     * @param input The input string
     * @return The escaped string
     */
    private static String escapeJsonString(String input) {
        if (input == null) {
            return "";
        }
        
        return input.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\b", "\\b")
                   .replace("\f", "\\f")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}
