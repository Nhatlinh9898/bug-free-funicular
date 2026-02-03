package com.embc.aiblockchain.dto.notification;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class EmailMessage {
    private Long id;
    private String from;
    private List<String> to = new ArrayList<>();
    private List<String> cc = new ArrayList<>();
    private List<String> bcc = new ArrayList<>();
    private String subject;
    private String text;
    private String htmlContent;
    private List<EmailAttachment> attachments = new ArrayList<>();
    private String templateKey;
    private Object templateData;
    private int retryCount = 0;
    private String errorMessage;
    
    public void addTo(String email) {
        if (email != null && !email.trim().isEmpty()) {
            this.to.add(email.trim());
        }
    }
    
    public void addCc(String email) {
        if (email != null && !email.trim().isEmpty()) {
            this.cc.add(email.trim());
        }
    }
    
    public void addBcc(String email) {
        if (email != null && !email.trim().isEmpty()) {
            this.bcc.add(email.trim());
        }
    }
    
    public void addAttachment(EmailAttachment attachment) {
        if (attachment != null) {
            this.attachments.add(attachment);
        }
    }
    
    @Data
    public static class EmailAttachment {
        private String filename;
        private String contentType;
        private byte[] content;
        
        public EmailAttachment(String filename, String contentType, byte[] content) {
            this.filename = filename;
            this.contentType = contentType;
            this.content = content != null ? content : new byte[0];
        }
    }
}
