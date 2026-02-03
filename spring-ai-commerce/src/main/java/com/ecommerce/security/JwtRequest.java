package com.ecommerce.security;

import lombok.Data;

@Data
public class JwtRequest {
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String email;
}
