package com.unir.relatos.bookspayments.dto;

import java.math.BigDecimal;

public record PurchaseItemResponse(
        String isbn,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
