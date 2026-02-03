package com.embc.aiblockchain.config;

import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;
import org.web3j.protocol.websocket.WebSocketService;
import org.web3j.quorum.Quorum;

import java.net.ConnectException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.concurrent.TimeUnit;

/**
 * Configuration class for Web3j and blockchain related beans.
 */
@Slf4j
@Configuration
public class Web3jConfig {

    @Value("${web3j.client-address}")
    private String clientAddress;
    
    @Value("${web3j.http-timeout:30000}")
    private int httpTimeout;
    
    @Value("${blockchain.network-id:5}")
    private long networkId;
    
    /**
     * Creates a Web3j instance with HTTP connection.
     * 
     * @return Web3j instance
     */
    @Bean
    public Web3j web3j() {
        log.info("Initializing Web3j with client address: {}", clientAddress);
        
        // Configure OkHttp client with timeouts
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
            .connectTimeout(httpTimeout, TimeUnit.MILLISECONDS)
            .readTimeout(httpTimeout, TimeUnit.MILLISECONDS)
            .writeTimeout(httpTimeout, TimeUnit.MILLISECONDS)
            .retryOnConnectionFailure(true)
            .build();
        
        // Create HTTP service with the configured client
        HttpService httpService = new HttpService(clientAddress, okHttpClient, false);
        
        // Build and return Web3j instance
        return Web3j.build(httpService);
    }
    
    /**
     * Creates a WebSocket connection to the Ethereum node.
     * Useful for subscribing to events.
     * 
     * @return WebSocketService instance
     */
    @Bean
    public WebSocketService webSocketService() {
        try {
            String wsUrl = clientAddress.replace("http", "ws") + "/ws";
            WebSocketService webSocketService = new WebSocketService(wsUrl, true);
            webSocketService.connect();
            return webSocketService;
        } catch (ConnectException e) {
            log.error("Failed to connect to WebSocket endpoint: {}", e.getMessage());
            throw new RuntimeException("Failed to connect to WebSocket endpoint", e);
        }
    }
    
    /**
     * Creates a Quorum instance for enterprise/consortium blockchains.
     * 
     * @return Quorum instance
     */
    @Bean
    public Quorum quorum() {
        return Quorum.build(new HttpService(clientAddress));
    }
    
    /**
     * Gets the network ID.
     * 
     * @return Network ID
     */
    @Bean
    public Long networkId() {
        return networkId;
    }
}
