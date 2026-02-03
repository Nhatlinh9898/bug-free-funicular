package com.embc.aiblockchain.config;

import com.embc.aiblockchain.contract.AIModelMarketplace;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.tx.gas.DefaultGasProvider;

@Configuration
public class ContractConfig {

    @Value("${contract.address}")
    private String contractAddress;

    @Value("${contract.owner-address}")
    private String ownerPrivateKey;

    @Bean
    public AIModelMarketplace aiModelMarketplace(Web3j web3j) {
        Credentials credentials = Credentials.create(ownerPrivateKey);
        return AIModelMarketplace.load(
            contractAddress,
            web3j,
            credentials,
            new DefaultGasProvider()
        );
    }
}
