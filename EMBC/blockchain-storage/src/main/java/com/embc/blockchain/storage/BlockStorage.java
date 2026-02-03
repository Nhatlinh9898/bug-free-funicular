package com.embc.blockchain.storage;

import com.embc.blockchain.core.Block;
import com.embc.blockchain.core.Blockchain;

public interface BlockStorage {
    void saveBlock(Block block);
    Block getBlockByHash(String hash);
    List<Block> getBlocksByHeightRange(int startHeight, int endHeight);
    int getHeight();
    void clear();
    void initialize(Blockchain blockchain);
    void shutdown();
}
