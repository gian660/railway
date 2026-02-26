package com.unir.relatos.bookspayments.dto;

public record StockDecreaseItemRequest(
        String isbn,
        Integer quantity
) {
}
