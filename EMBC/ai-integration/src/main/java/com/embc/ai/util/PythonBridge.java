package com.embc.ai.util;

import com.embc.ai.exception.AIServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Utility class for bridging between Java and Python processes.
 */
public class PythonBridge {
    private static final Logger logger = LoggerFactory.getLogger(PythonBridge.class);
    
    private final String pythonExecutable;
    private final long timeoutSeconds;
    
    /**
     * Creates a new PythonBridge with the default Python executable and timeout.
     */
    public PythonBridge() {
        this("python3", 300); // Default to python3 with 5-minute timeout
    }
    
    /**
     * Creates a new PythonBridge with the specified Python executable and timeout.
     * 
     * @param pythonExecutable The path to the Python executable
     * @param timeoutSeconds The maximum time to wait for the Python process to complete
     */
    public PythonBridge(String pythonExecutable, long timeoutSeconds) {
        this.pythonExecutable = pythonExecutable;
        this.timeoutSeconds = timeoutSeconds;
    }
    
    /**
     * Executes a Python script with the given arguments and returns the output.
     * 
     * @param scriptPath The path to the Python script
     * @param args The command-line arguments to pass to the script
     * @return The output of the script
     * @throws AIServiceException If the script execution fails or times out
     */
    public String executeScript(String scriptPath, String... args) throws AIServiceException {
        return executeScript(null, scriptPath, args);
    }
    
    /**
     * Executes a Python script with the given working directory, arguments, and environment variables.
     * 
     * @param workingDir The working directory for the Python process (can be null)
     * @param scriptPath The path to the Python script
     * @param args The command-line arguments to pass to the script
     * @return The output of the script
     * @throws AIServiceException If the script execution fails or times out
     */
    public String executeScript(File workingDir, String scriptPath, String... args) 
            throws AIServiceException {
        return executeScript(workingDir, null, scriptPath, args);
    }
    
    /**
     * Executes a Python script with the given working directory, environment variables, and arguments.
     * 
     * @param workingDir The working directory for the Python process (can be null)
     * @param envVars Environment variables to set (can be null)
     * @param scriptPath The path to the Python script
     * @param args The command-line arguments to pass to the script
     * @return The output of the script
     * @throws AIServiceException If the script execution fails or times out
     */
    public String executeScript(File workingDir, Map<String, String> envVars, 
                               String scriptPath, String... args) 
            throws AIServiceException {
        if (scriptPath == null || scriptPath.trim().isEmpty()) {
            throw new AIServiceException("Script path cannot be null or empty");
        }
        
        File scriptFile = new File(scriptPath);
        if (!scriptFile.exists() || !scriptFile.isFile()) {
            throw new AIServiceException("Script file does not exist: " + scriptPath);
        }
        
        List<String> command = new ArrayList<>();
        command.add(pythonExecutable);
        command.add(scriptFile.getAbsolutePath());
        
        if (args != null) {
            for (String arg : args) {
                if (arg != null) {
                    command.add(arg);
                }
            }
        }
        
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        
        if (workingDir != null) {
            processBuilder.directory(workingDir);
        }
        
        if (envVars != null) {
            processBuilder.environment().putAll(envVars);
        }
        
        processBuilder.redirectErrorStream(true);
        
        try {
            logger.debug("Executing Python command: {}", String.join(" ", command));
            
            Process process = processBuilder.start();
            
            // Read the output in a separate thread to prevent deadlocks
            StringBuilder output = new StringBuilder();
            Thread outputReader = new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        output.append(line).append("\n");
                        logger.debug("[Python] {}", line);
                    }
                } catch (IOException e) {
                    logger.error("Error reading Python process output", e);
                }
            });
            
            outputReader.start();
            
            // Wait for the process to complete
            boolean completed = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            
            if (!completed) {
                process.destroyForcibly();
                throw new AIServiceException("Python script execution timed out after " + 
                                           timeoutSeconds + " seconds");
            }
            
            // Wait for the output reader to finish
            outputReader.join(5000);
            
            int exitCode = process.exitValue();
            if (exitCode != 0) {
                throw new AIServiceException("Python script failed with exit code " + exitCode + 
                                           ": " + output.toString().trim());
            }
            
            return output.toString().trim();
            
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AIServiceException("Failed to execute Python script: " + e.getMessage(), e);
        }
    }
    
    /**
     * Checks if Python is available and has the required version.
     * 
     * @param requiredVersion The minimum required Python version (e.g., "3.6")
     * @return true if Python is available and meets the version requirement
     */
    public boolean checkPythonVersion(String requiredVersion) {
        try {
            String versionOutput = executeScript(
                null, 
                "-c", 
                "import sys; print('.'.join(map(str, sys.version_info[:3])))"
            );
            
            String[] actualParts = versionOutput.split("\\.");
            String[] requiredParts = requiredVersion.split("\\.");
            
            for (int i = 0; i < Math.min(actualParts.length, requiredParts.length); i++) {
                int actual = Integer.parseInt(actualParts[i]);
                int required = Integer.parseInt(requiredParts[i]);
                
                if (actual > required) {
                    return true;
                } else if (actual < required) {
                    return false;
                }
            }
            
            return true; // Versions are equal up to the length of requiredVersion
            
        } catch (Exception e) {
            logger.warn("Failed to check Python version: " + e.getMessage());
            return false;
        }
    }
}
