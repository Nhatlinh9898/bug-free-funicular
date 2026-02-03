package com.ecommerce.service;

import com.ecommerce.dto.PasswordResetRequest;
import com.ecommerce.exception.PasswordResetException;
import com.ecommerce.model.PasswordResetToken;
import com.ecommerce.model.User;
import com.ecommerce.repository.PasswordResetTokenRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.JwtConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class PasswordResetService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordResetTokenRepository tokenRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private JwtConfig jwtConfig;
    
    @Value("${password.reset.token.expiry.hours:24}")
    private int tokenExpiryHours;
    
    @Transactional
    public void requestPasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new PasswordResetException("User not found with email: " + email));
        
        // Delete any existing tokens for this user
        tokenRepository.findByUserId(user.getId())
                .ifPresent(token -> tokenRepository.deleteByToken(token.getToken()));
        
        // Create new token
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setToken(token);
        resetToken.setExpiryDate(OffsetDateTime.now().plus(tokenExpiryHours, ChronoUnit.HOURS));
        resetToken.setCreatedAt(OffsetDateTime.now());
        
        tokenRepository.save(resetToken);
        
        // Send email with reset link
        String resetLink = "http://your-domain.com/reset-password?token=" + token;
        emailService.sendPasswordResetEmail(user.getEmail(), token);
    }
    
    @Transactional
    public void resetPassword(PasswordResetRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new PasswordResetException("Passwords do not match");
        }
        
        PasswordResetToken token = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new PasswordResetException("Invalid reset token"));
        
        if (token.isExpired()) {
            tokenRepository.deleteByToken(token.getToken());
            throw new PasswordResetException("Reset token has expired");
        }
        
        if (token.isUsed()) {
            throw new PasswordResetException("Reset token has already been used");
        }
        
        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        // Mark token as used
        token.setUsed(true);
        tokenRepository.save(token);
        
        // Send confirmation email
        emailService.sendPasswordResetConfirmation(user.getEmail());
    }
    
    @Transactional
    public void changePassword(PasswordResetRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new PasswordResetException("User not found"));
        
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new PasswordResetException("Invalid old password");
        }
        
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new PasswordResetException("New passwords do not match");
        }
        
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        
        // Send confirmation email
        emailService.sendPasswordChangedNotification(user.getEmail());
    }
    
    @Scheduled(fixedRate = 3600000) // Run every hour
    public void cleanupExpiredTokens() {
        tokenRepository.deleteByExpiryDateLessThan(OffsetDateTime.now());
    }
}
