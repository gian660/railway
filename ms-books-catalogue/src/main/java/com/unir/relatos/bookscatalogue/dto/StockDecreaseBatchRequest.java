package com.unir.relatos.bookscatalogue.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record StockDecreaseBatchRequest(
        @NotEmpty List<@Valid StockDecreaseItemRequest> items
) {
}
