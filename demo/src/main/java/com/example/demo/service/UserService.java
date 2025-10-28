package com.example.demo.service;

import com.example.demo.dto.AddUserRequest;
import com.example.demo.dto.ModifyUserRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordGeneratorService passwordGeneratorService;
    private final EmailService emailService;
    private final VerificationCodeGenerator verificationCodeGenerator;

    /**
     * Register a new user (default group: UNCLASSIFIED, requires verification)
     */
    public User registerUser(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Generate verification code
        String verifyCode = verificationCodeGenerator.generateAlphanumericCode();

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setUserGroup(User.UserGroup.UNCLASSIFIED); // Default group
        user.setVerifyCode(verifyCode);
        user.setActive(false); // Not active until verified

        User savedUser = userRepository.save(user);

        // Send verification email
        emailService.sendVerificationEmail(request.getEmail(), request.getUsername(), verifyCode);

        return savedUser;
    }

    /**
     * Verify user account with verification code
     */
    public User verifyUser(String username, String verifyCode) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getActive()) {
            throw new RuntimeException("Account is already activated");
        }

        if (user.getVerifyCode() == null || !user.getVerifyCode().equals(verifyCode)) {
            throw new RuntimeException("Invalid verification code");
        }

        user.setActive(true);
        user.setVerifyCode(null); // Clear the verification code after successful verification

        return userRepository.save(user);
    }

    /**
     * Admin adds a new user (already active, no verification needed)
     */
    public User addUser(AddUserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Use default password
        String defaultPassword = "password123";

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(defaultPassword));
        user.setEmail(request.getEmail());
        user.setUserGroup(request.getUserGroup());
        user.setActive(true); // Admin-created users are active immediately
        user.setVerifyCode(null); // No verification needed

        User savedUser = userRepository.save(user);

        // Send email with credentials
        emailService.sendNewUserEmail(request.getEmail(), request.getUsername(), defaultPassword);

        return savedUser;
    }

    public User modifyUser(Long userId, ModifyUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setUserGroup(request.getUserGroup());
        return userRepository.save(user);
    }

    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(userId);
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Save refresh token for user
     */
    public void saveRefreshToken(String username, String refreshToken, java.time.LocalDateTime expiryDate) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiry(expiryDate);
        userRepository.save(user);
    }

    /**
     * Validate refresh token
     */
    @Transactional(readOnly = true)
    public boolean validateRefreshToken(String refreshToken) {
        Optional<User> userOpt = userRepository.findByRefreshToken(refreshToken);
        if (userOpt.isEmpty()) {
            return false;
        }
        User user = userOpt.get();
        return user.getRefreshTokenExpiry() != null &&
                user.getRefreshTokenExpiry().isAfter(java.time.LocalDateTime.now());
    }

    /**
     * Get user by refresh token
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByRefreshToken(String refreshToken) {
        return userRepository.findByRefreshToken(refreshToken);
    }

    /**
     * Remove refresh token (logout)
     */
    public void removeRefreshToken(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRefreshToken(null);
        user.setRefreshTokenExpiry(null);
        userRepository.save(user);
    }
}
