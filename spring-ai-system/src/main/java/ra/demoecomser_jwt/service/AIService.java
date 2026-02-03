package ra.demoecomser_jwt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.demoecomser_jwt.service.GemmaService;
import ra.demoecomser_jwt.service.VisionAIService;
import ra.demoecomser_jwt.service.SpeechAIService;
import ra.demoecomser_jwt.service.VideoAIService;
import ra.demoecomser_jwt.service.Model3DService;
import ra.demoecomser_jwt.service.DataProcessingService;
import java.util.Map;

@Service
public class AIService {
    
    @Autowired
    private GemmaService gemmaService;
    
    @Autowired
    private VisionAIService visionAIService;
    
    @Autowired
    private SpeechAIService speechAIService;
    
    @Autowired
    private VideoAIService videoAIService;
    
    @Autowired
    private Model3DService model3DService;
    
    @Autowired
    private DataProcessingService dataProcessingService;

    public Map<String, Object> processText(String text, String task) {
        switch (task) {
            case "translate":
                return gemmaService.translateText(text);
            case "summarize":
                return gemmaService.summarizeText(text);
            case "analyze":
                return gemmaService.analyzeText(text);
            default:
                return gemmaService.generateResponse(text);
        }
    }

    public Map<String, Object> processImage(MultipartFile image, String task) {
        switch (task) {
            case "detect":
                return visionAIService.detectObjects(image);
            case "segment":
                return visionAIService.segmentImage(image);
            case "classify":
                return visionAIService.classifyImage(image);
            case "generate":
                return visionAIService.generateImage("", "realistic");
            default:
                return visionAIService.analyzeImage(image);
        }
    }

    public Map<String, Object> processSpeech(MultipartFile audio, String task) {
        switch (task) {
            case "transcribe":
                return speechAIService.transcribeAudio(audio);
            case "translate":
                return speechAIService.translateSpeech(audio, "en", "vi");
            case "synthesize":
                return speechAIService.synthesizeSpeech("", "en-US");
            default:
                return speechAIService.analyzeSpeech(audio);
        }
    }

    public Map<String, Object> processVideo(MultipartFile video, String task) {
        switch (task) {
            case "analyze":
                return videoAIService.analyzeVideo(video);
            case "segment":
                return videoAIService.segmentVideo(video);
            case "classify":
                return videoAIService.classifyVideo(video);
            case "generate":
                return videoAIService.generateVideo("", "professional", 60);
            default:
                return videoAIService.summarizeVideo(video);
        }
    }

    public Map<String, Object> generate3DModel(String prompt, String style) {
        return model3DService.generate3DModel(prompt, style);
    }

    public Map<String, Object> analyzeData(String data, String type) {
        return dataProcessingService.analyzeData(data, type);
    }
}
