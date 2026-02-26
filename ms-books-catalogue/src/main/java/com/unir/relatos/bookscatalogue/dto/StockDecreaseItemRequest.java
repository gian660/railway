package com.unir.relatos.bookscatalogue.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StockDecreaseItemRequest(
        @NotBlank String isbn,
        @NotNull @Min(1) Integer quantity
) {
}
