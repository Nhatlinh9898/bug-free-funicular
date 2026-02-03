package ra.demoecomser_jwt.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Model3DConfig {
    
    @Value("${model3d.model.path}")
    private String modelPath;

    @Value("${model3d.max.polygons}")
    private int maxPolygons;

    @Value("${model3d.processing.timeout}")
    private int processingTimeout;

    @Value("${model3d.memory.limit}")
    private int memoryLimit;

    @Value("${model3d.supported.formats}")
    private String supportedFormats;

    @Bean
    public Model3DProperties model3DProperties() {
        return new Model3DProperties(modelPath, maxPolygons, processingTimeout, 
            memoryLimit, supportedFormats);
    }
}

class Model3DProperties {
    private final String modelPath;
    private final int maxPolygons;
    private final int processingTimeout;
    private final int memoryLimit;
    private final String supportedFormats;

    public Model3DProperties(String modelPath, int maxPolygons, int processingTimeout, 
                            int memoryLimit, String supportedFormats) {
        this.modelPath = modelPath;
        this.maxPolygons = maxPolygons;
        this.processingTimeout = processingTimeout;
        this.memoryLimit = memoryLimit;
        this.supportedFormats = supportedFormats;
    }

    // Getters
    public String getModelPath() { return modelPath; }
    public int getMaxPolygons() { return maxPolygons; }
    public int getProcessingTimeout() { return processingTimeout; }
    public int getMemoryLimit() { return memoryLimit; }
    public String getSupportedFormats() { return supportedFormats; }
}
