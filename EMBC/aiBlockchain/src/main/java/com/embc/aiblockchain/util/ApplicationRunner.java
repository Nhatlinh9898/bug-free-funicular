package com.embc.aiblockchain.util;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.embc.aiblockchain")
public class ApplicationRunner {
    
    public static void main(String[] args) {
        // Set default profile if not set
        if (System.getProperty("spring.profiles.active") == null) {
            System.setProperty("spring.profiles.active", "dev");
        }
        
        SpringApplication.run(ApplicationRunner.class, args);
    }
}
