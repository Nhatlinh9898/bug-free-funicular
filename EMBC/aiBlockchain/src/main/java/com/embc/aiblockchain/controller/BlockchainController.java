package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.dto.ApiResponse;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.security.CurrentUser;
import com.embc.aiblockchain.service.BlockchainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import java.math.BigInteger;

/**
 * REST controller for blockchain-related operations.
 */
@RestController
@RequestMapping("/api/blockchain")
public class BlockchainController {

    private final BlockchainService blockchainService;

    @Autowired
    public BlockchainController(BlockchainService blockchainService) {
        this.blockchainService = blockchainService;
    }

    /**
     * GET /api/blockchain/balance : Get the ETH balance of the current user's wallet
     */
    @GetMapping("/balance")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getBalance(@CurrentUser User user) throws Exception {
        String walletAddress = user.getWalletAddress();
        if (walletAddress == null || walletAddress.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("User does not have a wallet address"));
        }
        
        BigInteger balance = blockchainService.getBalance(walletAddress);
        return ResponseEntity.ok(ApiResponse.success("Balance retrieved successfully", balance));
    }

    /**
     * GET /api/blockchain/balance/{address} : Get the ETH balance of a specific address
     */
    @GetMapping("/balance/{address}")
    public ResponseEntity<?> getBalanceByAddress(@PathVariable String address) throws Exception {
        BigInteger balance = blockchainService.getBalance(address);
        return ResponseEntity.ok(ApiResponse.success("Balance retrieved successfully", balance));
    }

    /**
     * POST /api/blockchain/transfer : Transfer ETH to another address
     */
    @PostMapping("/transfer")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> transfer(
            @RequestParam String toAddress,
            @RequestParam BigInteger amountInWei,
            @CurrentUser User user) throws Exception {
        
        String fromAddress = user.getWalletAddress();
        if (fromAddress == null || fromAddress.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("User does not have a wallet address"));
        }
        
        TransactionReceipt receipt = blockchainService.transferFunds(
                fromAddress, toAddress, amountInWei);
        
        return ResponseEntity.ok(ApiResponse.success("Transfer completed successfully", receipt));
    }

    /**
     * GET /api/blockchain/gas-price : Get current gas price
     */
    @GetMapping("/gas-price")
    public ResponseEntity<?> getGasPrice() throws Exception {
        BigInteger gasPrice = blockchainService.getGasPrice();
        return ResponseEntity.ok(ApiResponse.success("Gas price retrieved successfully", gasPrice));
    }

    /**
     * GET /api/blockchain/transaction/{txHash} : Get transaction receipt by hash
     */
    @GetMapping("/transaction/{txHash}")
    public ResponseEntity<?> getTransactionReceipt(@PathVariable String txHash) throws Exception {
        TransactionReceipt receipt = blockchainService.getTransactionReceipt(txHash);
        if (receipt == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(ApiResponse.success("Transaction receipt retrieved successfully", receipt));
    }

    /**
     * GET /api/blockchain/block-number : Get current block number
     */
    @GetMapping("/block-number")
    public ResponseEntity<?> getBlockNumber() throws Exception {
        BigInteger blockNumber = blockchainService.getBlockNumber();
        return ResponseEntity.ok(ApiResponse.success("Block number retrieved successfully", blockNumber));
    }

    /**
     * GET /api/blockchain/contract-address : Get the deployed contract address
     */
    @GetMapping("/contract-address")
    public ResponseEntity<?> getContractAddress() {
        String address = blockchainService.getContractAddress();
        if (address == null || address.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.success("Contract is not deployed yet"));
        }
        return ResponseEntity.ok(ApiResponse.success("Contract address retrieved successfully", address));
    }
}
