package com.ecommerce.controller;

import com.ecommerce.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    @Autowired
    private AIService aiService;

    @PostMapping("/process-text")
    public String processText(@RequestBody String text) {
        return aiService.processText(text);
    }

    @PostMapping("/analyze-image")
    public String analyzeImage(@RequestParam("image") MultipartFile file) {
        return aiService.analyzeImage(file);
    }

    @PostMapping("/process-speech")
    public String processSpeech(@RequestParam("audio") MultipartFile file) {
        return aiService.processSpeech(file);
    }

    @PostMapping("/analyze-video")
    public String analyzeVideo(@RequestParam("video") MultipartFile file) {
        return aiService.analyzeVideo(file);
    }

    @GetMapping("/predict-demand")
    public String predictDemand(@RequestParam String productType) {
        return aiService.predictDemand(productType);
    }

    @PostMapping("/generate-recommendations")
    public String generateRecommendations(@RequestBody Map<String, Object> userPreferences) {
        return aiService.generateRecommendations(userPreferences);
    }
}
