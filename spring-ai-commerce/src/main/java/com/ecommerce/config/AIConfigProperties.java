package com.ecommerce.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ai")
public class AIConfigProperties {
    private Market market;
    private Insurance insurance;
    private Contract contract;
    private Consumer consumer;
    private Business business;

    @Data
    public static class Market {
        private String modelPath;
        private int maxRequestSize;
        private int processingTimeout;
        private double confidenceThreshold;
        private String dataProvider;
    }

    @Data
    public static class Insurance {
        private String modelPath;
        private int maxRequestSize;
        private int processingTimeout;
        private double riskThreshold;
        private String dataProvider;
    }

    @Data
    public static class Contract {
        private String modelPath;
        private int maxRequestSize;
        private int processingTimeout;
        private double confidenceThreshold;
        private String blockchainProvider;
    }

    @Data
    public static class Consumer {
        private String modelPath;
        private int maxRequestSize;
        private int processingTimeout;
        private double confidenceThreshold;
        private String dataProvider;
    }

    @Data
    public static class Business {
        private String modelPath;
        private int maxRequestSize;
        private int processingTimeout;
        private double riskThreshold;
        private String dataProvider;
    }
}
