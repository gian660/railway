package com.unir.relatos.bookscatalogue.dto;

public record LoginResponse(
        Long userId,
        String email,
        String fullName,
        String message
) {
}
