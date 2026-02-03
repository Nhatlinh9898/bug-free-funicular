package com.embc.blockchain.core.service;

import com.embc.blockchain.core.Blockchain;
import com.embc.blockchain.core.dto.BlockDTO;
import com.embc.blockchain.core.dto.TransactionDTO;
import com.embc.blockchain.core.model.Block;
import com.embc.blockchain.core.model.Transaction;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BlockchainService {
    
    private final Blockchain blockchain;
    private final MonitoringService monitoringService;

    public BlockDTO addBlock(BlockDTO blockDTO) {
        long startTime = System.currentTimeMillis();
        Block block = convertToBlock(blockDTO);
        blockchain.addBlock(block);
        monitoringService.recordBlockTime(System.currentTimeMillis() - startTime);
        return convertToDTO(block);
    }

    public TransactionDTO addTransaction(TransactionDTO transactionDTO) {
        long startTime = System.currentTimeMillis();
        Transaction transaction = convertToTransaction(transactionDTO);
        blockchain.addTransaction(transaction);
        monitoringService.recordTransactionTime(System.currentTimeMillis() - startTime);
        return convertToDTO(transaction);
    }

    public List<BlockDTO> getAllBlocks() {
        return blockchain.getChain()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public BlockDTO getBlockByHash(String hash) {
        Block block = blockchain.getBlockByHash(hash);
        return block != null ? convertToDTO(block) : null;
    }

    public List<TransactionDTO> getAllTransactions() {
        return blockchain.getAllTransactions()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public TransactionDTO getTransactionById(String id) {
        Transaction transaction = blockchain.getTransaction(id);
        return transaction != null ? convertToDTO(transaction) : null;
    }

    public boolean validateBlock(String hash) {
        Block block = blockchain.getBlockByHash(hash);
        return block != null && blockchain.validateBlock(block);
    }

    public boolean validateTransaction(String id) {
        Transaction transaction = blockchain.getTransaction(id);
        return transaction != null && blockchain.validateTransaction(transaction);
    }

    public long getBlockchainHeight() {
        return blockchain.getHeight();
    }

    private Block convertToBlock(BlockDTO blockDTO) {
        Block block = new Block(blockDTO.getPreviousHash(), blockDTO.getData());
        block.setNonce(blockDTO.getNonce());
        block.setTimestamp(blockDTO.getTimestamp());
        block.setHeight(blockDTO.getHeight());
        block.setDifficulty(blockDTO.getDifficulty());
        block.setMinerAddress(blockDTO.getMinerAddress());
        block.setNetworkId(blockDTO.getNetworkId());
        block.setConsensusAlgorithm(blockDTO.getConsensusAlgorithm());
        block.setVersion(blockDTO.getVersion());
        return block;
    }

    private BlockDTO convertToDTO(Block block) {
        BlockDTO dto = new BlockDTO();
        dto.setHash(block.getHash());
        dto.setPreviousHash(block.getPreviousHash());
        dto.setData(block.getData());
        dto.setTimestamp(block.getTimestamp());
        dto.setNonce(block.getNonce());
        dto.setHeight(block.getHeight());
        dto.setDifficulty(block.getDifficulty());
        dto.setMinerAddress(block.getMinerAddress());
        dto.setNetworkId(block.getNetworkId());
        dto.setConsensusAlgorithm(block.getConsensusAlgorithm());
        dto.setVersion(block.getVersion());
        return dto;
    }

    private Transaction convertToTransaction(TransactionDTO transactionDTO) {
        Transaction transaction = new Transaction(
            transactionDTO.getFromAddress(),
            transactionDTO.getToAddress(),
            transactionDTO.getAmount()
        );
        transaction.setId(transactionDTO.getId());
        transaction.setAssetType(transactionDTO.getAssetType());
        transaction.setSignature(transactionDTO.getSignature());
        transaction.setBlockHash(transactionDTO.getBlockHash());
        transaction.setBlockHeight(transactionDTO.getBlockHeight());
        transaction.setMetadata(transactionDTO.getMetadata());
        transaction.setTags(transactionDTO.getTags());
        transaction.setNetworkId(transactionDTO.getNetworkId());
        transaction.setTransactionType(transactionDTO.getTransactionType());
        transaction.setVersion(transactionDTO.getVersion());
        transaction.setFee(transactionDTO.getFee());
        transaction.setMemo(transactionDTO.getMemo());
        return transaction;
    }

    private TransactionDTO convertToDTO(Transaction transaction) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());
        dto.setFromAddress(transaction.getFromAddress());
        dto.setToAddress(transaction.getToAddress());
        dto.setAmount(transaction.getAmount());
        dto.setAssetType(transaction.getAssetType());
        dto.setSignature(transaction.getSignature());
        dto.setBlockHash(transaction.getBlockHash());
        dto.setBlockHeight(transaction.getBlockHeight());
        dto.setMetadata(transaction.getMetadata());
        dto.setTags(transaction.getTags());
        dto.setNetworkId(transaction.getNetworkId());
        dto.setTransactionType(transaction.getTransactionType());
        dto.setVersion(transaction.getVersion());
        dto.setFee(transaction.getFee());
        dto.setMemo(transaction.getMemo());
        return dto;
    }
}
