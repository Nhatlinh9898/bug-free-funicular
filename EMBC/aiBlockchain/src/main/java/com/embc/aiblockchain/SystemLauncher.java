package com.embc.aiblockchain;

import com.embc.aiblockchain.util.SystemCommandExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.File;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Main class to launch the entire system including blockchain node, database, and Spring Boot application
 */
@SpringBootApplication
public class SystemLauncher {
    private static final Logger logger = LoggerFactory.getLogger(SystemLauncher.class);
    private static final long STARTUP_TIMEOUT_MINUTES = 5;
    
    private static ConfigurableApplicationContext applicationContext;
    private static final List<Process> childProcesses = new ArrayList<>();
    
    public static void main(String[] args) {
        try {
            // Add shutdown hook to ensure proper cleanup
            Runtime.getRuntime().addShutdownHook(new Thread(SystemLauncher::shutdown));
            
            // Start the system
            startSystem(args);
            
            // Keep the main thread alive
            Thread.currentThread().join();
            
        } catch (Exception e) {
            logger.error("Error starting the system", e);
            System.exit(1);
        }
    }
    
    private static void startSystem(String[] args) throws Exception {
        logger.info("Starting AI Blockchain System...");
        
        // 1. Start blockchain node (Ganache) for development
        if (isDevelopmentEnvironment()) {
            startBlockchainNode();
            // Wait for blockchain node to initialize
            Thread.sleep(5000);
        }
        
        // 2. Start database if needed (for production)
        if (isProductionEnvironment()) {
            startDatabase();
            // Wait for database to initialize
            Thread.sleep(5000);
        }
        
        // 3. Start Spring Boot application
        startSpringApplication(args);
        
        logger.info("AI Blockchain System started successfully");
    }
    
    private static void startBlockchainNode() throws Exception {
        logger.info("Starting local blockchain node (Ganache)...");
        
        List<String> command = Arrays.asList(
            "npx", "ganache",
            "--port", "8545",
            "--networkId", "5777",
            "--gasLimit", "6721975",
            "--accounts", "10",
            "--defaultBalanceEther", "1000",
            "--deterministic"
        );
        
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        processBuilder.directory(new File(System.getProperty("user.dir")));
        processBuilder.redirectErrorStream(true);
        
        Process process = processBuilder.start();
        childProcesses.add(process);
        
        // Start a thread to read the output
        new Thread(() -> {
            try (java.util.Scanner scanner = new java.util.Scanner(process.getInputStream())) {
                while (scanner.hasNextLine()) {
                    logger.info("[Ganache] {}", scanner.nextLine());
                }
            }
        }).start();
        
        logger.info("Blockchain node started with PID: {}", process.pid());
    }
    
    private static void startDatabase() {
        logger.info("Checking database connection...");
        // In production, we assume the database is already running
        // You can add custom database startup logic here if needed
    }
    
    private static void startSpringApplication(String[] args) {
        logger.info("Starting Spring Boot application...");
        
        // Set default profile if not specified
        if (System.getProperty("spring.profiles.active") == null) {
            System.setProperty("spring.profiles.active", "dev");
        }
        
        // Start Spring Boot application
        applicationContext = SpringApplication.run(SystemLauncher.class, args);
    }
    
    private static boolean isDevelopmentEnvironment() {
        String profile = System.getProperty("spring.profiles.active", "dev");
        return "dev".equals(profile) || "test".equals(profile);
    }
    
    private static boolean isProductionEnvironment() {
        String profile = System.getProperty("spring.profiles.active", "");
        return "prod".equals(profile);
    }
    
    private static void shutdown() {
        logger.info("Shutting down AI Blockchain System...");
        
        // 1. Shutdown Spring Boot application
        if (applicationContext != null) {
            try {
                applicationContext.close();
                logger.info("Spring Boot application stopped");
            } catch (Exception e) {
                logger.error("Error stopping Spring Boot application", e);
            }
        }
        
        // 2. Shutdown child processes
        for (Process process : childProcesses) {
            if (process.isAlive()) {
                try {
                    logger.info("Stopping process with PID: {}", process.pid());
                    process.destroy();
                    if (!process.waitFor(5, TimeUnit.SECONDS)) {
                        process.destroyForcibly();
                    }
                } catch (Exception e) {
                    logger.error("Error stopping process", e);
                }
            }
        }
        
        logger.info("AI Blockchain System has been stopped");
    }
}
