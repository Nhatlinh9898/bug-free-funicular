package com.embc.aiblockchain.service.impl;

import com.embc.aiblockchain.service.BlockchainService;
import com.embc.aiblockchain.contracts.generated.AIModelMarketplace;
import com.embc.aiblockchain.contracts.generated.ModelContract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.EthGetBalance;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.core.methods.response.TransactionReceiptStatus;
import org.web3j.protocol.exceptions.TransactionException;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.utils.Convert;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.math.BigInteger;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * Implementation of BlockchainService using Web3j for Ethereum blockchain interaction.
 * This service handles all blockchain operations including deploying smart contracts,
 * making purchases, and checking model availability.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class BlockchainServiceImpl implements BlockchainService {
    private static final BigInteger GAS_LIMIT = BigInteger.valueOf(4_700_000);
    private static final BigInteger GAS_PRICE = Convert.toWei("20", Convert.Unit.GWEI).toBigInteger();
    
    private final Web3j web3j;
    private ContractGasProvider contractGasProvider;
    private final Credentials credentials;
    
    @Value("${blockchain.contract.model-marketplace}")
    private String marketplaceContractAddress;
    
    @Value("${blockchain.network-id:5}")
    private long networkId;
    
    private AIModelMarketplace marketplaceContract;
    
    @PostConstruct
    public void init() {
        this.contractGasProvider = new DefaultGasProvider() {
            @Override
            public BigInteger getGasPrice() {
                try {
                    return web3j.ethGasPrice().send().getGasPrice();
                } catch (IOException e) {
                    log.error("Failed to get gas price, using default", e);
                    return GAS_PRICE;
                }
            }
            
            @Override
            public BigInteger getGasLimit() {
                return GAS_LIMIT;
            }
        };
        
        // Load marketplace contract
        this.marketplaceContract = AIModelMarketplace.load(
            marketplaceContractAddress,
            web3j,
            credentials,
            contractGasProvider
        );
    }
    
    @Override
    public String deployModelContract(
            String name,
            String modelHash,
            String metadataHash,
            BigInteger price,
            String ownerAddress) throws Exception {
        log.info("Deploying model contract for: {} with hash: {}", name, modelHash);
        
        // Deploy the model contract
        ModelContract modelContract = ModelContract.deploy(
            web3j,
            credentials,
            contractGasProvider,
            name,
            modelHash,
            metadataHash,
            price,
            ownerAddress
        ).send();
        
        String contractAddress = modelContract.getContractAddress();
        log.info("Model contract deployed at: {}", contractAddress);
        
        return contractAddress;
    }
    
    @Override
    public String purchaseModel(
            String contractAddress,
            String buyerAddress,
            BigInteger amount) throws Exception {
        log.info("Purchasing model at {} by {} with amount {}", 
            contractAddress, buyerAddress, amount);
            
        // Load the model contract
        ModelContract modelContract = loadModelContract(contractAddress);
        
        // Execute purchase
        TransactionReceipt receipt = modelContract.purchase(
            buyerAddress,
            amount
        ).send();
        
        log.info("Purchase completed. Tx hash: {}", receipt.getTransactionHash());
        return receipt.getTransactionHash();
    }
    
    @Override
    public boolean isModelAvailable(String contractAddress) throws Exception {
        ModelContract modelContract = loadModelContract(contractAddress);
        return modelContract.isAvailable().send();
    }
    
    @Override
    public String getModelOwner(String contractAddress) throws Exception {
        ModelContract modelContract = loadModelContract(contractAddress);
        return modelContract.owner().send();
    }
    
    @Override
    public BigInteger getModelPrice(String contractAddress) throws Exception {
        ModelContract modelContract = loadModelContract(contractAddress);
        return modelContract.price().send();
    }
    
    @Override
    public String transferModelOwnership(
            String contractAddress,
            String newOwnerAddress) throws Exception {
        ModelContract modelContract = loadModelContract(contractAddress);
        TransactionReceipt receipt = modelContract.transferOwnership(newOwnerAddress).send();
        return receipt.getTransactionHash();
    }
    
    @Override
    public String updateModelPrice(
            String contractAddress,
            BigInteger newPrice) throws Exception {
        ModelContract modelContract = loadModelContract(contractAddress);
        TransactionReceipt receipt = modelContract.setPrice(newPrice).send();
        return receipt.getTransactionHash();
    }
    
    @Override
    public String withdrawFunds(
            String contractAddress,
            String recipientAddress) throws Exception {
        ModelContract modelContract = loadModelContract(contractAddress);
        TransactionReceipt receipt = modelContract.withdraw(recipientAddress).send();
        return receipt.getTransactionHash();
    }
    
    @Override
    public long getNetworkId() throws Exception {
        return networkId;
    }
    
    @Override
    public BigInteger getGasPrice() throws Exception {
        return web3j.ethGasPrice().send().getGasPrice();
    }
    
    @Override
    public BigInteger getBalance(String address) throws Exception {
        EthGetBalance balance = web3j.ethGetBalance(
            address,
            DefaultBlockParameterName.LATEST
        ).send();
        
        return balance.getBalance();
    }
    
    @Async
    public Future<TransactionReceipt> getTransactionReceipt(String txHash) throws Exception {
        return new AsyncResult<>(
            web3j.ethGetTransactionReceipt(txHash)
                .send()
                .getTransactionReceipt()
                .orElseThrow(() -> new TransactionException("Transaction not found"))
        );
    }
    
    private ModelContract loadModelContract(String contractAddress) {
        return ModelContract.load(
            contractAddress,
            web3j,
            credentials,
            contractGasProvider
        );
    }
}
