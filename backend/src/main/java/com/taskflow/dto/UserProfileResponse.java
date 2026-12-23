package com.taskflow.dto;

import java.time.LocalDateTime;

public record UserProfileResponse(
        Long id,
        String name,
        String email,
        String role,
        String accountType,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
