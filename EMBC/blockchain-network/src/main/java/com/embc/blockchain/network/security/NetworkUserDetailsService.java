package com.embc.blockchain.network.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Service
public class NetworkUserDetailsService implements UserDetailsService {
    
    private final Map<String, NetworkUser> users = new HashMap<>();
    
    public NetworkUserDetailsService() {
        // Initialize default admin user
        NetworkUser admin = new NetworkUser(
            "admin",
            "$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi", // password: password
            "ADMIN",
            true,
            true,
            true,
            true
        );
        users.put("admin", admin);
    }
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        NetworkUser user = users.get(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        return user;
    }
    
    public void addUser(NetworkUser user) {
        users.put(user.getUsername(), user);
    }
    
    public void updateUser(NetworkUser user) {
        users.put(user.getUsername(), user);
    }
    
    public void deleteUser(String username) {
        users.remove(username);
    }
    
    public NetworkUser getUser(String username) {
        return users.get(username);
    }
    
    public Map<String, NetworkUser> getAllUsers() {
        return Collections.unmodifiableMap(users);
    }
    
    public static class NetworkUser extends org.springframework.security.core.userdetails.User {
        
        private final String username;
        private final String password;
        private final String role;
        private final boolean enabled;
        private final boolean accountNonExpired;
        private final boolean credentialsNonExpired;
        private final boolean accountNonLocked;
        
        public NetworkUser(
            String username,
            String password,
            String role,
            boolean enabled,
            boolean accountNonExpired,
            boolean credentialsNonExpired,
            boolean accountNonLocked) {
            super(
                username,
                password,
                enabled,
                accountNonExpired,
                credentialsNonExpired,
                accountNonLocked,
                Collections.singletonList(
                    new SimpleGrantedAuthority("ROLE_" + role)
                )
            );
            this.username = username;
            this.password = password;
            this.role = role;
            this.enabled = enabled;
            this.accountNonExpired = accountNonExpired;
            this.credentialsNonExpired = credentialsNonExpired;
            this.accountNonLocked = accountNonLocked;
        }
        
        // Getters
        public String getUsername() {
            return username;
        }
        
        public String getPassword() {
            return password;
        }
        
        public String getRole() {
            return role;
        }
        
        public boolean isEnabled() {
            return enabled;
        }
        
        public boolean isAccountNonExpired() {
            return accountNonExpired;
        }
        
        public boolean isCredentialsNonExpired() {
            return credentialsNonExpired;
        }
        
        public boolean isAccountNonLocked() {
            return accountNonLocked;
        }
    }
}
