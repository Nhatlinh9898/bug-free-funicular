package ra.demoecomser_jwt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VisionAIConfig {
    
    @Value("${visionai.model.path}")
    private String modelPath;

    @Value("${visionai.max.image.size}")
    private int maxImageSize;

    @Value("${visionai.processing.timeout}")
    private int processingTimeout;

    @Value("${visionai.memory.limit}")
    private int memoryLimit;

    @Bean
    public VisionAIProperties visionAIProperties() {
        return new VisionAIProperties(modelPath, maxImageSize, processingTimeout, memoryLimit);
    }
}

class VisionAIProperties {
    private final String modelPath;
    private final int maxImageSize;
    private final int processingTimeout;
    private final int memoryLimit;

    public VisionAIProperties(String modelPath, int maxImageSize, int processingTimeout, int memoryLimit) {
        this.modelPath = modelPath;
        this.maxImageSize = maxImageSize;
        this.processingTimeout = processingTimeout;
        this.memoryLimit = memoryLimit;
    }

    // Getters
    public String getModelPath() { return modelPath; }
    public int getMaxImageSize() { return maxImageSize; }
    public int getProcessingTimeout() { return processingTimeout; }
    public int getMemoryLimit() { return memoryLimit; }
}
