package com.unir.relatos.bookspayments.exception;

import java.time.LocalDateTime;

public record ErrorResponse(
        LocalDateTime timestamp,
        String path,
        int status,
        String error,
        String message
) {
}
