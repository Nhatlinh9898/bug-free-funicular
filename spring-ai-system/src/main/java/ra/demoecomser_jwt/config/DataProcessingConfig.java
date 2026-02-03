package ra.demoecomser_jwt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataProcessingConfig {
    
    @Value("${dataprocessing.model.path}")
    private String modelPath;

    @Value("${dataprocessing.max.data.size}")
    private int maxDataSize;

    @Value("${dataprocessing.processing.timeout}")
    private int processingTimeout;

    @Value("${dataprocessing.memory.limit}")
    private int memoryLimit;

    @Value("${dataprocessing.supported.types}")
    private String supportedTypes;

    @Bean
    public DataProcessingProperties dataProcessingProperties() {
        return new DataProcessingProperties(modelPath, maxDataSize, processingTimeout, 
            memoryLimit, supportedTypes);
    }
}

class DataProcessingProperties {
    private final String modelPath;
    private final int maxDataSize;
    private final int processingTimeout;
    private final int memoryLimit;
    private final String supportedTypes;

    public DataProcessingProperties(String modelPath, int maxDataSize, int processingTimeout, 
                                   int memoryLimit, String supportedTypes) {
        this.modelPath = modelPath;
        this.maxDataSize = maxDataSize;
        this.processingTimeout = processingTimeout;
        this.memoryLimit = memoryLimit;
        this.supportedTypes = supportedTypes;
    }

    // Getters
    public String getModelPath() { return modelPath; }
    public int getMaxDataSize() { return maxDataSize; }
    public int getProcessingTimeout() { return processingTimeout; }
    public int getMemoryLimit() { return memoryLimit; }
    public String getSupportedTypes() { return supportedTypes; }
}
