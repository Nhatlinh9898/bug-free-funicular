package com.embc.blockchain.storage;

import com.embc.blockchain.core.Blockchain;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
public class StorageManager {
    private BlockStorage blockStorage;
    
    @Value("${blockchain.storage.type:file}")
    private String storageType;
    
    @Value("${blockchain.storage.path:./blockchain-data}")
    private String storagePath;
    
    public void initialize(Blockchain blockchain) {
        switch (storageType.toLowerCase()) {
            case "file":
                blockStorage = new FileBlockStorage(storagePath);
                break;
            case "database":
                // Database storage will be autowired
                break;
            default:
                throw new IllegalArgumentException("Unsupported storage type: " + storageType);
        }
        blockStorage.initialize(blockchain);
    }
    
    public void shutdown() {
        if (blockStorage != null) {
            blockStorage.shutdown();
        }
    }
}
