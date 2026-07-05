package com.example.boardapi.dto;

public record AuthResponse(String tokenType, String accessToken) {
    public static AuthResponse bearer(String token) {
        return new AuthResponse("Bearer", token);
    }
}
