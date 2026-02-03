package com.embc.aiblockchain.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Utility class to initialize and manage the entire system including blockchain node, database, and application
 */
@Component
public class SystemInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(SystemInitializer.class);
    private final Environment env;
    private final ExecutorService executorService = Executors.newFixedThreadPool(3);
    private final List<Process> runningProcesses = new ArrayList<>();

    @Autowired
    public SystemInitializer(Environment env) {
        this.env = env;
    }

    @Override
    public void run(String... args) {
        String activeProfile = Arrays.stream(env.getActiveProfiles())
                .findFirst()
                .orElse("default");

        logger.info("Starting system initialization for profile: {}", activeProfile);

        // Add shutdown hook to properly close all resources
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));

        try {
            // Start blockchain node (Ganache) for dev/test environments
            if (Arrays.asList("dev", "test").contains(activeProfile)) {
                startBlockchainNode();
                // Wait for blockchain node to initialize
                Thread.sleep(3000);
            }


            // Start database if needed (for production, we assume it's already running)
            if ("prod".equals(activeProfile)) {
                startDatabase();
                // Wait for database to initialize
                Thread.sleep(5000);
            }


            logger.info("System initialization completed successfully");
        } catch (Exception e) {
            logger.error("Error during system initialization", e);
            shutdown();
            System.exit(1);
        }
    }

    /**
     * Start a local blockchain node (Ganache) for development/testing
     */
    private void startBlockchainNode() {
        executorService.submit(() -> {
            try {
                logger.info("Starting local blockchain node (Ganache)...");
                
                // Check if Ganache is installed globally
                ProcessBuilder processBuilder = new ProcessBuilder();
                processBuilder.command(
                    "npx", "ganache", 
                    "--port", "8545",
                    "--networkId", "5777",
                    "--gasLimit", "6721975",
                    "--accounts", "10",
                    "--defaultBalanceEther", "1000",
                    "--deterministic"
                );
                
                processBuilder.directory(new File(System.getProperty("user.dir")));
                processBuilder.redirectErrorStream(true);
                
                Process process = processBuilder.start();
                runningProcesses.add(process);
                
                // Read the output
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        logger.info("[Ganache] {}", line);
                    }
                }
                
                int exitCode = process.waitFor();
                if (exitCode != 0) {
                    logger.error("Ganache process exited with code: {}", exitCode);
                }
            } catch (IOException | InterruptedException e) {
                logger.error("Error starting Ganache", e);
                Thread.currentThread().interrupt();
            }
        });
    }

    /**
     * Start database server (for production)
     */
    private void startDatabase() {
        String dbType = env.getProperty("spring.datasource.driver-class-name", "");
        
        if (dbType.contains("mysql")) {
            executorService.submit(() -> {
                try {
                    logger.info("Starting MySQL database...");
                    // This is just a placeholder - in production, MySQL should be running as a service
                    logger.info("Please ensure MySQL server is running with the following configuration:");
                    logger.info("URL: {}", env.getProperty("spring.datasource.url"));
                    logger.info("Username: {}", env.getProperty("spring.datasource.username"));
                } catch (Exception e) {
                    logger.error("Error preparing database", e);
                }
            });
        }
    }

    /**
     * Shutdown all running processes and release resources
     */
    public void shutdown() {
        logger.info("Shutting down system...");
        
        // Shutdown all running processes
        for (Process process : runningProcesses) {
            if (process.isAlive()) {
                process.destroy();
                try {
                    if (!process.waitFor(5, TimeUnit.SECONDS)) {
                        process.destroyForcibly();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    process.destroyForcibly();
                }
            }
        }
        
        // Shutdown executor service
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            executorService.shutdownNow();
        }
        
        logger.info("System shutdown completed");
    }

    /**
     * Check if all required services are running
     * @return true if all services are running, false otherwise
     */
    public boolean isSystemReady() {
        // Implement health checks for all required services
        boolean isBlockchainNodeReady = checkService("http://localhost:8545");
        boolean isDatabaseReady = checkDatabaseConnection();
        
        return isBlockchainNodeReady && isDatabaseReady;
    }
    
    private boolean checkService(String url) {
        // Implement actual health check for the service
        return true; // Placeholder
    }
    
    private boolean checkDatabaseConnection() {
        // Implement actual database connection check
        return true; // Placeholder
    }
}
