package com.stock_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockEntryRequest(
        @NotNull(message = "productId est obligatoire") Long productId,
        @NotNull(message = "locationId est obligatoire") Long locationId,
        @NotNull @Positive(message = "quantity doit etre positif") Integer quantity,
        String reason
) {
}
