package com.embc.blockchain.network.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationTemplateService {
    
    private final Map<String, String> templates = new ConcurrentHashMap<>();
    private final TemplateEngine templateEngine;
    
    @Autowired
    public NotificationTemplateService(ResourceLoader resourceLoader) {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");
        
        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
        
        // Initialize default templates
        initializeTemplates();
    }
    
    private void initializeTemplates() {
        // Email templates
        templates.put("email.alert", """
            <div style="font-family: Arial, sans-serif;">
                <h2>Blockchain Network Alert</h2>
                <p><strong>Type:</strong> ${type}</p>
                <p><strong>Description:</strong> ${description}</p>
                <p><strong>IP Address:</strong> ${ipAddress}</p>
                <p><strong>Username:</strong> ${username}</p>
                <p><strong>Role:</strong> ${role}</p>
                <p><strong>Timestamp:</strong> ${timestamp}</p>
                <hr>
                <p style="color: #666;">This is an automated notification. Please do not reply.</p>
            </div>
        """);
        
        templates.put("email.warning", """
            <div style="font-family: Arial, sans-serif;">
                <h2>Blockchain Network Warning</h2>
                <p><strong>Warning Type:</strong> ${type}</p>
                <p><strong>Details:</strong> ${details}</p>
                <p><strong>Severity:</strong> ${severity}</p>
                <p><strong>Timestamp:</strong> ${timestamp}</p>
                <hr>
                <p style="color: #666;">Please review the warning details and take appropriate action.</p>
            </div>
        """);
        
        // Slack templates
        templates.put("slack.alert", """
            {
                "blocks": [
                    {
                        "type": "section",
                        "text": {
                            "type": "mrkdwn",
                            "text": "*Blockchain Network Alert*"
                        }
                    },
                    {
                        "type": "section",
                        "fields": [
                            {
                                "type": "mrkdwn",
                                "text": "*Type:*\n${type}"
                            },
                            {
                                "type": "mrkdwn",
                                "text": "*Description:*\n${description}"
                            },
                            {
                                "type": "mrkdwn",
                                "text": "*IP Address:*\n${ipAddress}"
                            },
                            {
                                "type": "mrkdwn",
                                "text": "*Username:*\n${username}"
                            },
                            {
                                "type": "mrkdwn",
                                "text": "*Role:*\n${role}"
                            },
                            {
                                "type": "mrkdwn",
                                "text": "*Timestamp:*\n${timestamp}"
                            }
                        ]
                    }
                ]
            }
        """);
        
        // Webhook templates
        templates.put("webhook.alert", """
            {
                "event": "blockchain.alert",
                "data": {
                    "type": "${type}",
                    "description": "${description}",
                    "ipAddress": "${ipAddress}",
                    "username": "${username}",
                    "role": "${role}",
                    "timestamp": "${timestamp}"
                }
            }
        """);
    }
    
    public String getTemplate(String templateName) {
        return templates.getOrDefault(templateName, "");
    }
    
    public void setTemplate(String templateName, String templateContent) {
        templates.put(templateName, templateContent);
    }
    
    public String processTemplate(String templateName, Map<String, Object> context) {
        if (!templates.containsKey(templateName)) {
            return "Template not found: " + templateName;
        }
        
        Context ctx = new Context();
        ctx.setVariables(context);
        
        return templateEngine.process(templateName, ctx);
    }
    
    public Map<String, String> getAvailableTemplates() {
        return new HashMap<>(templates);
    }
    
    public void loadTemplateFromResource(String templateName, String resourceName) {
        try {
            Resource resource = resourceLoader.getResource("classpath:" + resourceName);
            String content = new String(resource.getInputStream().readAllBytes());
            templates.put(templateName, content);
        } catch (Exception e) {
            System.err.println("Error loading template: " + e.getMessage());
        }
    }
    
    public boolean validateTemplate(String templateContent) {
        try {
            // Basic validation - check for required placeholders
            if (templateContent.contains("${type}") &&
                templateContent.contains("${description}") &&
                templateContent.contains("${ipAddress}")) {
                return true;
            }
        } catch (Exception e) {
            System.err.println("Template validation error: " + e.getMessage());
        }
        return false;
    }
    
    public void clearTemplates() {
        templates.clear();
        initializeTemplates(); // Reload default templates
    }
    
    public void exportTemplates() {
        // TODO: Implement template export
        // This would typically write templates to a file or export them as JSON
    }
    
    public void importTemplates(Map<String, String> templates) {
        // TODO: Implement template import
        // This would typically validate and import templates from a file or JSON
    }
}
