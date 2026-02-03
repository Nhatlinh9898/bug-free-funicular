package com.embc.blockchain.storage;

import com.embc.blockchain.core.Block;
import com.embc.blockchain.core.Blockchain;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class FileBlockStorage implements BlockStorage {
    private final String storagePath;
    private final ObjectMapper objectMapper;
    private final Map<String, Block> blockMap;
    private final Map<Integer, String> heightMap;

    public FileBlockStorage(String storagePath) {
        this.storagePath = storagePath;
        this.objectMapper = new ObjectMapper();
        this.blockMap = new HashMap<>();
        this.heightMap = new HashMap<>();
        initializeDirectory();
    }

    @SneakyThrows
    private void initializeDirectory() {
        File dir = new File(storagePath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @Override
    public void saveBlock(Block block) {
        try {
            String filePath = storagePath + File.separator + block.getHash() + ".json";
            objectMapper.writeValue(new File(filePath), block);
            blockMap.put(block.getHash(), block);
            heightMap.put(block.getHeight(), block.getHash());
        } catch (IOException e) {
            throw new RuntimeException("Error saving block to storage", e);
        }
    }

    @Override
    public Block getBlockByHash(String hash) {
        if (blockMap.containsKey(hash)) {
            return blockMap.get(hash);
        }
        try {
            String filePath = storagePath + File.separator + hash + ".json";
            return objectMapper.readValue(new File(filePath), Block.class);
        } catch (IOException e) {
            throw new RuntimeException("Error reading block from storage", e);
        }
    }

    @Override
    public List<Block> getBlocksByHeightRange(int startHeight, int endHeight) {
        List<Block> blocks = new ArrayList<>();
        for (int i = startHeight; i <= endHeight; i++) {
            if (heightMap.containsKey(i)) {
                String hash = heightMap.get(i);
                blocks.add(getBlockByHash(hash));
            }
        }
        return blocks;
    }

    @Override
    public int getHeight() {
        return heightMap.size();
    }

    @Override
    public void clear() {
        try {
            Files.walk(Paths.get(storagePath))
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
            blockMap.clear();
            heightMap.clear();
        } catch (IOException e) {
            throw new RuntimeException("Error clearing storage", e);
        }
    }

    @Override
    public void initialize(Blockchain blockchain) {
        clear();
        blockchain.getChain().forEach(this::saveBlock);
    }

    @Override
    public void shutdown() {
        clear();
    }
}
