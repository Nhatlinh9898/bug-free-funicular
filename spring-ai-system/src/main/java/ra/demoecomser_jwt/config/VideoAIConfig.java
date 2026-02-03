package ra.demoecomser_jwt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VideoAIConfig {
    
    @Value("${videoai.model.path}")
    private String modelPath;

    @Value("${videoai.max.video.duration}")
    private int maxVideoDuration;

    @Value("${videoai.processing.timeout}")
    private int processingTimeout;

    @Value("${videoai.memory.limit}")
    private int memoryLimit;

    @Value("${videoai.frame.rate}")
    private int frameRate;

    @Bean
    public VideoAIProperties videoAIProperties() {
        return new VideoAIProperties(modelPath, maxVideoDuration, processingTimeout, 
            memoryLimit, frameRate);
    }
}

class VideoAIProperties {
    private final String modelPath;
    private final int maxVideoDuration;
    private final int processingTimeout;
    private final int memoryLimit;
    private final int frameRate;

    public VideoAIProperties(String modelPath, int maxVideoDuration, int processingTimeout, 
                            int memoryLimit, int frameRate) {
        this.modelPath = modelPath;
        this.maxVideoDuration = maxVideoDuration;
        this.processingTimeout = processingTimeout;
        this.memoryLimit = memoryLimit;
        this.frameRate = frameRate;
    }

    // Getters
    public String getModelPath() { return modelPath; }
    public int getMaxVideoDuration() { return maxVideoDuration; }
    public int getProcessingTimeout() { return processingTimeout; }
    public int getMemoryLimit() { return memoryLimit; }
    public int getFrameRate() { return frameRate; }
}
