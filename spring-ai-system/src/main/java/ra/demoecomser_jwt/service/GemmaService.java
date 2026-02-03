package ra.demoecomser_jwt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.demoecomser_jwt.config.GemmaProperties;
import ra.demoecomser_jwt.model.AIRequest;
import ai.gemma.GemmaClient;
import ai.gemma.GemmaModel;

@Service
public class GemmaService {
    
    @Autowired
    private GemmaProperties gemmaProperties;
    
    private GemmaClient gemmaClient;
    private GemmaModel model;

    public GemmaService() {
        // Initialize Gemma client and model
        gemmaClient = new GemmaClient();
        model = gemmaClient.loadModel(gemmaProperties.getModelPath());
    }

    public Object processRequest(AIRequest request) {
        try {
            // Validate request size
            if (request.getParameters().size() * 4 > gemmaProperties.getMaxRequestSize()) {
                throw new IllegalArgumentException("Request size exceeds maximum allowed size");
            }

            // Process request with timeout
            return gemmaClient.process(model, request.getParameters(), gemmaProperties.getProcessingTimeout());
        } catch (Exception e) {
            throw new RuntimeException("Failed to process AI request", e);
        }
    }

    public void updateModel(String modelPath) {
        try {
            model = gemmaClient.loadModel(modelPath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update AI model", e);
        }
    }

    public GemmaModel getModel() {
        return model;
    }
}
