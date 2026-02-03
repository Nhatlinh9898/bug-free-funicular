package com.embc.blockchain.network.controller;

import com.embc.blockchain.network.security.NetworkUserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class LoginController {
    
    private final AuthenticationManager authenticationManager;
    private final NetworkUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    
    public LoginController(
        AuthenticationManager authenticationManager,
        NetworkUserDetailsService userDetailsService,
        PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }
    
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");
        
        if (username == null || password == null) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "username", username,
                "role", authentication.getAuthorities().iterator().next().getAuthority()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of(
                "success", false,
                "message", "Invalid username or password"
            ));
        }
    }
    
    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> logout() {
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/refresh")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> refresh(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "username", userDetails.getUsername(),
            "role", userDetails.getAuthorities().iterator().next().getAuthority()
        ));
    }
    
    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody Map<String, String> user) {
        String username = user.get("username");
        String password = user.get("password");
        String role = user.get("role");
        
        if (username == null || password == null || role == null) {
            return ResponseEntity.badRequest().build();
        }
        
        NetworkUserDetailsService.NetworkUser newUser = new NetworkUserDetailsService.NetworkUser(
            username,
            passwordEncoder.encode(password),
            role,
            true,
            true,
            true,
            true
        );
        
        userDetailsService.addUser(newUser);
        return ResponseEntity.created(null).build();
    }
    
    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> passwords) {
        String currentPassword = passwords.get("currentPassword");
        String newPassword = passwords.get("newPassword");
        
        if (currentPassword == null || newPassword == null) {
            return ResponseEntity.badRequest().build();
        }
        
        NetworkUserDetailsService.NetworkUser user = userDetailsService.getUser(userDetails.getUsername());
        if (user == null || !passwordEncoder.matches(currentPassword, user.getPassword())) {
            return ResponseEntity.status(401).build();
        }
        
        NetworkUserDetailsService.NetworkUser updatedUser = new NetworkUserDetailsService.NetworkUser(
            user.getUsername(),
            passwordEncoder.encode(newPassword),
            user.getRole(),
            user.isEnabled(),
            user.isAccountNonExpired(),
            user.isCredentialsNonExpired(),
            user.isAccountNonLocked()
        );
        
        userDetailsService.updateUser(updatedUser);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/status")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> getStatus(@AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(Map.of(
            "authenticated", true,
            "username", userDetails.getUsername(),
            "role", userDetails.getAuthorities().iterator().next().getAuthority()
        ));
    }
    
    @GetMapping("/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getRoles() {
        return ResponseEntity.ok(List.of("ADMIN", "USER", "MONITOR"));
    }
}
