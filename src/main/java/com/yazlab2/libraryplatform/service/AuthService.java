package com.yazlab2.libraryplatform.service;

import com.yazlab2.libraryplatform.dto.AuthResponseDTO;
import com.yazlab2.libraryplatform.dto.LoginRequestDTO;
import com.yazlab2.libraryplatform.dto.RegisterRequestDTO;
import com.yazlab2.libraryplatform.dto.UserInfoDTO;
import com.yazlab2.libraryplatform.exception.ResourceNotFoundException;
import com.yazlab2.libraryplatform.model.User;
import com.yazlab2.libraryplatform.repository.UserRepository;
import com.yazlab2.libraryplatform.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final EmailService emailService;

    public AuthResponseDTO register(RegisterRequestDTO request) {
        // Doğrulama
        if (!request.getPassword().equals(request.getPasswordConfirm())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already in use");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username is already in use");
        }

        // Kullanıcı oluştur
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user = userRepository.save(user);

        // Hoş geldin e-postası gönder
        try {
            emailService.sendWelcomeEmail(user.getEmail(), user.getUsername());
        } catch (Exception e) {
            // Hatayı logla ama kayıt işlemini başarısız yapma
            System.err.println("Failed to send welcome email: " + e.getMessage());
        }

        // Token oluştur
        String token = tokenProvider.generateToken(user.getId());

        UserInfoDTO userInfo = new UserInfoDTO(user.getId(), user.getUsername(), user.getAvatarUrl());

        return new AuthResponseDTO(token, userInfo, "Registration successful");
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Email or password is incorrect"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Email or password is incorrect");
        }

        // Token oluştur
        String token = tokenProvider.generateToken(user.getId());

        UserInfoDTO userInfo = new UserInfoDTO(user.getId(), user.getUsername(), user.getAvatarUrl());

        return new AuthResponseDTO(token, userInfo, "Login successful");
    }

    public void sendPasswordResetEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User with email " + email + " not found"));

        // Sıfırlama token'ı oluştur
        String resetToken = UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(LocalDateTime.now().plusHours(24));

        userRepository.save(user);

        // E-posta gönder (e-posta gönderimi başarısız olursa işlemi başarısız yapma)
        try {
            emailService.sendPasswordResetEmail(email, resetToken);
        } catch (Exception e) {
            // Hatayı logla ama isteği başarısız yapma
            // E-posta linki zaten EmailService'de loglanıyor
            System.err.println("Password reset email could not be sent, but reset token was generated: " + e.getMessage());
        }
    }

    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));

        if (user.getResetTokenExpiry() == null || user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Reset token has expired");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);

        userRepository.save(user);
    }
}





