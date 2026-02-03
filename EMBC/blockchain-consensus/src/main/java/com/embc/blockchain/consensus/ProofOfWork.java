package com.embc.blockchain.consensus;

import com.embc.blockchain.core.Block;
import com.embc.blockchain.core.Blockchain;

public class ProofOfWork implements ConsensusAlgorithm {
    private static final int INITIAL_DIFFICULTY = 4;
    private static final int ADJUSTMENT_INTERVAL = 10;
    private static final int TARGET_TIME = 30000; // 30 seconds in milliseconds

    @Override
    public void validateBlock(Block block, Blockchain blockchain) {
        if (block.getPreviousHash() == null || block.getPreviousHash().isEmpty()) {
            throw new IllegalArgumentException("Block must have a previous hash");
        }

        if (block.getNonce() < 0) {
            throw new IllegalArgumentException("Nonce must be non-negative");
        }

        String hash = block.calculateHash();
        int difficulty = getDifficulty(blockchain);
        String target = new String(new char[difficulty]).replace('\0', '0');

        if (!hash.startsWith(target)) {
            throw new IllegalArgumentException("Block hash does not meet difficulty requirement");
        }

        if (blockchain.getLatestBlock().getHash() != null && 
            !blockchain.getLatestBlock().getHash().equals(block.getPreviousHash())) {
            throw new IllegalArgumentException("Block previous hash does not match latest block hash");
        }
    }

    @Override
    public void addBlock(Block block, Blockchain blockchain) {
        validateBlock(block, blockchain);
        blockchain.addBlock(block);
    }

    @Override
    public boolean verifyChain(Blockchain blockchain) {
        for (int i = 1; i < blockchain.getSize(); i++) {
            Block current = blockchain.getChain().get(i);
            Block previous = blockchain.getChain().get(i - 1);

            if (!current.getPreviousHash().equals(previous.getHash())) {
                return false;
            }

            String target = new String(new char[getDifficulty(blockchain)]).replace('\0', '0');
            if (!current.getHash().startsWith(target)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Block getGenesisBlock(Blockchain blockchain) {
        Block genesisBlock = new Block("0", "Genesis Block");
        genesisBlock.setNonce(0);
        genesisBlock.setHash(genesisBlock.calculateHash());
        return genesisBlock;
    }

    @Override
    public int getDifficulty(Blockchain blockchain) {
        if (blockchain.getSize() < ADJUSTMENT_INTERVAL) {
            return INITIAL_DIFFICULTY;
        }

        Block latestBlock = blockchain.getLatestBlock();
        Block adjustmentBlock = blockchain.getChain().get(blockchain.getSize() - ADJUSTMENT_INTERVAL);

        long timeExpected = TARGET_TIME * ADJUSTMENT_INTERVAL;
        long timeTaken = latestBlock.getTimestamp() - adjustmentBlock.getTimestamp();
        
        if (timeTaken < timeExpected / 2) {
            return latestBlock.getDifficulty() + 1;
        } else if (timeTaken > timeExpected * 2) {
            return Math.max(1, latestBlock.getDifficulty() - 1);
        }
        return latestBlock.getDifficulty();
    }
}
