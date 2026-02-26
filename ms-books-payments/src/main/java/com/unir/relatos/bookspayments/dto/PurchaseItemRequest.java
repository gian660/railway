package com.unir.relatos.bookspayments.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record PurchaseItemRequest(
        @NotBlank String isbn,
        @Min(1) Integer quantity
) {
}
