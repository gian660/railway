package com.unir.relatos.bookscatalogue.dto;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        Boolean enabled,
        LocalDateTime createdAt
) {
}
