package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.model.AIModel;
import com.embc.aiblockchain.service.AIModelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigInteger;
import java.util.List;

@RestController
@RequestMapping("/api/ai-models")
public class AIModelController {

    private final AIModelService aiModelService;

    @Autowired
    public AIModelController(AIModelService aiModelService) {
        this.aiModelService = aiModelService;
    }

    @GetMapping
    public ResponseEntity<List<AIModel>> listAvailableModels() {
        return ResponseEntity.ok(aiModelService.listAvailableModels());
    }

    @GetMapping("/user/{ownerAddress}")
    public ResponseEntity<List<AIModel>> listUserModels(@PathVariable String ownerAddress) {
        return ResponseEntity.ok(aiModelService.listUserModels(ownerAddress));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AIModel> getModelById(@PathVariable Long id) {
        return ResponseEntity.ok(aiModelService.getModelById(id));
    }

    @PostMapping
    public ResponseEntity<AIModel> createModel(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam String modelHash,
            @RequestParam BigInteger price,
            @RequestParam String ownerAddress) {
                
        AIModel model = aiModelService.createModel(
            name,
            description,
            modelHash,
            price,
            ownerAddress
        );
        return ResponseEntity.ok(model);
    }

    @PostMapping("/{id}/purchase")
    public ResponseEntity<AIModel> purchaseModel(
            @PathVariable Long id,
            @RequestParam String buyerAddress,
            @RequestParam BigInteger amount) {
                
        try {
            AIModel model = aiModelService.purchaseModel(id, buyerAddress, amount);
            return ResponseEntity.ok(model);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
