package com.yazlab2.libraryplatform.controller;

import com.yazlab2.libraryplatform.dto.AuthResponseDTO;
import com.yazlab2.libraryplatform.dto.ForgotPasswordRequestDTO;
import com.yazlab2.libraryplatform.dto.LoginRequestDTO;
import com.yazlab2.libraryplatform.dto.RegisterRequestDTO;
import com.yazlab2.libraryplatform.dto.ResetPasswordRequestDTO;
import com.yazlab2.libraryplatform.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        AuthResponseDTO response = authService.register(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        AuthResponseDTO response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDTO request) {
        authService.sendPasswordResetEmail(request.getEmail());
        return ResponseEntity.ok().body("Password reset email sent");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO request) {
        authService.resetPassword(request.getToken(), request.getNewPassword());
        return ResponseEntity.ok().body("Password reset successfully");
    }
}


