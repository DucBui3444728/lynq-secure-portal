package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.entity.User;
import com.example.demo.security.JwtTokenProvider;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtTokenProvider tokenProvider;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Check if user exists and is active
            User user = userService.getUserByUsername(loginRequest.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (!user.getActive()) {
                return ResponseEntity.badRequest().body(new MessageResponse(
                        "Account is not activated. Please check your email for verification code."));
            }

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Generate access token and refresh token
            String accessToken = tokenProvider.generateAccessToken(authentication);
            String refreshToken = tokenProvider.generateRefreshToken();

            // Save refresh token to database
            userService.saveRefreshToken(
                    user.getUsername(),
                    refreshToken,
                    java.time.LocalDateTime.now().plusDays(7));

            return ResponseEntity.ok(new AuthResponse(
                    accessToken,
                    refreshToken,
                    user.getUsername(),
                    user.getEmail(),
                    user.getUserGroup().name()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Invalid username or password"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            User user = userService.registerUser(registerRequest);

            return ResponseEntity.ok(new MessageResponse(
                    "Registration successful! Please check your email (" + user.getEmail() +
                            ") for verification code to activate your account."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@Valid @RequestBody VerifyRequest verifyRequest) {
        try {
            userService.verifyUser(verifyRequest.getUsername(), verifyRequest.getVerifyCode());

            return ResponseEntity.ok(new MessageResponse(
                    "Account activated successfully! You can now login with your credentials."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verifyByLink(
            @RequestParam String username,
            @RequestParam String code) {
        try {
            userService.verifyUser(username, code);

            return ResponseEntity.ok(new MessageResponse(
                    "Account activated successfully! You can now login with your credentials."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            String refreshToken = request.getRefreshToken();

            // Validate refresh token
            if (!userService.validateRefreshToken(refreshToken)) {
                return ResponseEntity.status(401)
                        .body(new MessageResponse("Invalid or expired refresh token"));
            }

            // Get user by refresh token
            User user = userService.getUserByRefreshToken(refreshToken)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Generate new access token
            String newAccessToken = tokenProvider.generateAccessTokenFromUsername(user.getUsername());

            // Return new access token (keep same refresh token)
            return ResponseEntity.ok(new AuthResponse(
                    newAccessToken,
                    refreshToken,
                    user.getUsername(),
                    user.getEmail(),
                    user.getUserGroup().name()));
        } catch (Exception e) {
            return ResponseEntity.status(401)
                    .body(new MessageResponse("Token refresh failed: " + e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated()) {
                String username = authentication.getName();
                userService.removeRefreshToken(username);
            }
            return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
