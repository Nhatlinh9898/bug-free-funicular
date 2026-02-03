package com.embc.blockchain.consensus;

import com.embc.blockchain.core.Block;
import com.embc.blockchain.core.Blockchain;

public interface ConsensusAlgorithm {
    void validateBlock(Block block, Blockchain blockchain);
    void addBlock(Block block, Blockchain blockchain);
    boolean verifyChain(Blockchain blockchain);
    Block getGenesisBlock(Blockchain blockchain);
    int getDifficulty(Blockchain blockchain);
}
