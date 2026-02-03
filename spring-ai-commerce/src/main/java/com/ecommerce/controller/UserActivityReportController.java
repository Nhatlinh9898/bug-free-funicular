package com.ecommerce.controller;

import com.ecommerce.report.UserActivityReportGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.OffsetDateTime;

@RestController
@RequestMapping("/api/reports/user-activities")
public class UserActivityReportController {
    
    @Autowired
    private UserActivityReportGenerator reportGenerator;
    
    @GetMapping("/daily")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<String> getDailyReport() {
        String report = reportGenerator.generateDailyReport();
        return ResponseEntity.ok(report);
    }
    
    @GetMapping("/weekly")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<String> getWeeklyReport() {
        String report = reportGenerator.generateWeeklyReport();
        return ResponseEntity.ok(report);
    }
    
    @GetMapping("/custom")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<String> getCustomReport(
            @RequestParam OffsetDateTime start,
            @RequestParam OffsetDateTime end) {
        String report = reportGenerator.generateCustomReport(start, end);
        return ResponseEntity.ok(report);
    }
    
    @GetMapping("/download/daily")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<byte[]> downloadDailyReport() {
        String report = reportGenerator.generateDailyReport();
        // Convert HTML to PDF using Flying Saucer or iText
        byte[] pdf = convertToPdf(report);
        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "attachment; filename=daily-report.pdf")
                .body(pdf);
    }
    
    @GetMapping("/download/weekly")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<byte[]> downloadWeeklyReport() {
        String report = reportGenerator.generateWeeklyReport();
        byte[] pdf = convertToPdf(report);
        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "attachment; filename=weekly-report.pdf")
                .body(pdf);
    }
    
    @GetMapping("/download/custom")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MONITOR')")
    public ResponseEntity<byte[]> downloadCustomReport(
            @RequestParam OffsetDateTime start,
            @RequestParam OffsetDateTime end) {
        String report = reportGenerator.generateCustomReport(start, end);
        byte[] pdf = convertToPdf(report);
        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "attachment; filename=custom-report.pdf")
                .body(pdf);
    }
    
    private byte[] convertToPdf(String html) {
        // TODO: Implement HTML to PDF conversion using Flying Saucer or iText
        return new byte[0]; // Placeholder
    }
}
