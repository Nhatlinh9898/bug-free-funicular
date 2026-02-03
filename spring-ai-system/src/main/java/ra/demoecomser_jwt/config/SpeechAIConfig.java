package ra.demoecomser_jwt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpeechAIConfig {
    
    @Value("${speechai.model.path}")
    private String modelPath;

    @Value("${speechai.max.audio.duration}")
    private int maxAudioDuration;

    @Value("${speechai.processing.timeout}")
    private int processingTimeout;

    @Value("${speechai.memory.limit}")
    private int memoryLimit;

    @Value("${speechai.sample.rate}")
    private int sampleRate;

    @Bean
    public SpeechAIProperties speechAIProperties() {
        return new SpeechAIProperties(modelPath, maxAudioDuration, processingTimeout, 
            memoryLimit, sampleRate);
    }
}

class SpeechAIProperties {
    private final String modelPath;
    private final int maxAudioDuration;
    private final int processingTimeout;
    private final int memoryLimit;
    private final int sampleRate;

    public SpeechAIProperties(String modelPath, int maxAudioDuration, int processingTimeout, 
                            int memoryLimit, int sampleRate) {
        this.modelPath = modelPath;
        this.maxAudioDuration = maxAudioDuration;
        this.processingTimeout = processingTimeout;
        this.memoryLimit = memoryLimit;
        this.sampleRate = sampleRate;
    }

    // Getters
    public String getModelPath() { return modelPath; }
    public int getMaxAudioDuration() { return maxAudioDuration; }
    public int getProcessingTimeout() { return processingTimeout; }
    public int getMemoryLimit() { return memoryLimit; }
    public int getSampleRate() { return sampleRate; }
}
