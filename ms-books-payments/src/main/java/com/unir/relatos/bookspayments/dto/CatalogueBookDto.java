package com.unir.relatos.bookspayments.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CatalogueBookDto(
        Long id,
        String title,
        String author,
        LocalDate publicationDate,
        String category,
        String isbn,
        Integer rating,
        BigDecimal price,
        Boolean visible,
        Integer stock
) {
}
