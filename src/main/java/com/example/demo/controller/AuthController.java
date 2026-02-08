package com.example.demo.controller;

import com.example.com.dto.LoginRequestDto;
import com.example.com.dto.LoginResponseDto;
import com.example.com.dto.RefreshRequestDto;
import com.example.com.dto.UserCredentialsDto;
import com.example.com.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto dto) {
        return ResponseEntity.ok(authService.login(dto.getUsername(), dto.getPassword()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDto> refresh(@Valid @RequestBody RefreshRequestDto dto) {
        return ResponseEntity.ok(authService.refreshToken(dto.getRefreshToken()));
    }

    @PostMapping("/validate")
    public ResponseEntity<Void> validate(@RequestHeader("Authorization") String bearerToken) {
        authService.validateToken(bearerToken.replace("Bearer ", ""));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody UserCredentialsDto dto) {
        authService.registerUser(dto.getUsername(), dto.getPassword(), dto.getRole());
        return ResponseEntity.status(201).build();
    }
}
