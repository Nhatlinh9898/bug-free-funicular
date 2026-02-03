package com.embc.blockchain.storage;

import com.embc.blockchain.core.Block;
import com.embc.blockchain.core.Blockchain;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class DatabaseBlockStorage implements BlockStorage {
    private final JdbcTemplate jdbcTemplate;
    private final String tableName = "blocks";

    @Autowired
    public DatabaseBlockStorage(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
        initializeDatabase();
    }

    private void initializeDatabase() {
        String createTableSql = "CREATE TABLE IF NOT EXISTS " + tableName + " (
            hash VARCHAR(255) PRIMARY KEY,
            previous_hash VARCHAR(255),
            timestamp BIGINT,
            data TEXT,
            nonce INT,
            height INT
        )";
        jdbcTemplate.execute(createTableSql);
    }

    @Override
    public void saveBlock(Block block) {
        String sql = "INSERT INTO " + tableName + " (hash, previous_hash, timestamp, data, nonce, height) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
            block.getHash(),
            block.getPreviousHash(),
            block.getTimestamp(),
            block.getData(),
            block.getNonce(),
            block.getHeight()
        );
    }

    @Override
    public Block getBlockByHash(String hash) {
        String sql = "SELECT * FROM " + tableName + " WHERE hash = ?";
        return jdbcTemplate.query(sql, new Object[]{hash},
            (ResultSet rs, int rowNum) -> {
                Block block = new Block(rs.getString("previous_hash"), rs.getString("data"));
                block.setHash(rs.getString("hash"));
                block.setTimestamp(rs.getLong("timestamp"));
                block.setNonce(rs.getInt("nonce"));
                block.setHeight(rs.getInt("height"));
                return block;
            }).stream().findFirst().orElse(null);
    }

    @Override
    public List<Block> getBlocksByHeightRange(int startHeight, int endHeight) {
        String sql = "SELECT * FROM " + tableName + " WHERE height BETWEEN ? AND ? ORDER BY height";
        return jdbcTemplate.query(sql, new Object[]{startHeight, endHeight},
            (ResultSet rs, int rowNum) -> {
                Block block = new Block(rs.getString("previous_hash"), rs.getString("data"));
                block.setHash(rs.getString("hash"));
                block.setTimestamp(rs.getLong("timestamp"));
                block.setNonce(rs.getInt("nonce"));
                block.setHeight(rs.getInt("height"));
                return block;
            }).collect(Collectors.toList());
    }

    @Override
    public int getHeight() {
        String sql = "SELECT MAX(height) FROM " + tableName;
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    @Override
    public void clear() {
        String sql = "DELETE FROM " + tableName;
        jdbcTemplate.execute(sql);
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
