package com.crishof.cicd.dto;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String email,
        Boolean active,
        LocalDateTime createdAt
) {
}
