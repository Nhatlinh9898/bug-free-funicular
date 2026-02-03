package com.ecommerce.utils;

import com.ecommerce.model.AIModel;
import com.ecommerce.repository.AIModelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class AIModelManager {
    
    @Autowired
    private AIModelRepository aiModelRepository;
    
    public AIModel createModel(String name, String type, String version, String metadata) {
        AIModel model = new AIModel();
        model.setName(name);
        model.setType(type);
        model.setVersion(version);
        model.setMetadata(metadata);
        model.setStatus("ACTIVE");
        return aiModelRepository.save(model);
    }
    
    public List<AIModel> getModelsByType(String type) {
        return aiModelRepository.findByType(type);
    }
    
    public AIModel getModelById(Long id) {
        return aiModelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Model not found"));
    }
    
    public void updateModelStatus(Long id, String status) {
        AIModel model = getModelById(id);
        model.setStatus(status);
        aiModelRepository.save(model);
    }
    
    public void updateModelMetadata(Long id, String metadata) {
        AIModel model = getModelById(id);
        model.setMetadata(metadata);
        aiModelRepository.save(model);
    }
    
    public void deleteModel(Long id) {
        AIModel model = getModelById(id);
        model.setStatus("INACTIVE");
        aiModelRepository.save(model);
    }
    
    public List<AIModel> getActiveModels() {
        return aiModelRepository.findByStatus("ACTIVE");
    }
    
    public List<AIModel> searchModels(String name) {
        return aiModelRepository.findByNameContainingIgnoreCase(name);
    }
    
    public Map<String, Integer> getModelStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", aiModelRepository.count());
        stats.put("active", aiModelRepository.findByStatus("ACTIVE").size());
        stats.put("inactive", aiModelRepository.findByStatus("INACTIVE").size());
        return stats;
    }
}
