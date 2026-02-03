package ra.demoecomser_jwt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ra.demoecomser_jwt.model.AIRequest;
import ra.demoecomser_jwt.service.GemmaService;

@RestController
@RequestMapping("/api/ai/gemma")
public class GemmaController {
    
    @Autowired
    private GemmaService gemmaService;

    @PostMapping("/process")
    public Object processAIRequest(@RequestBody AIRequest request) {
        return gemmaService.processRequest(request);
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "Gemma AI Service is running";
    }
}
