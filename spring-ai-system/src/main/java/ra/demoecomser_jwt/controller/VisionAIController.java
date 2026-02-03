package ra.demoecomser_jwt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ra.demoecomser_jwt.service.VisionAIService;
import java.util.Map;

@RestController
@RequestMapping("/api/vision")
public class VisionAIController {
    
    @Autowired
    private VisionAIService visionAIService;

    @PostMapping("/image/detect")
    public Map<String, Object> detectObjects(@RequestParam("image") MultipartFile image) {
        return visionAIService.detectObjects(image);
    }

    @PostMapping("/image/segment")
    public Map<String, Object> segmentImage(@RequestParam("image") MultipartFile image) {
        return visionAIService.segmentImage(image);
    }

    @PostMapping("/image/classify")
    public Map<String, Object> classifyImage(@RequestParam("image") MultipartFile image) {
        return visionAIService.classifyImage(image);
    }

    @PostMapping("/image/generate")
    public Map<String, Object> generateImage(@RequestParam("prompt") String prompt,
                                           @RequestParam(value = "style", required = false) String style) {
        return visionAIService.generateImage(prompt, style);
    }

    @PostMapping("/video/analyze")
    public Map<String, Object> analyzeVideo(@RequestParam("video") MultipartFile video) {
        return visionAIService.analyzeVideo(video);
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "Vision AI Service is running";
    }
}
