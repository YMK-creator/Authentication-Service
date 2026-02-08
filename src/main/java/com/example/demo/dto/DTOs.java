package com.example.demo.dto;

public record LoginRequestDto(String username, String password) {}
public record LoginResponseDto(String accessToken, String refreshToken) {}
public record RefreshRequestDto(String refreshToken) {}
public record UserCredentialsDto(String username, String password, String role) {}

