package com.ecommerce.controller;

import com.ecommerce.service.SecurityService;
import com.ecommerce.utils.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/security")
public class SecurityController {
    
    @Autowired
    private SecurityService securityService;
    
    @Autowired
    private JWTUtil jwtUtil;

    @PostMapping("/authenticate")
    public ResponseEntity<?> authenticate(@RequestParam String username, 
                                       @RequestParam String password) {
        return ResponseEntity.ok(securityService.authenticate(username, password));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(securityService.refreshToken(token));
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestParam String currentPassword,
                                         @RequestParam String newPassword) {
        return ResponseEntity.ok(securityService.changePassword(currentPassword, newPassword));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestParam String email) {
        return ResponseEntity.ok(securityService.resetPassword(email));
    }

    @PostMapping("/verify-token")
    public ResponseEntity<?> verifyToken(@RequestHeader("Authorization") String token) {
        return ResponseEntity.ok(jwtUtil.validateToken(token));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String token) {
        securityService.logout(token);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/2fa/enable")
    public ResponseEntity<?> enable2FA(@RequestParam String secret) {
        return ResponseEntity.ok(securityService.enable2FA(secret));
    }

    @PostMapping("/2fa/verify")
    public ResponseEntity<?> verify2FA(@RequestParam String code) {
        return ResponseEntity.ok(securityService.verify2FA(code));
    }

    @PostMapping("/2fa/disable")
    public ResponseEntity<?> disable2FA() {
        securityService.disable2FA();
        return ResponseEntity.ok().build();
    }
}
