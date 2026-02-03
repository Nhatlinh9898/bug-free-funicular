package com.embc.blockchain.consensus;

import com.embc.blockchain.core.Block;
import com.embc.blockchain.core.Blockchain;

public class ConsensusManager {
    private ConsensusAlgorithm consensusAlgorithm;

    public ConsensusManager(ConsensusAlgorithm consensusAlgorithm) {
        this.consensusAlgorithm = consensusAlgorithm;
    }

    public void validateBlock(Block block, Blockchain blockchain) {
        consensusAlgorithm.validateBlock(block, blockchain);
    }

    public void addBlock(Block block, Blockchain blockchain) {
        consensusAlgorithm.addBlock(block, blockchain);
    }

    public boolean verifyChain(Blockchain blockchain) {
        return consensusAlgorithm.verifyChain(blockchain);
    }

    public Block getGenesisBlock(Blockchain blockchain) {
        return consensusAlgorithm.getGenesisBlock(blockchain);
    }

    public int getDifficulty(Blockchain blockchain) {
        return consensusAlgorithm.getDifficulty(blockchain);
    }

    public void setConsensusAlgorithm(ConsensusAlgorithm consensusAlgorithm) {
        this.consensusAlgorithm = consensusAlgorithm;
    }
}
