package com.ecommerce.verification.monitoring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.ecommerce.verification.monitoring.config.MonitoringVerificationProperties;

@SpringBootApplication
@EnableConfigurationProperties({MonitoringVerificationProperties.class})
public class VerificationApplication {
    public static void main(String[] args) {
        SpringApplication.run(VerificationApplication.class, args);
    }
}
