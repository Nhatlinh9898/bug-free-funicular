package com.embc.aiblockchain.service.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.email.sender.name:EMBC System}")
    private String senderName;

    /**
     * Send a simple email
     */
    @Async
    public void sendSimpleEmail(String to, String subject, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            
            helper.setFrom(fromEmail, senderName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false);
            
            mailSender.send(message);
            log.info("Email sent to: {}, Subject: {}", to, subject);
        } catch (MailException | UnsupportedEncodingException | MessagingException e) {
            log.error("Failed to send email to: {}, Error: {}", to, e.getMessage(), e);
            throw new EmailException("Failed to send email", e);
        }
    }

    /**
     * Send HTML email
     */
    @Async
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail, senderName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            log.info("HTML email sent to: {}, Subject: {}", to, subject);
        } catch (MailException | UnsupportedEncodingException | MessagingException e) {
            log.error("Failed to send HTML email to: {}, Error: {}", to, e.getMessage(), e);
            throw new EmailException("Failed to send HTML email", e);
        }
    }

    /**
     * Send email with attachments
     */
    @Async
    public void sendEmailWithAttachments(
            String to, String subject, String content,
            Map<String, byte[]> attachments) {
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail, senderName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false);
            
            // Add attachments
            if (attachments != null) {
                for (Map.Entry<String, byte[]> entry : attachments.entrySet()) {
                    helper.addAttachment(entry.getKey(), new ByteArrayResource(entry.getValue()));
                }
            }
            
            mailSender.send(message);
            log.info("Email with attachments sent to: {}, Subject: {}", to, subject);
        } catch (MailException | UnsupportedEncodingException | MessagingException e) {
            log.error("Failed to send email with attachments to: {}, Error: {}", to, e.getMessage(), e);
            throw new EmailException("Failed to send email with attachments", e);
        }
    }

    /**
     * Send email using a Thymeleaf template
     */
    @Async
    public void sendTemplateEmail(
            String to, String subject, String templateName,
            Map<String, Object> variables) {
        
        try {
            // Process the template with variables
            Context context = new Context();
            if (variables != null) {
                context.setVariables(variables);
            }
            
            String htmlContent = templateEngine.process(templateName, context);
            
            // Send the email
            sendHtmlEmail(to, subject, htmlContent);
            
        } catch (Exception e) {
            log.error("Failed to process email template: {}, Error: {}", templateName, e.getMessage(), e);
            throw new EmailException("Failed to process email template", e);
        }
    }

    /**
     * Send email with file attachments from file system
     */
    @Async
    public void sendEmailWithFileAttachments(
            String to, String subject, String content,
            Map<String, File> attachments) {
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail, senderName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false);
            
            // Add file attachments
            if (attachments != null) {
                for (Map.Entry<String, File> entry : attachments.entrySet()) {
                    helper.addAttachment(entry.getKey(), entry.getValue());
                }
            }
            
            mailSender.send(message);
            log.info("Email with file attachments sent to: {}, Subject: {}", to, subject);
        } catch (MailException | UnsupportedEncodingException | MessagingException e) {
            log.error("Failed to send email with file attachments to: {}, Error: {}", to, e.getMessage(), e);
            throw new EmailException("Failed to send email with file attachments", e);
        }
    }

    /**
     * Send email to multiple recipients
     */
    @Async
    public void sendEmailToMultipleRecipients(
            String[] to, String[] cc, String[] bcc,
            String subject, String content, boolean isHtml) {
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail, senderName);
            helper.setTo(to);
            
            if (cc != null && cc.length > 0) {
                helper.setCc(cc);
            }
            
            if (bcc != null && bcc.length > 0) {
                helper.setBcc(bcc);
            }
            
            helper.setSubject(subject);
            helper.setText(content, isHtml);
            
            mailSender.send(message);
            log.info("Email sent to multiple recipients, Subject: {}", subject);
        } catch (MailException | UnsupportedEncodingException | MessagingException e) {
            log.error("Failed to send email to multiple recipients, Error: {}", e.getMessage(), e);
            throw new EmailException("Failed to send email to multiple recipients", e);
        }
    }

    public static class EmailException extends RuntimeException {
        public EmailException(String message) {
            super(message);
        }

        public EmailException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
