package ra.demoecomser_jwt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ra.demoecomser_jwt.service.VideoAIService;
import java.util.Map;

@RestController
@RequestMapping("/api/video")
public class VideoAIController {
    
    @Autowired
    private VideoAIService videoAIService;

    @PostMapping("/analyze")
    public Map<String, Object> analyzeVideo(@RequestParam("video") MultipartFile video) {
        return videoAIService.analyzeVideo(video);
    }

    @PostMapping("/segment")
    public Map<String, Object> segmentVideo(@RequestParam("video") MultipartFile video) {
        return videoAIService.segmentVideo(video);
    }

    @PostMapping("/classify")
    public Map<String, Object> classifyVideo(@RequestParam("video") MultipartFile video) {
        return videoAIService.classifyVideo(video);
    }

    @PostMapping("/generate")
    public Map<String, Object> generateVideo(@RequestParam("prompt") String prompt,
                                           @RequestParam(value = "style", required = false) String style,
                                           @RequestParam(value = "duration", required = false) Integer duration) {
        return videoAIService.generateVideo(prompt, style, duration);
    }

    @PostMapping("/edit")
    public Map<String, Object> editVideo(@RequestParam("video") MultipartFile video,
                                       @RequestParam("editType") String editType,
                                       @RequestParam(value = "parameters", required = false) String parameters) {
        return videoAIService.editVideo(video, editType, parameters);
    }

    @PostMapping("/summarize")
    public Map<String, Object> summarizeVideo(@RequestParam("video") MultipartFile video) {
        return videoAIService.summarizeVideo(video);
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "Video AI Service is running";
    }
}
