package ra.demoecomser_jwt.gemma;

import lombok.Data;
import java.io.Serializable;

@Data
public class GemmaModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private String modelPath;
    private String modelType;
    private int maxSequenceLength;
    private int batchSize;
    private float temperature;
    private float topP;
    private int topK;
    private boolean useGPU;

    public GemmaModel(String modelPath, String modelType) {
        this.modelPath = modelPath;
        this.modelType = modelType;
        this.maxSequenceLength = 2048;
        this.batchSize = 1;
        this.temperature = 0.7f;
        this.topP = 0.9f;
        this.topK = 50;
        this.useGPU = true;
    }

    public void loadModel() {
        // Implementation for loading the model
        // This would typically use the actual Gemma SDK
    }

    public void unloadModel() {
        // Implementation for unloading the model
    }

    public void setDevice(String device) {
        // Set device (CPU/GPU)
        this.useGPU = "gpu".equalsIgnoreCase(device);
    }

    public void setParameters(int maxSequenceLength, float temperature, float topP, int topK) {
        this.maxSequenceLength = maxSequenceLength;
        this.temperature = temperature;
        this.topP = topP;
        this.topK = topK;
    }
}
