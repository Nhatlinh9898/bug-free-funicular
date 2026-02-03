package ra.demoecomser_jwt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ra.demoecomser_jwt.service.SpeechAIService;
import java.util.Map;

@RestController
@RequestMapping("/api/speech")
public class SpeechAIController {
    
    @Autowired
    private SpeechAIService speechAIService;

    @PostMapping("/transcribe")
    public Map<String, Object> transcribeAudio(@RequestParam("audio") MultipartFile audio) {
        return speechAIService.transcribeAudio(audio);
    }

    @PostMapping("/translate")
    public Map<String, Object> translateSpeech(@RequestParam("audio") MultipartFile audio,
                                             @RequestParam("sourceLang") String sourceLang,
                                             @RequestParam("targetLang") String targetLang) {
        return speechAIService.translateSpeech(audio, sourceLang, targetLang);
    }

    @PostMapping("/synthesize")
    public Map<String, Object> synthesizeSpeech(@RequestParam("text") String text,
                                              @RequestParam(value = "voice", required = false) String voice) {
        return speechAIService.synthesizeSpeech(text, voice);
    }

    @PostMapping("/analyze")
    public Map<String, Object> analyzeSpeech(@RequestParam("audio") MultipartFile audio) {
        return speechAIService.analyzeSpeech(audio);
    }

    @PostMapping("/generate")
    public Map<String, Object> generateSpeech(@RequestParam("prompt") String prompt,
                                            @RequestParam(value = "style", required = false) String style) {
        return speechAIService.generateSpeech(prompt, style);
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "Speech AI Service is running";
    }
}
