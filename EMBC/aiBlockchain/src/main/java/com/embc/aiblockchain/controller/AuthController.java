package com.embc.aiblockchain.controller;

import com.embc.aiblockchain.dto.ApiResponse;
import com.embc.aiblockchain.dto.JwtAuthenticationResponse;
import com.embc.aiblockchain.dto.LoginRequest;
import com.embc.aiblockchain.dto.SignUpRequest;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.security.CurrentUser;
import com.embc.aiblockchain.security.UserPrincipal;
import com.embc.aiblockchain.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.validation.Valid;
import java.net.URI;

/**
 * Controller for handling authentication requests.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Authenticates a user and returns a JWT token.
     *
     * @param loginRequest Login credentials
     * @return JWT token and user details
     */
    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        JwtAuthenticationResponse response = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(response);
    }

    /**
     * Registers a new user.
     *
     * @param signUpRequest User registration details
     * @return The created user
     */
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignUpRequest signUpRequest) {
        User user = authService.registerUser(signUpRequest);
        
        URI location = ServletUriComponentsBuilder
            .fromCurrentContextPath().path("/api/users/{username}")
            .buildAndExpand(user.getUsername()).toUri();

        return ResponseEntity.created(location)
            .body(new ApiResponse(true, "User registered successfully"));
    }

    /**
     * Refreshes the JWT token.
     *
     * @param currentUser The current authenticated user
     * @return New JWT token
     */
    @GetMapping("/refresh")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> refreshToken(@CurrentUser UserPrincipal currentUser) {
        JwtAuthenticationResponse response = authService.refreshToken(currentUser);
        return ResponseEntity.ok(response);
    }

    /**
     * Verifies the user's email.
     *
     * @param token Email verification token
     * @return Success message
     */
    @GetMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam String token) {
        boolean verified = authService.verifyEmail(token);
        if (verified) {
            return ResponseEntity.ok(new ApiResponse(true, "Email verified successfully"));
        } else {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Invalid or expired token"));
        }
    }

    /**
     * Initiates the password reset process.
     *
     * @param email User's email
     * @return Success message
     */
    @PostMapping("/password/reset")
    public ResponseEntity<?> resetPassword(@RequestParam String email) {
        authService.initiatePasswordReset(email);
        return ResponseEntity.ok(new ApiResponse(true, "Password reset email sent"));
    }

    /**
     * Completes the password reset process.
     *
     * @param token Password reset token
     * @param newPassword New password
     * @return Success message
     */
    @PostMapping("/password/confirm")
    public ResponseEntity<?> confirmPasswordReset(
            @RequestParam String token,
            @RequestParam String newPassword) {
        
        boolean success = authService.completePasswordReset(token, newPassword);
        if (success) {
            return ResponseEntity.ok(new ApiResponse(true, "Password reset successful"));
        } else {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Invalid or expired token"));
        }
    }
}
