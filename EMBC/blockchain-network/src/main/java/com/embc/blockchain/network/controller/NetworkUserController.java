package com.embc.blockchain.network.controller;

import com.embc.blockchain.network.security.NetworkUserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/network/users")
public class NetworkUserController {
    
    private final NetworkUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    
    public NetworkUserController(
        NetworkUserDetailsService userDetailsService,
        PasswordEncoder passwordEncoder) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }
    
    @GetMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getUsers() {
        return ResponseEntity.ok(
            userDetailsService.getAllUsers()
                .values()
                .stream()
                .map(user -> Map.of(
                    "username", user.getUsername(),
                    "role", user.getRole(),
                    "enabled", user.isEnabled(),
                    "accountNonExpired", user.isAccountNonExpired(),
                    "credentialsNonExpired", user.isCredentialsNonExpired(),
                    "accountNonLocked", user.isAccountNonLocked()
                ))
                .collect(Collectors.toList())
        );
    }
    
    @GetMapping("/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable String username) {
        NetworkUserDetailsService.NetworkUser user = userDetailsService.getUser(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of(
            "username", user.getUsername(),
            "role", user.getRole(),
            "enabled", user.isEnabled(),
            "accountNonExpired", user.isAccountNonExpired(),
            "credentialsNonExpired", user.isCredentialsNonExpired(),
            "accountNonLocked", user.isAccountNonLocked()
        ));
    }
    
    @PostMapping("/")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> createUser(@RequestBody Map<String, Object> user) {
        String username = (String) user.get("username");
        String password = (String) user.get("password");
        String role = (String) user.get("role");
        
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
    
    @PutMapping("/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateUser(
            @PathVariable String username,
            @RequestBody Map<String, Object> updates) {
        NetworkUserDetailsService.NetworkUser user = userDetailsService.getUser(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        
        String password = (String) updates.get("password");
        String role = (String) updates.get("role");
        boolean enabled = (boolean) updates.getOrDefault("enabled", user.isEnabled());
        boolean accountNonExpired = (boolean) updates.getOrDefault("accountNonExpired", user.isAccountNonExpired());
        boolean credentialsNonExpired = (boolean) updates.getOrDefault("credentialsNonExpired", user.isCredentialsNonExpired());
        boolean accountNonLocked = (boolean) updates.getOrDefault("accountNonLocked", user.isAccountNonLocked());
        
        NetworkUserDetailsService.NetworkUser updatedUser = new NetworkUserDetailsService.NetworkUser(
            username,
            password != null ? passwordEncoder.encode(password) : user.getPassword(),
            role != null ? role : user.getRole(),
            enabled,
            accountNonExpired,
            credentialsNonExpired,
            accountNonLocked
        );
        
        userDetailsService.updateUser(updatedUser);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable String username) {
        userDetailsService.deleteUser(username);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/change-password")
    @PreAuthorize("hasRole('ADMIN')")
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
}
