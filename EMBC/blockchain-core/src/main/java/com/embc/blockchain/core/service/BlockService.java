package com.embc.blockchain.core.service;

import com.embc.blockchain.core.dto.BlockDTO;
import com.embc.blockchain.core.model.Block;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BlockService {
    
    private final BlockchainService blockchainService;
    private final MonitoringService monitoringService;

    public BlockDTO createBlock(BlockDTO blockDTO) {
        long startTime = System.currentTimeMillis();
        BlockDTO result = blockchainService.addBlock(blockDTO);
        monitoringService.recordBlockTime(System.currentTimeMillis() - startTime);
        return result;
    }

    public BlockDTO getBlock(String hash) {
        return blockchainService.getBlockByHash(hash);
    }

    public List<BlockDTO> getBlocksByHeightRange(int startHeight, int endHeight) {
        return blockchainService.getAllBlocks()
                .stream()
                .filter(block -> block.getHeight() >= startHeight && block.getHeight() <= endHeight)
                .collect(Collectors.toList());
    }

    public List<BlockDTO> getBlocksByTimeRange(long startTime, long endTime) {
        return blockchainService.getAllBlocks()
                .stream()
                .filter(block -> block.getTimestamp() >= startTime && block.getTimestamp() <= endTime)
                .collect(Collectors.toList());
    }

    public List<BlockDTO> getBlocksByMiner(String minerAddress) {
        return blockchainService.getAllBlocks()
                .stream()
                .filter(block -> block.getMinerAddress().equals(minerAddress))
                .collect(Collectors.toList());
    }

    public boolean validateBlock(String hash) {
        return blockchainService.validateBlock(hash);
    }

    public long getBlockchainHeight() {
        return blockchainService.getBlockchainHeight();
    }

    public BlockDTO getLatestBlock() {
        List<BlockDTO> blocks = blockchainService.getAllBlocks();
        return blocks.isEmpty() ? null : blocks.get(blocks.size() - 1);
    }

    public List<BlockDTO> getBlocksByDifficulty(int minDifficulty) {
        return blockchainService.getAllBlocks()
                .stream()
                .filter(block -> block.getDifficulty() >= minDifficulty)
                .collect(Collectors.toList());
    }

    public List<BlockDTO> getBlocksByStatus(String status) {
        return blockchainService.getAllBlocks()
                .stream()
                .filter(block -> block.getStatus().equals(status))
                .collect(Collectors.toList());
    }
}
