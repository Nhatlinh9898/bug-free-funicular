package com.embc.blockchain.api;

import com.embc.blockchain.core.Block;
import com.embc.blockchain.core.Blockchain;
import com.embc.blockchain.monitoring.MonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blockchain")
@RequiredArgsConstructor
public class BlockController {
    
    private final Blockchain blockchain;
    private final MonitoringService monitoringService;

    @GetMapping("/blocks")
    public ResponseEntity<List<Block>> getAllBlocks() {
        List<Block> blocks = blockchain.getChain();
        monitoringService.recordBlockTime(System.currentTimeMillis());
        return ResponseEntity.ok(blocks);
    }

    @GetMapping("/block/{hash}")
    public ResponseEntity<Block> getBlockByHash(@PathVariable String hash) {
        Block block = blockchain.getBlockByHash(hash);
        if (block == null) {
            return ResponseEntity.notFound().build();
        }
        monitoringService.recordBlockTime(System.currentTimeMillis());
        return ResponseEntity.ok(block);
    }

    @PostMapping("/block")
    public ResponseEntity<Block> addBlock(@RequestBody Block block) {
        blockchain.addBlock(block);
        monitoringService.recordBlockTime(System.currentTimeMillis());
        return ResponseEntity.ok(block);
    }

    @GetMapping("/height")
    public ResponseEntity<Long> getBlockchainHeight() {
        long height = blockchain.getHeight();
        monitoringService.recordBlockHeight(height);
        return ResponseEntity.ok(height);
    }

    @GetMapping("/latest")
    public ResponseEntity<Block> getLatestBlock() {
        Block latest = blockchain.getLatestBlock();
        monitoringService.recordBlockTime(System.currentTimeMillis());
        return ResponseEntity.ok(latest);
    }
}
