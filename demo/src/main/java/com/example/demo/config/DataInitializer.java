package com.example.demo.config;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.PasswordGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordGeneratorService passwordGeneratorService;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            System.out.println("=".repeat(80));
            System.out.println("DATABASE INITIALIZATION");
            System.out.println("=".repeat(80));

            // Recreate ROOT admin user with new random password every time
            userRepository.findByUsername("root").ifPresent(user -> {
                userRepository.delete(user);
                System.out.println("\nDeleted existing root user...");
            });

            String randomPassword = passwordGeneratorService.generateRandomPassword();

            User root = new User();
            root.setUsername("root");
            root.setPassword(passwordEncoder.encode(randomPassword));
            root.setEmail("root@demo.com");
            root.setUserGroup(User.UserGroup.ADMIN);
            root.setActive(true); // Auto-activated
            root.setVerifyCode(null); // No verification needed
            userRepository.save(root);

            System.out.println("\n*** ROOT ADMIN USER CREATED ***");
            System.out.println("Username: root");
            System.out.println("Password: " + randomPassword + " (hashed in database)");
            System.out.println("Group: ADMIN");
            System.out.println("Email: root@demo.com");
            System.out.println("\n*** PLEASE SAVE THIS PASSWORD - IT WILL NOT BE SHOWN AGAIN ***\n");

            // Create default admin user if not exists
            if (!userRepository.existsByUsername("admin")) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEmail("admin@demo.com");
                admin.setUserGroup(User.UserGroup.ADMIN);
                admin.setActive(true); // Auto-activated
                admin.setVerifyCode(null); // No verification needed
                userRepository.save(admin);
                System.out.println("Default admin user created:");
                System.out.println("Username: admin");
                System.out.println("Password: admin123");
            }

            // Create some test users for different groups
            if (!userRepository.existsByUsername("user1")) {
                User user1 = new User();
                user1.setUsername("user1");
                user1.setPassword(passwordEncoder.encode("password123"));
                user1.setEmail("user1@demo.com");
                user1.setUserGroup(User.UserGroup.TOP_SECRET);
                user1.setActive(true); // Auto-activated
                user1.setVerifyCode(null); // No verification needed
                userRepository.save(user1);
            }

            if (!userRepository.existsByUsername("user2")) {
                User user2 = new User();
                user2.setUsername("user2");
                user2.setPassword(passwordEncoder.encode("password123"));
                user2.setEmail("user2@demo.com");
                user2.setUserGroup(User.UserGroup.SECRET);
                user2.setActive(true); // Auto-activated
                user2.setVerifyCode(null); // No verification needed
                userRepository.save(user2);
            }

            if (!userRepository.existsByUsername("user3")) {
                User user3 = new User();
                user3.setUsername("user3");
                user3.setPassword(passwordEncoder.encode("password123"));
                user3.setEmail("user3@demo.com");
                user3.setUserGroup(User.UserGroup.UNCLASSIFIED);
                user3.setActive(true); // Auto-activated
                user3.setVerifyCode(null); // No verification needed
                userRepository.save(user3);
            }

            System.out.println("Database initialized successfully!");
        };
    }
}
