package com.ecommerce.dto;

import lombok.Data;

@Data
public class PasswordResetRequest {
    private String email;
    private String oldPassword;
    private String newPassword;
    private String confirmPassword;
}
