package com.embc.aiblockchain.service;

import com.embc.aiblockchain.dto.JwtAuthenticationResponse;
import com.embc.aiblockchain.dto.LoginRequest;
import com.embc.aiblockchain.dto.SignUpRequest;
import com.embc.aiblockchain.exception.AppException;
import com.embc.aiblockchain.model.User;
import com.embc.aiblockchain.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for handling authentication related operations.
 */
@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtTokenProvider tokenProvider;

    /**
     * Authenticates a user and returns JWT token.
     *
     * @param loginRequest Login credentials
     * @return JWT authentication response
     */
    @Transactional(readOnly = true)
    public JwtAuthenticationResponse authenticateUser(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsernameOrEmail(),
                    loginRequest.getPassword()
                )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = tokenProvider.generateToken(authentication);
            
            User user = userService.findByUsernameOrEmail(loginRequest.getUsernameOrEmail())
                .orElseThrow(() -> new AppException("User not found"));
            
            return new JwtAuthenticationResponse(
                jwt,
                "Bearer",
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRoles()
            );
        } catch (Exception e) {
            throw new AppException("Invalid username/password supplied");
        }
    }

    /**
     * Registers a new user.
     *
     * @param signUpRequest Sign up information
     * @return The created user
     */
    @Transactional
    public User registerUser(SignUpRequest signUpRequest) {
        if (userService.existsByUsername(signUpRequest.getUsername())) {
            throw new AppException("Username is already taken!");
        }

        if (userService.existsByEmail(signUpRequest.getEmail())) {
            throw new AppException("Email is already in use!");
        }

        // Create new user's account
        User user = new User();
        user.setUsername(signUpRequest.getUsername());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(signUpRequest.getPassword());
        user.setWalletAddress(signUpRequest.getWalletAddress());
        user.setActive(true);
        user.setEmailVerified(false);
        user.setRoles(Collections.singleton("ROLE_USER"));

        return userService.save(user);
    }

    /**
     * Refreshes the JWT token.
     *
     * @param currentUser The current authenticated user
     * @return New JWT token
     */
    @Transactional(readOnly = true)
    public JwtAuthenticationResponse refreshToken(UserPrincipal currentUser) {
        String token = tokenProvider.generateToken(currentUser);
        
        return new JwtAuthenticationResponse(
            token,
            "Bearer",
            currentUser.getId(),
            currentUser.getUsername(),
            currentUser.getEmail(),
            currentUser.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toSet())
        );
    }

    /**
     * Verifies the user's email.
     *
     * @param emailVerificationToken Email verification token
     * @return true if verification is successful
     */
    @Transactional
    public boolean verifyEmail(String emailVerificationToken) {
        // TODO: Implement email verification logic
        // For now, just mark the user as verified
        String email = ""; // Extract email from token
        userService.verifyEmail(email);
        return true;
    }

    /**
     * Initiates the password reset process.
     *
     * @param email User's email
     */
    @Transactional
    public void initiatePasswordReset(String email) {
        // TODO: Implement password reset initiation
        // Generate token, save it, and send email
    }

    /**
     * Completes the password reset process.
     *
     * @param token Password reset token
     * @param newPassword New password
     * @return true if password reset is successful
     */
    @Transactional
    public boolean completePasswordReset(String token, String newPassword) {
        // TODO: Implement password reset completion
        // Verify token and update password
        return true;
    }
}
