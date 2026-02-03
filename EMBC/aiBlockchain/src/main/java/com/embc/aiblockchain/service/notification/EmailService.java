package com.embc.aiblockchain.service.notification;

import com.embc.aiblockchain.dto.notification.EmailMessage;
import org.springframework.scheduling.annotation.Async;

public interface EmailService {
    
    void sendSimpleMessage(String to, String subject, String text);
    
    void sendHtmlMessage(String to, String subject, String htmlContent);
    
    void sendMessageWithAttachment(
        String to, 
        String subject, 
        String text, 
        String attachmentFileName,
        byte[] attachment
    );
    
    void sendTemplatedEmail(
        String to,
        String templateKey,
        Object templateData
    );
    
    void sendPayslipEmail(
        String to,
        String employeeName,
        String period,
        byte[] payslipPdf
    );
    
    @Async
    void sendEmail(EmailMessage emailMessage);
    
    void queueEmail(EmailMessage emailMessage);
    
    @Async
    void processEmailQueue();
    
    @Async
    void retryFailedEmails(int maxRetryCount);
    
    void sendBatchEmails(Iterable<EmailMessage> emailMessages);
}
