package com.embc.aiblockchain.security;

import com.embc.aiblockchain.model.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * UserPrincipal represents an authenticated user in the system.
 * Implements Spring Security's UserDetails interface.
 */
public class UserPrincipal implements UserDetails {
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String name;
    private final String username;
    private final String email;

    @JsonIgnore
    private final String password;
    
    private final User user;

    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(Long id, String name, String username, String email, String password,
                        Collection<? extends GrantedAuthority> authorities) {
        this(id, name, username, email, password, null, authorities);
    }
    
    public UserPrincipal(User user, Collection<? extends GrantedAuthority> authorities) {
        this(user.getId(), user.getName(), user.getUsername(), user.getEmail(), 
             user.getPassword(), user, authorities);
    }
    
    private UserPrincipal(Long id, String name, String username, String email, String password,
                         User user, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.email = email;
        this.password = password;
        this.user = user;
        this.authorities = authorities;
    }

    /**
     * Creates a UserPrincipal from a User entity.
     */
    public static UserPrincipal create(User user) {
        if (user == null) {
            return null;
        }
        
        List<GrantedAuthority> authorities = user.getRoles().stream()
            .map(role -> new SimpleGrantedAuthority(role))
            .collect(Collectors.toList());

        return new UserPrincipal(
            user,
            authorities
        );
    }
    
    /**
     * Get the underlying User entity.
     * @return the User entity
     */
    public User getUser() {
        return user;
    }

    public Long getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    @JsonIgnore
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * Check if the user has a specific authority.
     * @param authority the authority to check
     * @return true if the user has the authority, false otherwise
     */
    public boolean hasAuthority(String authority) {
        if (authority == null || authority.isEmpty()) {
            return false;
        }
        return authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals(authority));
    }
    
    /**
     * Check if the user has any of the specified authorities.
     * @param authorities the authorities to check
     * @return true if the user has any of the authorities, false otherwise
     */
    public boolean hasAnyAuthority(String... authorities) {
        if (authorities == null || authorities.length == 0) {
            return false;
        }
        
        for (String authority : authorities) {
            if (hasAuthority(authority)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !user.isLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return user.isEnabled();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserPrincipal that = (UserPrincipal) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
