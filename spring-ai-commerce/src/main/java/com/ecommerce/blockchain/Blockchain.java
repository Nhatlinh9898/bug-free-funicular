package com.ecommerce.blockchain;

import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
@Data
public class Blockchain {
    private List<Block> chain = new CopyOnWriteArrayList<>();
    private List<Transaction> pendingTransactions = new ArrayList<>();
    private int miningDifficulty = 4;
    private String miningRewardAddress;
    private BigDecimal miningRewardAmount = new BigDecimal("50.00");

    @Autowired
    private WalletService walletService;

    public Blockchain() {
        // Create genesis block
        Block genesisBlock = new Block(0, "0");
        genesisBlock.setHash(genesisBlock.calculateHash());
        chain.add(genesisBlock);
    }

    public void addTransaction(Transaction transaction) {
        if (transaction == null) return;
        
        if (transaction.isValid()) {
            pendingTransactions.add(transaction);
        } else {
            throw new RuntimeException("Transaction is invalid");
        }
    }

    public Block minePendingTransactions(String minerAddress) {
        if (minerAddress == null || minerAddress.isEmpty()) {
            throw new RuntimeException("Miner address is required");
        }

        Block newBlock = new Block(chain.size(), getLatestBlock().getHash());

        // Add mining reward
        Transaction rewardTx = new Transaction(
            "network",
            minerAddress,
            miningRewardAmount,
            "Mining Reward"
        );
        newBlock.addTransaction(rewardTx);

        // Add pending transactions
        for (Transaction transaction : pendingTransactions) {
            newBlock.addTransaction(transaction);
        }

        // Clear pending transactions
        pendingTransactions.clear();

        // Mine the block
        newBlock.mineBlock(miningDifficulty);
        chain.add(newBlock);

        return newBlock;
    }

    public Block getLatestBlock() {
        return chain.get(chain.size() - 1);
    }

    public boolean isChainValid() {
        Block currentBlock;
        Block previousBlock;
        
        for (int i = 1; i < chain.size(); i++) {
            currentBlock = chain.get(i);
            previousBlock = chain.get(i - 1);
            
            // Check hash integrity
            if (!currentBlock.getHash().equals(currentBlock.calculateHash())) {
                return false;
            }
            
            // Check previous hash
            if (!previousBlock.getHash().equals(currentBlock.getPreviousHash())) {
                return false;
            }
        }
        return true;
    }

    public BigDecimal calculateBalance(String address) {
        BigDecimal balance = BigDecimal.ZERO;
        
        for (Block block : chain) {
            for (Transaction transaction : block.getTransactions()) {
                if (transaction.getRecipient().equals(address)) {
                    balance = balance.add(transaction.getAmount());
                }
                if (transaction.getSender().equals(address)) {
                    balance = balance.subtract(transaction.getAmount());
                }
            }
        }
        return balance;
    }

    public List<Transaction> getTransactionsByAddress(String address) {
        List<Transaction> transactions = new ArrayList<>();
        
        for (Block block : chain) {
            for (Transaction transaction : block.getTransactions()) {
                if (transaction.getSender().equals(address) || transaction.getRecipient().equals(address)) {
                    transactions.add(transaction);
                }
            }
        }
        return transactions;
    }

    public List<Block> getBlocksByAddress(String address) {
        List<Block> blocks = new ArrayList<>();
        
        for (Block block : chain) {
            for (Transaction transaction : block.getTransactions()) {
                if (transaction.getSender().equals(address) || transaction.getRecipient().equals(address)) {
                    blocks.add(block);
                    break;
                }
            }
        }
        return blocks;
    }

    public boolean isTransactionValid(Transaction transaction) {
        if (transaction == null) return false;
        
        // Check if transaction already exists in chain
        for (Block block : chain) {
            if (block.getTransactions().contains(transaction)) {
                return false;
            }
        }
        
        // Check if sender has enough balance
        if (!transaction.getSender().equals("network")) {
            BigDecimal senderBalance = calculateBalance(transaction.getSender());
            if (senderBalance.compareTo(transaction.getAmount()) < 0) {
                return false;
            }
        }
        
        return transaction.isValid();
    }

    public void addPeer(String peerAddress) {
        // TODO: Implement peer-to-peer network functionality
    }

    public void syncChain() {
        // TODO: Implement chain synchronization with peers
    }
}
