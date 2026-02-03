package ra.demoecomser_jwt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {
    
    @Value("${ai.model.path}")
    private String modelPath;

    @Value("${ai.max.request.size}")
    private int maxRequestSize;

    @Value("${ai.processing.timeout}")
    private int processingTimeout;

    @Value("${ai.memory.limit}")
    private int memoryLimit;

    @Value("${ai.batch.size}")
    private int batchSize;

    @Bean
    public AIProperties aiProperties() {
        return new AIProperties(modelPath, maxRequestSize, processingTimeout, 
            memoryLimit, batchSize);
    }
}

class AIProperties {
    private final String modelPath;
    private final int maxRequestSize;
    private final int processingTimeout;
    private final int memoryLimit;
    private final int batchSize;

    public AIProperties(String modelPath, int maxRequestSize, int processingTimeout, 
                        int memoryLimit, int batchSize) {
        this.modelPath = modelPath;
        this.maxRequestSize = maxRequestSize;
        this.processingTimeout = processingTimeout;
        this.memoryLimit = memoryLimit;
        this.batchSize = batchSize;
    }

    // Getters
    public String getModelPath() { return modelPath; }
    public int getMaxRequestSize() { return maxRequestSize; }
    public int getProcessingTimeout() { return processingTimeout; }
    public int getMemoryLimit() { return memoryLimit; }
    public int getBatchSize() { return batchSize; }
}
