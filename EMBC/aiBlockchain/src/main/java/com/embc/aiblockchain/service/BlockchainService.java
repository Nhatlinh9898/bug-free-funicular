package com.embc.aiblockchain.service;

import java.math.BigInteger;

/**
 * Service interface for interacting with the blockchain.
 * This service handles all blockchain-related operations including deploying smart contracts,
 * making purchases, and checking model availability.
 */
public interface BlockchainService {
    
    /**
     * Deploy a new model contract to the blockchain
     * 
     * @param name The name of the model
     * @param modelHash The IPFS hash of the model file
     * @param metadataHash The IPFS hash of the model's metadata
     * @param price The price of the model in wei
     * @param ownerAddress The Ethereum address of the model owner
     * @return The deployed contract address
     * @throws Exception If deployment fails
     */
    String deployModelContract(
        String name,
        String modelHash,
        String metadataHash,
        BigInteger price,
        String ownerAddress
    ) throws Exception;
    
    /**
     * Purchase a model by interacting with its smart contract
     * 
     * @param contractAddress The address of the model's smart contract
     * @param buyerAddress The Ethereum address of the buyer
     * @param amount The amount being paid in wei
     * @return The transaction hash
     * @throws Exception If the purchase fails
     */
    String purchaseModel(
        String contractAddress,
        String buyerAddress,
        BigInteger amount
    ) throws Exception;
    
    /**
     * Check if a model is available for purchase
     * 
     * @param contractAddress The address of the model's smart contract
     * @return true if the model is available, false otherwise
     * @throws Exception If the check fails
     */
    boolean isModelAvailable(String contractAddress) throws Exception;
    
    /**
     * Get the owner of a model
     * 
     * @param contractAddress The address of the model's smart contract
     * @return The owner's Ethereum address
     * @throws Exception If the check fails
     */
    String getModelOwner(String contractAddress) throws Exception;
    
    /**
     * Get the price of a model
     * 
     * @param contractAddress The address of the model's smart contract
     * @return The price in wei
     * @throws Exception If the check fails
     */
    BigInteger getModelPrice(String contractAddress) throws Exception;
    
    /**
     * Transfer ownership of a model to a new owner
     * 
     * @param contractAddress The address of the model's smart contract
     * @param newOwnerAddress The new owner's Ethereum address
     * @return The transaction hash
     * @throws Exception If the transfer fails
     */
    String transferModelOwnership(
        String contractAddress,
        String newOwnerAddress
    ) throws Exception;
    
    /**
     * Update the price of a model
     * 
     * @param contractAddress The address of the model's smart contract
     * @param newPrice The new price in wei
     * @return The transaction hash
     * @throws Exception If the update fails
     */
    String updateModelPrice(
        String contractAddress,
        BigInteger newPrice
    ) throws Exception;
    
    /**
     * Withdraw funds from a model contract
     * 
     * @param contractAddress The address of the model's smart contract
     * @param recipientAddress The address to receive the funds
     * @return The transaction hash
     * @throws Exception If the withdrawal fails
     */
    String withdrawFunds(
        String contractAddress,
        String recipientAddress
    ) throws Exception;
    
    /**
     * Get the current network ID
     * 
     * @return The network ID (1 for mainnet, 3 for ropsten, etc.)
     * @throws Exception If the check fails
     */
    long getNetworkId() throws Exception;
    
    /**
     * Get the current gas price
     * 
     * @return The current gas price in wei
     * @throws Exception If the check fails
     */
    BigInteger getGasPrice() throws Exception;
    
    /**
     * Get the balance of an address
     * 
     * @param address The Ethereum address
     * @return The balance in wei
     * @throws Exception If the check fails
     */
    BigInteger getBalance(String address) throws Exception;
}
