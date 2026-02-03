package com.embc.ai.util;

import com.embc.ai.config.AIConfig;
import com.embc.ai.exception.ModelLoadException;
import com.embc.ai.model.ModelType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Utility class for model-related operations.
 */
public class ModelUtils {
    private static final Logger logger = LoggerFactory.getLogger(ModelUtils.class);
    
    private ModelUtils() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Gets the path where a model should be stored.
     * 
     * @param config The AI configuration
     * @param modelName The name of the model
     * @param modelType The type of the model
     * @return The path to the model directory
     */
    public static Path getModelPath(AIConfig config, String modelName, ModelType modelType) {
        String safeModelName = modelName.replaceAll("[^a-zA-Z0-9.-]", "_");
        String typeDir = modelType.name().toLowerCase().replace("_", "-");
        
        return Paths.get(
            config.getModelsDir().toString(),
            typeDir,
            safeModelName
        );
    }
    
    /**
     * Validates that a model directory exists and contains the required files.
     * 
     * @param modelPath The path to the model directory
     * @param requiredFiles List of required files (e.g., "pytorch_model.bin", "config.json")
     * @throws ModelLoadException If the model directory is invalid
     */
    public static void validateModelDirectory(Path modelPath, String... requiredFiles) 
            throws ModelLoadException {
        File modelDir = modelPath.toFile();
        
        if (!modelDir.exists() || !modelDir.isDirectory()) {
            throw new ModelLoadException(modelPath.toString(), 
                "Model directory does not exist: " + modelPath);
        }
        
        if (requiredFiles != null) {
            for (String file : requiredFiles) {
                File f = new File(modelDir, file);
                if (!f.exists() || !f.isFile()) {
                    throw new ModelLoadException(modelPath.toString(),
                        "Required model file not found: " + file);
                }
            }
        }
    }
    
    /**
     * Creates a temporary directory for model extraction.
     * 
     * @param prefix The prefix for the temporary directory
     * @return The path to the created directory
     * @throws IOException If the directory could not be created
     */
    public static Path createTempDir(String prefix) throws IOException {
        Path tempDir = Files.createTempDirectory(prefix);
        tempDir.toFile().deleteOnExit();
        return tempDir;
    }
    
    /**
     * Calculates the memory usage of a model based on its parameters and precision.
     * 
     * @param numParameters The number of parameters in the model
     * @param bits The number of bits per parameter (e.g., 32 for float32, 16 for float16)
     * @return The estimated memory usage in bytes
     */
    public static long estimateMemoryUsage(long numParameters, int bits) {
        return (numParameters * bits + 7) / 8; // Convert bits to bytes, rounding up
    }
    
    /**
     * Formats a number of bytes into a human-readable string.
     * 
     * @param bytes The number of bytes
     * @return A human-readable string (e.g., "1.5 MB")
     */
    public static String formatMemorySize(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }
    
    /**
     * Deletes a directory and all its contents recursively.
     * 
     * @param directory The directory to delete
     * @throws IOException If an I/O error occurs
     */
    public static void deleteDirectory(Path directory) throws IOException {
        if (Files.exists(directory)) {
            Files.walk(directory)
                 .map(Path::toFile)
                 .sorted((f1, f2) -> -f1.compareTo(f2)) // Reverse order to delete files before directories
                 .forEach(File::delete);
        }
    }
}
