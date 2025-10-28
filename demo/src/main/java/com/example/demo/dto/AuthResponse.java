package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String username;
    private String email;
    private String userGroup;

    // Constructor for backward compatibility
    public AuthResponse(String token, String username, String email, String userGroup) {
        this.accessToken = token;
        this.username = username;
        this.email = email;
        this.userGroup = userGroup;
    }
}
