package com.unir.relatos.bookscatalogue.exception;

import java.time.LocalDateTime;

public record ErrorResponse(
        LocalDateTime timestamp,
        String path,
        int status,
        String error,
        String message
) {
}
