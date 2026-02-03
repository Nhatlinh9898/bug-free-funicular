package ra.demoecomser_jwt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ra.demoecomser_jwt.service.AIService;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AIController {
    
    @Autowired
    private AIService aiService;

    @PostMapping("/text/process")
    public Map<String, Object> processText(@RequestParam("text") String text,
                                         @RequestParam(value = "task", required = false) String task) {
        return aiService.processText(text, task);
    }

    @PostMapping("/image/process")
    public Map<String, Object> processImage(@RequestParam("image") MultipartFile image,
                                          @RequestParam(value = "task", required = false) String task) {
        return aiService.processImage(image, task);
    }

    @PostMapping("/speech/process")
    public Map<String, Object> processSpeech(@RequestParam("audio") MultipartFile audio,
                                           @RequestParam(value = "task", required = false) String task) {
        return aiService.processSpeech(audio, task);
    }

    @PostMapping("/video/process")
    public Map<String, Object> processVideo(@RequestParam("video") MultipartFile video,
                                          @RequestParam(value = "task", required = false) String task) {
        return aiService.processVideo(video, task);
    }

    @PostMapping("/3d/generate")
    public Map<String, Object> generate3DModel(@RequestParam("prompt") String prompt,
                                             @RequestParam(value = "style", required = false) String style) {
        return aiService.generate3DModel(prompt, style);
    }

    @PostMapping("/data/analyze")
    public Map<String, Object> analyzeData(@RequestParam("data") String data,
                                         @RequestParam(value = "type", required = false) String type) {
        return aiService.analyzeData(data, type);
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "AI System is running";
    }
}
