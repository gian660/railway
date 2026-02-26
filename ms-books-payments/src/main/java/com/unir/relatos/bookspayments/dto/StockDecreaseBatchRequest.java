package com.unir.relatos.bookspayments.dto;

import java.util.List;

public record StockDecreaseBatchRequest(
        List<StockDecreaseItemRequest> items
) {
}
