package com.ecommerce.service;

import com.ecommerce.model.*;
import com.ecommerce.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class NotificationTemplateService {
    
    @Autowired
    private NotificationTemplateRepository templateRepository;
    
    @Autowired
    private TemplateEngine templateEngine;
    
    private Map<String, NotificationTemplate> activeTemplates = new HashMap<>();
    
    public NotificationTemplate createTemplate(NotificationTemplate template) {
        template.setEnabled(true);
        return templateRepository.save(template);
    }
    
    public String renderTemplate(NotificationTemplate template, Map<String, Object> variables) {
        try {
            Context context = new Context();
            context.setVariables(variables);
            
            switch (template.getType()) {
                case "EMAIL":
                    return renderEmailTemplate(template, context);
                case "SMS":
                    return renderSMSTemplate(template, context);
                case "SLACK":
                    return renderSlackTemplate(template, context);
                case "WEBHOOK":
                    return renderWebhookTemplate(template, context);
                case "PUSH":
                    return renderPushTemplate(template, context);
                case "IN_APP":
                    return renderInAppTemplate(template, context);
                default:
                    throw new IllegalArgumentException("Unsupported template type: " + template.getType());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error rendering template: " + e.getMessage());
        }
    }
    
    private String renderEmailTemplate(NotificationTemplate template, Context context) {
        String renderedBody = templateEngine.process(template.getBody(), context);
        return renderedBody;
    }
    
    private String renderSMSTemplate(NotificationTemplate template, Context context) {
        String renderedBody = templateEngine.process(template.getBody(), context);
        return renderedBody;
    }
    
    private String renderSlackTemplate(NotificationTemplate template, Context context) {
        String renderedBody = templateEngine.process(template.getBody(), context);
        String renderedAttachments = templateEngine.process(template.getSlackAttachments(), context);
        return "{" + 
            "\"text\":\"" + renderedBody + "\"," +
            "\"attachments\":\"" + renderedAttachments + "\"" +
            "}";
    }
    
    private String renderWebhookTemplate(NotificationTemplate template, Context context) {
        String renderedPayload = templateEngine.process(template.getWebhookPayload(), context);
        String renderedHeaders = templateEngine.process(template.getWebhookHeaders(), context);
        return "{" + 
            "\"url\":\"" + template.getWebhookUrl() + "\"," +
            "\"method\":\"" + template.getWebhookMethod() + "\"," +
            "\"payload\":\"" + renderedPayload + "\"," +
            "\"headers\":\"" + renderedHeaders + "\"" +
            "}";
    }
    
    private String renderPushTemplate(NotificationTemplate template, Context context) {
        String renderedTitle = templateEngine.process(template.getPushTitle(), context);
        String renderedData = templateEngine.process(template.getPushData(), context);
        return "{" + 
            "\"title\":\"" + renderedTitle + "\"," +
            "\"data\":\"" + renderedData + "\"" +
            "}";
    }
    
    private String renderInAppTemplate(NotificationTemplate template, Context context) {
        String renderedTitle = templateEngine.process(template.getInAppTitle(), context);
        String renderedData = templateEngine.process(template.getInAppData(), context);
        return "{" + 
            "\"title\":\"" + renderedTitle + "\"," +
            "\"data\":\"" + renderedData + "\"" +
            "}";
    }
    
    @Scheduled(fixedRate = 3600000) // Every hour
    public void cleanupTemplates() {
        List<NotificationTemplate> templates = templateRepository.findByCreatedAtBefore(
            OffsetDateTime.now().minusDays(30)
        );
        
        for (NotificationTemplate template : templates) {
            if (!template.isEnabled() && template.getUpdatedAt().isBefore(OffsetDateTime.now().minusDays(30))) {
                templateRepository.delete(template);
            }
        }
    }
    
    public List<NotificationTemplate> getTemplatesByCategory(String category) {
        return templateRepository.findByCategoryAndEnabledTrue(category);
    }
    
    public List<NotificationTemplate> getTemplatesBySeverity(String severity) {
        return templateRepository.findBySeverityAndEnabledTrue(severity);
    }
    
    public NotificationTemplate getTemplateByName(String name) {
        return templateRepository.findByNameAndEnabledTrue(name);
    }
}
