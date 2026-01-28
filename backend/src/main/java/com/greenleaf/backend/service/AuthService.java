package com.greenleaf.backend.service;

import com.greenleaf.backend.dto.*;
import com.greenleaf.backend.model.User;
import com.greenleaf.backend.repository.UserRepository;
import com.greenleaf.backend.security.JwtTokenUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    
    @Autowired
    private EmailService emailService; // We'll implement this later
    
    public AuthResponse login(LoginRequest loginRequest) {
        // Authenticate user using Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // Generate JWT token
        String jwt = jwtTokenUtil.generateToken(
                (org.springframework.security.core.userdetails.User) authentication.getPrincipal()
        );
        
        // Get user details
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Update last login time asynchronously
        updateLastLoginAsync(user);
        
        // Convert to response DTO
        UserResponse userResponse = UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .cartId(user.getCartId())
                .build();
        
        return AuthResponse.builder()
                .token(jwt)
                .type("Bearer") 
                .user(userResponse)
                .build();
    }
    
    public AuthResponse register(RegisterRequest registerRequest) {
        // Check if user already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Email is already in use!");
        }
        
        // Create new user
        User user = new User(
                registerRequest.getName(),
                registerRequest.getEmail(),
                passwordEncoder.encode(registerRequest.getPassword())
        );
        
        User savedUser = userRepository.save(user);
        
        // Send welcome email asynchronously (thread management)
        sendWelcomeEmailAsync(savedUser);
        
        // Log registration asynchronously
        logRegistrationAsync(savedUser);
        
        // Generate token
        String jwt = jwtTokenUtil.generateToken(
                org.springframework.security.core.userdetails.User
                        .withUsername(savedUser.getEmail())
                        .password(savedUser.getPassword())
                        .authorities(savedUser.getRoles().toArray(new String[0]))
                        .build()
        );
        
        UserResponse userResponse = UserResponse.builder()
                .id(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .cartId(savedUser.getCartId())
                .build();
        
        return AuthResponse.builder()
                .token(jwt)
                .type("Bearer") 
                .user(userResponse)
                .build();
    }
    
    @Async
    public CompletableFuture<Void> updateLastLoginAsync(User user) {
        return CompletableFuture.runAsync(() -> {
            try {
                user.setUpdatedAt(LocalDateTime.now());
                userRepository.save(user);
                log.info("Updated last login for user: {}", user.getEmail());
            } catch (Exception e) {
                log.error("Error updating last login for user: {}", user.getEmail(), e);
            }
        });
    }
    
    @Async
    public CompletableFuture<Void> sendWelcomeEmailAsync(User user) {
        return CompletableFuture.runAsync(() -> {
            try {
                // In production, implement actual email sending
                log.info("Sending welcome email to: {}", user.getEmail());
                // emailService.sendWelcomeEmail(user);
                Thread.sleep(1000); // Simulate email sending delay
                log.info("Welcome email sent to: {}", user.getEmail());
            } catch (Exception e) {
                log.error("Error sending welcome email to: {}", user.getEmail(), e);
            }
        });
    }
    
    @Async
    public CompletableFuture<Void> logRegistrationAsync(User user) {
        return CompletableFuture.runAsync(() -> {
            try {
                // Log registration for analytics
                log.info("New user registered: ID={}, Name={}, Email={}, Time={}", 
                        user.getId(), user.getName(), user.getEmail(), LocalDateTime.now());
            } catch (Exception e) {
                log.error("Error logging registration", e);
            }
        });
    }
}