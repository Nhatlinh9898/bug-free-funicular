package com.ecommerce.controller;

import com.ecommerce.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.time.OffsetDateTime;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    
    @Autowired
    private ReportService reportService;
    
    @GetMapping("/daily")
    public ResponseEntity<byte[]> getDailyReport() throws IOException {
        byte[] report = reportService.generateDailyReport();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "daily-report.pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(report);
    }
    
    @GetMapping("/weekly")
    public ResponseEntity<byte[]> getWeeklyReport() throws IOException {
        byte[] report = reportService.generateWeeklyReport();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "weekly-report.pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(report);
    }
    
    @GetMapping("/custom")
    public ResponseEntity<byte[]> getCustomReport(
            @RequestParam OffsetDateTime startDate,
            @RequestParam OffsetDateTime endDate) throws IOException {
        byte[] report = reportService.generateCustomReport(startDate, endDate);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "custom-report.pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(report);
    }
    
    @PostMapping("/email/daily")
    public ResponseEntity<String> sendDailyReportEmail(@RequestParam String toEmail) {
        try {
            byte[] report = reportService.generateDailyReport();
            reportService.sendReportEmail(report, toEmail, "daily");
            return ResponseEntity.ok("Daily report sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send daily report: " + e.getMessage());
        }
    }
    
    @PostMapping("/email/weekly")
    public ResponseEntity<String> sendWeeklyReportEmail(@RequestParam String toEmail) {
        try {
            byte[] report = reportService.generateWeeklyReport();
            reportService.sendReportEmail(report, toEmail, "weekly");
            return ResponseEntity.ok("Weekly report sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send weekly report: " + e.getMessage());
        }
    }
    
    @PostMapping("/email/custom")
    public ResponseEntity<String> sendCustomReportEmail(
            @RequestParam String toEmail,
            @RequestParam OffsetDateTime startDate,
            @RequestParam OffsetDateTime endDate) {
        try {
            byte[] report = reportService.generateCustomReport(startDate, endDate);
            reportService.sendReportEmail(report, toEmail, "custom");
            return ResponseEntity.ok("Custom report sent successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to send custom report: " + e.getMessage());
        }
    }
}
