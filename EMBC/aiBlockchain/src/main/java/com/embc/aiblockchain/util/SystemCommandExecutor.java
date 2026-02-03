package com.embc.aiblockchain.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * Utility class to execute system commands with timeout and output handling
 */
public class SystemCommandExecutor {
    private static final Logger logger = LoggerFactory.getLogger(SystemCommandExecutor.class);
    
    private final List<String> command;
    private final String workingDirectory;
    private final Map<String, String> environment;
    private long timeout = 5; // Default timeout in minutes
    private TimeUnit timeoutUnit = TimeUnit.MINUTES;
    
    private Process process;
    private StreamGobbler outputGobbler;
    private StreamGobbler errorGobbler;
    
    public SystemCommandExecutor(List<String> command, String workingDirectory, Map<String, String> environment) {
        this.command = command;
        this.workingDirectory = workingDirectory;
        this.environment = environment;
    }
    
    public SystemCommandExecutor withTimeout(long timeout, TimeUnit unit) {
        this.timeout = timeout;
        this.timeoutUnit = unit;
        return this;
    }
    
    public int execute() throws Exception {
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        
        // Set working directory
        if (workingDirectory != null) {
            processBuilder.directory(new File(workingDirectory));
        }
        
        // Set environment variables
        if (environment != null) {
            Map<String, String> env = processBuilder.environment();
            env.putAll(environment);
        }
        
        // Redirect error stream to output stream
        processBuilder.redirectErrorStream(true);
        
        logger.debug("Executing command: {}", String.join(" ", command));
        process = processBuilder.start();
        
        // Start output and error stream gobblers
        outputGobbler = new StreamGobbler(process.getInputStream(), "OUTPUT");
        errorGobbler = new StreamGobbler(process.getErrorStream(), "ERROR");
        
        outputGobbler.start();
        errorGobbler.start();
        
        // Wait for the process to complete or timeout
        if (timeout > 0) {
            if (!process.waitFor(timeout, timeoutUnit)) {
                process.destroy();
                if (process.isAlive()) {
                    process.destroyForcibly();
                }
                throw new TimeoutException("Command timed out after " + timeout + " " + timeoutUnit.toString().toLowerCase());
            }
        } else {
            process.waitFor();
        }
        
        // Wait for the output gobblers to finish
        outputGobbler.join(1000);
        errorGobbler.join(1000);
        
        return process.exitValue();
    }
    
    public List<String> getStandardOutput() {
        return outputGobbler != null ? outputGobbler.getOutput() : new ArrayList<>();
    }
    
    public List<String> getErrorOutput() {
        return errorGobbler != null ? errorGobbler.getOutput() : new ArrayList<>();
    }
    
    public void destroy() {
        if (process != null && process.isAlive()) {
            process.destroy();
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }
    
    /**
     * Helper class to consume the output of the process
     */
    private static class StreamGobbler extends Thread {
        private final InputStream inputStream;
        private final String type;
        private final List<String> output = new ArrayList<>();
        
        public StreamGobbler(InputStream inputStream, String type) {
            this.inputStream = inputStream;
            this.type = type;
            this.setDaemon(true);
        }
        
        @Override
        public void run() {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.add(line);
                    logger.debug("[{}] {}", type, line);
                }
            } catch (IOException e) {
                logger.error("Error reading process output", e);
            }
        }
        
        public List<String> getOutput() {
            return output;
        }
    }
}
