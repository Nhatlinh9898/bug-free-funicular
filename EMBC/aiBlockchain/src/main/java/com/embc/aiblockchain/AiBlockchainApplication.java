package com.embc.aiblockchain;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients
@EnableScheduling
public class AiBlockchainApplication {
    public static void main(String[] args) {
        SpringApplication.run(AiBlockchainApplication.class, args);
    }
}
