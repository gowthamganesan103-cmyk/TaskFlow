package com.taskflow.dto;

public record AuthResponse(
        String token,
        String tokenType,
        UserProfileResponse user
) {
    public AuthResponse(String token, UserProfileResponse user) {
        this(token, "Bearer", user);
    }
}
