package com.unir.relatos.bookspayments.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PurchaseResponse(
        Long purchaseId,
        String status,
        LocalDateTime createdAt,
        List<PurchaseItemResponse> items,
        BigDecimal total
) {
}
