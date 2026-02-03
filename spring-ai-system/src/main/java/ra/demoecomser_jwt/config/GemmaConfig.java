package ra.demoecomser_jwt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GemmaConfig {
    
    @Value("${gemma.model.path}")
    private String modelPath;

    @Value("${gemma.max.request.size}")
    private int maxRequestSize;

    @Value("${gemma.processing.timeout}")
    private int processingTimeout;

    @Bean
    public GemmaProperties gemmaProperties() {
        return new GemmaProperties(modelPath, maxRequestSize, processingTimeout);
    }
}

class GemmaProperties {
    private final String modelPath;
    private final int maxRequestSize;
    private final int processingTimeout;

    public GemmaProperties(String modelPath, int maxRequestSize, int processingTimeout) {
        this.modelPath = modelPath;
        this.maxRequestSize = maxRequestSize;
        this.processingTimeout = processingTimeout;
    }

    // Getters
    public String getModelPath() { return modelPath; }
    public int getMaxRequestSize() { return maxRequestSize; }
    public int getProcessingTimeout() { return processingTimeout; }
}
