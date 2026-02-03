package com.embc.blockchain.network.controller;

import com.embc.blockchain.network.service.NotificationTemplateService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/v1/notification/templates")
public class NotificationTemplateController {
    
    private final NotificationTemplateService templateService;
    
    public NotificationTemplateController(NotificationTemplateService templateService) {
        this.templateService = templateService;
    }
    
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> getAllTemplates() {
        return ResponseEntity.ok(templateService.getAvailableTemplates());
    }
    
    @GetMapping("/{templateName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> getTemplate(@PathVariable String templateName) {
        String template = templateService.getTemplate(templateName);
        if (template == null || template.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(template);
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> createTemplate(
            @RequestBody Map<String, String> templateData) {
        
        String templateName = templateData.get("name");
        String templateContent = templateData.get("content");
        
        if (templateName == null || templateContent == null) {
            return ResponseEntity.badRequest().build();
        }
        
        if (!templateService.validateTemplate(templateContent)) {
            return ResponseEntity.badRequest().body(null);
        }
        
        templateService.setTemplate(templateName, templateContent);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("/{templateName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateTemplate(
            @PathVariable String templateName,
            @RequestBody String templateContent) {
        
        if (!templateService.validateTemplate(templateContent)) {
            return ResponseEntity.badRequest().body(null);
        }
        
        templateService.setTemplate(templateName, templateContent);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{templateName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTemplate(@PathVariable String templateName) {
        templateService.setTemplate(templateName, "");
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/process")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> processTemplate(
            @RequestParam String templateName,
            @RequestBody Map<String, Object> context) {
        
        String processed = templateService.processTemplate(templateName, context);
        if (processed == null || processed.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(processed);
    }
    
    @PostMapping("/validate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Boolean> validateTemplate(@RequestBody String templateContent) {
        return ResponseEntity.ok(templateService.validateTemplate(templateContent));
    }
    
    @PostMapping("/preview")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> previewTemplate(
            @RequestParam String templateName,
            @RequestBody Map<String, Object> context) {
        
        String preview = templateService.processTemplate(templateName, context);
        if (preview == null || preview.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(preview);
    }
    
    @GetMapping("/types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> getTemplateTypes() {
        return ResponseEntity.ok(Map.of(
            "email", "Email templates",
            "slack", "Slack message templates",
            "webhook", "Webhook payload templates",
            "custom", "Custom templates"
        ));
    }
    
    @GetMapping("/placeholders")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> getTemplatePlaceholders() {
        return ResponseEntity.ok(Map.of(
            "${type}", "Alert type",
            "${description}", "Alert description",
            "${ipAddress}", "IP address",
            "${username}", "Username",
            "${role}", "User role",
            "${timestamp}", "Timestamp"
        ));
    }
    
    @PostMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> exportTemplates() {
        templateService.exportTemplates();
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> importTemplates(@RequestBody Map<String, String> templates) {
        templateService.importTemplates(templates);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/clear")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> clearTemplates() {
        templateService.clearTemplates();
        return ResponseEntity.noContent().build();
    }
}
