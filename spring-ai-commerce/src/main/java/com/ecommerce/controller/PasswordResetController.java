package com.ecommerce.controller;

import com.ecommerce.dto.PasswordResetRequest;
import com.ecommerce.service.PasswordResetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {
    
    @Autowired
    private PasswordResetService passwordResetService;
    
    @PostMapping("/password-reset/request")
    public ResponseEntity<?> requestPasswordReset(@RequestParam String email) {
        passwordResetService.requestPasswordReset(email);
        return ResponseEntity.ok("Password reset instructions have been sent to your email");
    }
    
    @PostMapping("/password-reset/verify")
    public ResponseEntity<?> verifyResetToken(@RequestParam String token) {
        try {
            passwordResetService.resetPassword(new PasswordResetRequest(), token);
            return ResponseEntity.ok("Password reset successful");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/password-reset/change")
    public ResponseEntity<?> changePassword(@RequestBody PasswordResetRequest request, 
                                          @RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        // TODO: Validate JWT token and get username
        String username = "user"; // Replace with actual username from token
        
        passwordResetService.changePassword(request, username);
        return ResponseEntity.ok("Password changed successfully");
    }
    
    @GetMapping("/password-reset/validate/{token}")
    public ResponseEntity<?> validateResetToken(@PathVariable String token) {
        try {
            passwordResetService.resetPassword(new PasswordResetRequest(), token);
            return ResponseEntity.ok("Valid reset token");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @ExceptionHandler(PasswordResetException.class)
    public ResponseEntity<?> handlePasswordResetException(PasswordResetException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
